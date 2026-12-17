package br.com.fiap.restaurante.user.repository;

import br.com.fiap.restaurante.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByLoginIgnoreCase(String login);

    Optional<User> findByLoginIgnoreCase(String login);
}
