package br.com.fiap.restaurante.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "O login é obrigatório.")
        @Size(max = 60, message = "O login deve possuir até 60 caracteres.")
        String login,

        @NotBlank(message = "A senha é obrigatória.")
        String password

) {

    @Override
    public String toString() {
        return "LoginRequest[credentials=REDACTED]";
    }
}