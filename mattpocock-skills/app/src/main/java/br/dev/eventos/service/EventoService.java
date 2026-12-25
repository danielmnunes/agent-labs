package br.dev.eventos.service;

import br.dev.eventos.domain.Evento;
import br.dev.eventos.domain.ResourceNotFoundException;
import br.dev.eventos.persistence.EventoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;

    public EventoService(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @Transactional
    public Evento create(
            String name,
            String description,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            String venue
    ) {
        return eventoRepository.save(Evento.create(name, description, startsAt, endsAt, venue));
    }

    @Transactional(readOnly = true)
    public List<Evento> findAll() {
        return eventoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public Evento findById(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento", id));
    }
}
