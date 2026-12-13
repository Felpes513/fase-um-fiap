package br.com.fiap.restaurante.user.dto;

import br.com.fiap.restaurante.user.entity.User;
import br.com.fiap.restaurante.user.entity.UserType;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        String login,
        AddressResponse address,
        UserType userType,
        LocalDateTime lastUpdatedAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getLogin(),
                AddressResponse.from(user.getAddress()),
                user.getUserType(),
                user.getLastUpdatedAt()
        );
    }
}