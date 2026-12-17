package br.com.fiap.restaurante.auth.security;

import br.com.fiap.restaurante.user.entity.User;

import java.util.UUID;
import java.util.List;

public class AuthenticatedUser extends org.springframework.security.core.userdetails.User {

    private final UUID id;
    private final String name;

    public AuthenticatedUser(User user) {
        super(
                user.getLogin(),
                user.getPassword(),
                List.of()
        );

        this.id = user.getId();
        this.name = user.getName();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "AuthenticatedUser[credentials=REDACTED]";
    }
}
