package br.dev.eventos.domain;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        this(resource + " com id " + id + " não encontrado");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
