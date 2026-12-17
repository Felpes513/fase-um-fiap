package br.com.fiap.restaurante.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AddressRequest(

        @NotBlank
        @Size(min = 8, max = 8)
        String zipCode,

        @NotBlank
        @Size(max = 50)
        String street,

        @NotNull
        @Positive
        Integer number,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        String state,

        @NotBlank
        String country

) {}