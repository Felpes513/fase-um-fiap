package br.com.fiap.restaurante.user.dto;

import br.com.fiap.restaurante.user.entity.Address;

import java.util.UUID;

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