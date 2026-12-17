package br.com.fiap.restaurante.auth.exception;

public class AuthenticationFailureException extends RuntimeException {
    public AuthenticationFailureException(Throwable cause) {
        super("Falha interna na autenticação.", cause);
    }
}
