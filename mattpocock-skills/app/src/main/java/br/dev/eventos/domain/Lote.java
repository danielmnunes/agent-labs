package br.dev.eventos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ticket_batches")
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Evento evento;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "sale_start", nullable = false)
    private LocalDateTime saleStart;

    @Column(name = "sale_end", nullable = false)
    private LocalDateTime saleEnd;

    protected Lote() {
    }

    private Lote(
            Evento evento,
            String name,
            BigDecimal price,
            int totalQuantity,
            LocalDateTime saleStart,
            LocalDateTime saleEnd
    ) {
        this.evento = evento;
        this.name = name;
        this.price = price;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.saleStart = saleStart;
        this.saleEnd = saleEnd;
    }

    public static Lote create(
            Evento evento,
            String name,
            BigDecimal price,
            Integer totalQuantity,
            LocalDateTime saleStart,
            LocalDateTime saleEnd
    ) {
        List<ValidationError> errors = new ArrayList<>();
        if (evento == null) {
            errors.add(new ValidationError("eventId", "é obrigatório"));
        }
        if (name == null || name.isBlank()) {
            errors.add(new ValidationError("name", "não deve estar vazio"));
        }
        if (price == null) {
            errors.add(new ValidationError("price", "é obrigatório"));
        } else if (price.signum() < 0) {
            errors.add(new ValidationError("price", "deve ser maior ou igual a zero"));
        }
        if (totalQuantity == null) {
            errors.add(new ValidationError("totalQuantity", "é obrigatório"));
        } else if (totalQuantity <= 0) {
            errors.add(new ValidationError("totalQuantity", "deve ser maior que zero"));
        }
        if (saleStart == null) {
            errors.add(new ValidationError("saleStart", "é obrigatório"));
        }
        if (saleEnd == null) {
            errors.add(new ValidationError("saleEnd", "é obrigatório"));
        }
        if (saleStart != null && saleEnd != null && !saleStart.isBefore(saleEnd)) {
            errors.add(new ValidationError("saleEnd", "deve ser posterior a saleStart"));
        }
        if (!errors.isEmpty()) {
            throw new DomainValidationException(errors);
        }
        return new Lote(evento, name.strip(), price, totalQuantity, saleStart, saleEnd);
    }

    public Long getId() {
        return id;
    }

    public Evento getEvento() {
        return evento;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public LocalDateTime getSaleStart() {
        return saleStart;
    }

    public LocalDateTime getSaleEnd() {
        return saleEnd;
    }
}
