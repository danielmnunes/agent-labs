package br.dev.eventos.web;

import br.dev.eventos.domain.Evento;
import br.dev.eventos.service.EventoService;
import br.dev.eventos.web.dto.EventoRequest;
import br.dev.eventos.web.dto.EventoResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping
    public ResponseEntity<EventoResponse> create(@Valid @RequestBody EventoRequest request) {
        Evento evento = eventoService.create(
                request.name(),
                request.description(),
                request.startsAt(),
                request.endsAt(),
                request.venue()
        );
        return ResponseEntity
                .created(URI.create("/api/events/" + evento.getId()))
                .body(EventoResponse.from(evento));
    }

    @GetMapping
    public List<EventoResponse> list() {
        return eventoService.findAll().stream()
                .map(EventoResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EventoResponse findById(@PathVariable Long id) {
        return EventoResponse.from(eventoService.findById(id));
    }
}
