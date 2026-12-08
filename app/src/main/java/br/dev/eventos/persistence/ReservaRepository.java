package br.dev.eventos.persistence;

import br.dev.eventos.domain.Reserva;
import br.dev.eventos.domain.ReservaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Dados mínimos das reservas vencidas, sem carregar entidades: a varredura
     * altera o status em lote e não pode depender de proxies detached.
     */
    interface ReservaVencida {
        Long getId();

        Long getLoteId();

        int getQuantity();
    }

    @Query("""
            SELECT r.id AS id, r.lote.id AS loteId, r.quantity AS quantity
            FROM Reserva r
            WHERE r.status = :status AND r.expiresAt <= :limite
            ORDER BY r.id
            """)
    List<ReservaVencida> findVencidas(
            @Param("status") ReservaStatus status,
            @Param("limite") LocalDateTime limite);

    /**
     * Transição de estado condicional (compare-and-set) executada no banco.
     * Retorna 1 apenas para quem conseguiu mudar o estado a partir de
     * {@code atual}; concorrentes que perdem a corrida recebem 0 e não devem
     * devolver estoque.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Reserva r SET r.status = :novo WHERE r.id = :id AND r.status = :atual")
    int alterarStatusSeAtual(
            @Param("id") Long id,
            @Param("atual") ReservaStatus atual,
            @Param("novo") ReservaStatus novo);
}
