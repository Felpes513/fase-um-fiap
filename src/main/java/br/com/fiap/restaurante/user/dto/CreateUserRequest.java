package br.com.fiap.restaurante.user.dto;

import br.com.fiap.restaurante.user.entity.UserType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Email
        @Size(max = 180)
        String email,

        @NotBlank
        @Size(max = 60)
        String login,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotNull
        @Valid
        AddressRequest address,

        @NotNull
        UserType userType

) {
    @Override
    public String toString() {
        return "CreateUserRequest[credentials=REDACTED]";
    }
}
