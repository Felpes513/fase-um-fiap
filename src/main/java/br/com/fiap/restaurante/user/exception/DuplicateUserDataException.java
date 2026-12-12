package br.com.fiap.restaurante.user.exception;

public class DuplicateUserDataException extends RuntimeException {
    public DuplicateUserDataException(String message) { super(message); }
}
