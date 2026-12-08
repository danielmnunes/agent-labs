package br.dev.eventos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reserva temporária de uma quantidade de ingressos de um lote. A
 * disponibilidade em si é um atributo do lote: a reserva apenas registra o
 * quanto foi segurado e até quando.
 */
@Entity
@Table(name = "reservations")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Lote lote;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservaStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    protected Reserva() {
    }

    private Reserva(Lote lote, int quantity, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.lote = lote;
        this.quantity = quantity;
        this.status = ReservaStatus.ACTIVE;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public static Reserva criar(Lote lote, Integer quantity, LocalDateTime createdAt, LocalDateTime expiresAt) {
        List<ValidationError> errors = new ArrayList<>();
        if (lote == null) {
            errors.add(new ValidationError("batchId", "é obrigatório"));
        }
        if (quantity == null) {
            errors.add(new ValidationError("quantity", "é obrigatório"));
        } else if (quantity <= 0) {
            errors.add(new ValidationError("quantity", "deve ser maior que zero"));
        }
        if (createdAt == null) {
            errors.add(new ValidationError("createdAt", "é obrigatório"));
        }
        if (expiresAt == null) {
            errors.add(new ValidationError("expiresAt", "é obrigatório"));
        } else if (createdAt != null && !expiresAt.isAfter(createdAt)) {
            errors.add(new ValidationError("expiresAt", "deve ser posterior a createdAt"));
        }
        if (!errors.isEmpty()) {
            throw new DomainValidationException(errors);
        }
        return new Reserva(lote, quantity, createdAt, expiresAt);
    }

    public void confirmar() {
        if (status != ReservaStatus.ACTIVE) {
            throw conflito("confirmar");
        }
        status = ReservaStatus.CONFIRMED;
    }

    /**
     * Cancela uma reserva ativa. Repetir o cancelamento em uma reserva já
     * cancelada é idempotente; qualquer outro estado terminal é conflito.
     */
    public void cancelar() {
        if (status == ReservaStatus.CANCELLED) {
            return;
        }
        if (status != ReservaStatus.ACTIVE) {
            throw conflito("cancelar");
        }
        status = ReservaStatus.CANCELLED;
    }

    /**
     * Expira uma reserva ativa. Repetir em uma reserva já expirada é
     * idempotente; cancelada ou confirmada não expira.
     */
    public void expirar() {
        if (status == ReservaStatus.EXPIRED) {
            return;
        }
        if (status != ReservaStatus.ACTIVE) {
            throw conflito("expirar");
        }
        status = ReservaStatus.EXPIRED;
    }

    /**
     * Uma reserva está vencida quando ainda está ativa e o instante de
     * expiração já foi alcançado (o vencimento é inclusivo).
     */
    public boolean estaExpirada(LocalDateTime agora) {
        return status == ReservaStatus.ACTIVE && !expiresAt.isAfter(agora);
    }

    private ReservationConflictException conflito(String operacao) {
        return new ReservationConflictException(
                "Não é possível " + operacao + " a reserva "
                        + (id == null ? "nova" : "com id " + id)
                        + " no estado " + status + ".");
    }

    public Long getId() {
        return id;
    }

    public Lote getLote() {
        return lote;
    }

    public int getQuantity() {
        return quantity;
    }

    public ReservaStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}
