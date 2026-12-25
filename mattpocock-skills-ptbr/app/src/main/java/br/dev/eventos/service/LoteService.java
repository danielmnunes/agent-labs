package br.dev.eventos.service;

import br.dev.eventos.domain.Evento;
import br.dev.eventos.domain.Lote;
import br.dev.eventos.domain.ResourceNotFoundException;
import br.dev.eventos.persistence.EventoRepository;
import br.dev.eventos.persistence.LoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoteService {

    private final EventoRepository eventoRepository;
    private final LoteRepository loteRepository;

    public LoteService(EventoRepository eventoRepository, LoteRepository loteRepository) {
        this.eventoRepository = eventoRepository;
        this.loteRepository = loteRepository;
    }

    @Transactional
    public Lote create(
            Long eventId,
            String name,
            BigDecimal price,
            Integer totalQuantity,
            LocalDateTime saleStart,
            LocalDateTime saleEnd
    ) {
        Evento evento = eventoRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Evento", eventId));
        return loteRepository.save(Lote.create(evento, name, price, totalQuantity, saleStart, saleEnd));
    }

    @Transactional(readOnly = true)
    public List<Lote> findByEvento(Long eventId) {
        if (!eventoRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Evento", eventId);
        }
        return loteRepository.findByEventoIdOrderByIdAsc(eventId);
    }

    @Transactional(readOnly = true)
    public Lote findByEventoAndId(Long eventId, Long batchId) {
        if (!eventoRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Evento", eventId);
        }
        return loteRepository.findByIdAndEventoId(batchId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Lote", batchId));
    }
}
