package br.dev.eventos.web;

import br.dev.eventos.domain.Lote;
import br.dev.eventos.service.LoteService;
import br.dev.eventos.web.dto.LoteRequest;
import br.dev.eventos.web.dto.LoteResponse;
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
@RequestMapping("/api/events/{eventId}/batches")
public class LoteController {

    private final LoteService loteService;

    public LoteController(LoteService loteService) {
        this.loteService = loteService;
    }

    @PostMapping
    public ResponseEntity<LoteResponse> create(
            @PathVariable Long eventId,
            @Valid @RequestBody LoteRequest request
    ) {
        Lote lote = loteService.create(
                eventId,
                request.name(),
                request.price(),
                request.totalQuantity(),
                request.saleStart(),
                request.saleEnd()
        );
        URI location = URI.create("/api/events/" + eventId + "/batches/" + lote.getId());
        return ResponseEntity.created(location).body(LoteResponse.from(lote));
    }

    @GetMapping("/{batchId}")
    public LoteResponse getByEventAndId(
            @PathVariable Long eventId,
            @PathVariable Long batchId
    ) {
        return LoteResponse.from(loteService.findByEventoAndId(eventId, batchId));
    }

    @GetMapping
    public List<LoteResponse> list(@PathVariable Long eventId) {
        return loteService.findByEvento(eventId).stream()
                .map(LoteResponse::from)
                .toList();
    }
}
