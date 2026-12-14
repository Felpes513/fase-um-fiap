package br.com.fiap.restaurante.user.dto;

import br.com.fiap.restaurante.domain.User;
import br.com.fiap.restaurante.domain.UserType;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String login,
        AddressResponse address,
        UserType userType,
        LocalDateTime updatedAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getLogin(),
                AddressResponse.from(user.getAddress()),
                user.getUserType(),
                user.getUpdatedAt()
        );
    }
}