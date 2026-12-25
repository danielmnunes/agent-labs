package br.dev.eventos.web;

import br.dev.eventos.domain.Reserva;
import br.dev.eventos.service.ReservaService;
import br.dev.eventos.web.dto.ReservaRequest;
import br.dev.eventos.web.dto.ReservaResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    /**
     * O caminho é {@code /api/batches/{batchId}/reservations} por requisito do
     * produto, mesmo diferindo do padrão aninhado usado em lotes.
     */
    @PostMapping("/api/batches/{batchId}/reservations")
    public ResponseEntity<ReservaResponse> criar(
            @PathVariable Long batchId,
            @Valid @RequestBody ReservaRequest request
    ) {
        Reserva reserva = reservaService.criar(batchId, request.quantity());
        URI location = URI.create("/api/reservations/" + reserva.getId());
        return ResponseEntity.created(location).body(ReservaResponse.from(reserva));
    }

    @GetMapping("/api/reservations/{id}")
    public ReservaResponse consultar(@PathVariable Long id) {
        return ReservaResponse.from(reservaService.consultar(id));
    }

    @DeleteMapping("/api/reservations/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        reservaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
