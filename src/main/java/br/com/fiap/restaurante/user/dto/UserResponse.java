package br.com.fiap.restaurante.user.dto;

import br.com.fiap.restaurante.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String login,
        AddressResponse address,
        Boolean restaurantOwner,
        LocalDateTime updatedAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getLogin(),
                AddressResponse.from(user.getAddress()),
                user.getRestaurantOwner(),
                user.getUpdatedAt()
        );
    }
}