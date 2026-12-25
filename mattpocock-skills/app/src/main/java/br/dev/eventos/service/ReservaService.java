package br.dev.eventos.service;

import br.dev.eventos.domain.DomainValidationException;
import br.dev.eventos.domain.Lote;
import br.dev.eventos.domain.Reserva;
import br.dev.eventos.domain.ReservaExpiredException;
import br.dev.eventos.domain.ReservaStatus;
import br.dev.eventos.domain.ReservationConflictException;
import br.dev.eventos.domain.ResourceNotFoundException;
import br.dev.eventos.domain.ValidationError;
import br.dev.eventos.persistence.LoteRepository;
import br.dev.eventos.persistence.ReservaRepository;
import br.dev.eventos.persistence.ReservaRepository.ReservaVencida;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final LoteRepository loteRepository;
    private final Clock clock;
    private final Duration janelaExpiracao;

    public ReservaService(
            ReservaRepository reservaRepository,
            LoteRepository loteRepository,
            Clock clock,
            @Value("${app.reservas.expiracao:PT10M}") Duration janelaExpiracao
    ) {
        this.reservaRepository = reservaRepository;
        this.loteRepository = loteRepository;
        this.clock = clock;
        this.janelaExpiracao = janelaExpiracao;
    }

    @Transactional
    public Reserva criar(Long batchId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new DomainValidationException(List.of(new ValidationError(
                    "quantity",
                    quantity == null ? "é obrigatório" : "deve ser maior que zero")));
        }
        if (!loteRepository.existsById(batchId)) {
            throw new ResourceNotFoundException("Lote", batchId);
        }

        // Decremento atômico: a condição é avaliada pelo banco sob o lock da linha,
        // então nunca há leitura seguida de gravação (o que permitiria overselling).
        int linhasAfetadas = loteRepository.decrementarDisponibilidade(batchId, quantity);
        if (linhasAfetadas == 0) {
            throw new ReservationConflictException(
                    "Não há ingressos disponíveis suficientes no lote " + batchId + ".");
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        Lote lote = loteRepository.getReferenceById(batchId);
        return reservaRepository.save(Reserva.criar(lote, quantity, agora, agora.plus(janelaExpiracao)));
    }

    /**
     * Consulta uma reserva. Reserva vencida é expirada de forma preguiçosa (devolve
     * a quantidade uma única vez) e responde 410. O {@code noRollbackFor} garante
     * que a expiração seja commitada mesmo com a exceção de resposta.
     *
     * Se a transição condicional perder a corrida para outro cancelamento ou
     * confirmação simultânea, recarrega o estado persistido no banco (a query de
     * CAS tem {@code clearAutomatically = true}) e responde conforme o estado real.
     */
    @Transactional(noRollbackFor = ReservaExpiredException.class)
    public Reserva consultar(Long id) {
        Reserva reserva = buscar(id);
        LocalDateTime agora = LocalDateTime.now(clock);
        if (reserva.getStatus() == ReservaStatus.EXPIRED) {
            throw new ReservaExpiredException(id);
        }
        if (reserva.estaExpirada(agora)) {
            int alteradas = expirar(reserva);
            if (alteradas == 1) {
                throw new ReservaExpiredException(id);
            }
            Reserva atual = buscar(id);
            if (atual.getStatus() == ReservaStatus.CANCELLED
                    || atual.getStatus() == ReservaStatus.CONFIRMED) {
                return atual;
            }
            throw new ReservaExpiredException(id);
        }
        return reserva;
    }

    /**
     * Cancela uma reserva ativa devolvendo a quantidade ao lote. É idempotente
     * para reservas já canceladas e responde 410 para expiradas (expiradas no
     * acesso devolvem a quantidade antes de responder).
     */
    @Transactional(noRollbackFor = ReservaExpiredException.class)
    public void cancelar(Long id) {
        Reserva reserva = buscar(id);
        LocalDateTime agora = LocalDateTime.now(clock);
        if (reserva.estaExpirada(agora)) {
            expirar(reserva);
            throw new ReservaExpiredException(id);
        }
        switch (reserva.getStatus()) {
            case CANCELLED -> {
                // Idempotente: nada a devolver na segunda chamada.
            }
            case EXPIRED -> throw new ReservaExpiredException(id);
            case CONFIRMED -> throw new ReservationConflictException(
                    "Reserva com id " + id + " já foi confirmada e não pode ser cancelada.");
            case ACTIVE -> cancelarAtiva(reserva);
        }
    }

    private void cancelarAtiva(Reserva reserva) {
        Long loteId = reserva.getLote().getId();
        int quantidade = reserva.getQuantity();
        int alteradas = reservaRepository.alterarStatusSeAtual(
                reserva.getId(), ReservaStatus.ACTIVE, ReservaStatus.CANCELLED);
        if (alteradas == 1) {
            loteRepository.devolverDisponibilidade(loteId, quantidade);
            return;
        }
        resolverCorrida(reserva.getId());
    }

    /**
     * Expira a reserva de forma condicional: só quem ainda está ACTIVE é
     * estornado, então execuções concorrentes nunca devolvem a mesma quantidade
     * duas vezes ao lote.
     *
     * @return quantidade de linhas atualizadas (1 se expirou agora, 0 se perdeu a corrida)
     */
    private int expirar(Reserva reserva) {
        Long loteId = reserva.getLote().getId();
        int quantidade = reserva.getQuantity();
        int alteradas = reservaRepository.alterarStatusSeAtual(
                reserva.getId(), ReservaStatus.ACTIVE, ReservaStatus.EXPIRED);
        if (alteradas == 1) {
            loteRepository.devolverDisponibilidade(loteId, quantidade);
        }
        return alteradas;
    }

    private void resolverCorrida(Long id) {
        Reserva atual = buscar(id);
        switch (atual.getStatus()) {
            case CANCELLED -> {
                // Outra chamada já cancelou: o resultado pedido já vale.
            }
            case EXPIRED -> throw new ReservaExpiredException(id);
            case CONFIRMED -> throw new ReservationConflictException(
                    "Reserva com id " + id + " já foi confirmada e não pode ser cancelada.");
            case ACTIVE -> throw new ReservationConflictException(
                    "Reserva com id " + id + " foi alterada concorrentemente.");
        }
    }

    private Reserva buscar(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva com id " + id + " não encontrada"));
    }

    /**
     * Varre reservas ACTIVE vencidas e devolve a quantidade de cada uma ao
     * lote. A transição é condicional, então é idempotente mesmo com execuções
     * concorrentes: só quem muda ACTIVE para EXPIRED estorna.
     *
     * @return quantas reservas foram expiradas nesta execução
     */
    @Transactional
    public int expirarVencidas() {
        List<ReservaVencida> vencidas = reservaRepository.findVencidas(
                ReservaStatus.ACTIVE, LocalDateTime.now(clock));
        int expiradas = 0;
        for (ReservaVencida vencida : vencidas) {
            int alteradas = reservaRepository.alterarStatusSeAtual(
                    vencida.getId(), ReservaStatus.ACTIVE, ReservaStatus.EXPIRED);
            if (alteradas == 1) {
                loteRepository.devolverDisponibilidade(vencida.getLoteId(), vencida.getQuantity());
                expiradas++;
            }
        }
        return expiradas;
    }
}
