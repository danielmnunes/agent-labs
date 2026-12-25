package br.dev.eventos.persistence;

import br.dev.eventos.domain.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    List<Lote> findByEventoIdOrderByIdAsc(Long eventoId);

    Optional<Lote> findByIdAndEventoId(Long id, Long eventoId);

    /**
     * Decremento atômico e condicional da disponibilidade. O banco avalia o
     * WHERE com a linha travada, então duas reservas concorrentes nunca
     * enxergam a mesma quantidade disponível. Retorna 0 quando não há
     * ingressos suficientes (ou o lote não existe).
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
            UPDATE ticket_batches
            SET available_quantity = available_quantity - :quantity
            WHERE id = :batchId AND available_quantity >= :quantity
            """, nativeQuery = true)
    int decrementarDisponibilidade(@Param("batchId") Long batchId, @Param("quantity") int quantity);

    /**
     * Devolve ingressos ao lote (cancelamento ou expiração). O CHECK do banco
     * garante que a quantidade nunca ultrapasse o total do lote.
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
            UPDATE ticket_batches
            SET available_quantity = available_quantity + :quantity
            WHERE id = :batchId
            """, nativeQuery = true)
    int devolverDisponibilidade(@Param("batchId") Long batchId, @Param("quantity") int quantity);
}
