package br.com.fiap.restaurante.user.dto;


import java.util.UUID;

import br.com.fiap.restaurante.domain.Address;

public record AddressResponse(
        UUID id,
        String zipCode,
        String street,
        Integer number,
        String city,
        String state,
        String country
) {

    public static AddressResponse from(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getZipCode(),
                address.getStreet(),
                address.getNumber(),
                address.getCity(),
                address.getState(),
                address.getCountry()
        );
    }
}