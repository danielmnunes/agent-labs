package br.dev.eventos.domain;

import java.util.List;

public class DomainValidationException extends RuntimeException {

    private final List<ValidationError> errors;

    public DomainValidationException(List<ValidationError> errors) {
        super("Regra de domínio violada");
        this.errors = List.copyOf(errors);
    }

    public List<ValidationError> errors() {
        return errors;
    }
}
