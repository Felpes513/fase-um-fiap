package br.com.fiap.restaurante.auth.dto;

public record LoginResponse(

        String message,
        String accessToken,
        String tokenType,
        long expiresIn

) {

    @Override
    public String toString() {
        return "LoginResponse[accessToken=REDACTED]";
    }
}