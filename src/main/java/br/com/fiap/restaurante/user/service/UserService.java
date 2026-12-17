
package br.com.fiap.restaurante.user.service;

import br.com.fiap.restaurante.user.dto.CreateUserRequest;
import br.com.fiap.restaurante.user.dto.UserResponse;
import br.com.fiap.restaurante.user.entity.Address;
import br.com.fiap.restaurante.user.entity.User;
import br.com.fiap.restaurante.user.exception.DuplicateUserDataException;
import br.com.fiap.restaurante.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.repository = repository;
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {

        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateUserDataException("E-mail já cadastrado.");
        }

        if (repository.existsByLoginIgnoreCase(request.login().trim())) {
            throw new DuplicateUserDataException("Login já cadastrado.");
        }

        Address address = new Address(
                request.address().zipCode().trim(),
                request.address().street().trim(),
                request.address().number(),
                request.address().city().trim(),
                request.address().state().trim(),
                request.address().country().trim()
        );

        User user = new User(
                request.name().trim(),
                request.email().trim().toLowerCase(),
                request.login().trim(),
                passwordEncoder.encode(request.password()),
                address,
                request.userType()
        );

        return UserResponse.from(repository.save(user));
    }
}
