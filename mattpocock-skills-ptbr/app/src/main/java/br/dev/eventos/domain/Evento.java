package br.dev.eventos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @Column(length = 255)
    private String venue;

    protected Evento() {
    }

    private Evento(String name, String description, LocalDateTime startsAt, LocalDateTime endsAt, String venue) {
        this.name = name;
        this.description = description;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.venue = venue;
    }

    public static Evento create(
            String name,
            String description,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            String venue
    ) {
        List<ValidationError> errors = new ArrayList<>();
        if (name == null || name.isBlank()) {
            errors.add(new ValidationError("name", "não deve estar vazio"));
        }
        if (startsAt == null) {
            errors.add(new ValidationError("startsAt", "é obrigatório"));
        }
        if (endsAt == null) {
            errors.add(new ValidationError("endsAt", "é obrigatório"));
        }
        if (startsAt != null && endsAt != null && !startsAt.isBefore(endsAt)) {
            errors.add(new ValidationError("endsAt", "deve ser posterior a startsAt"));
        }
        if (!errors.isEmpty()) {
            throw new DomainValidationException(errors);
        }
        return new Evento(name.strip(), trimToNull(description), startsAt, endsAt, trimToNull(venue));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public String getVenue() {
        return venue;
    }
}
