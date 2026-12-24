package br.com.fiap.restaurante.user.repository;

import br.com.fiap.restaurante.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByLoginIgnoreCase(String login);

    User findByLoginIgnoreCase(String login);
}
