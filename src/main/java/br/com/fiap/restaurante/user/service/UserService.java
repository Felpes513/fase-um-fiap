package br.com.fiap.restaurante.user.service;

import br.com.fiap.restaurante.user.dto.CreateUserRequest;
import br.com.fiap.restaurante.user.dto.UserResponse;
import br.com.fiap.restaurante.user.entity.User;
import br.com.fiap.restaurante.user.exception.DuplicateUserDataException;
import br.com.fiap.restaurante.user.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repository) { this.repository = repository; }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email()))
            throw new DuplicateUserDataException("E-mail já cadastrado.");
        if (repository.existsByLoginIgnoreCase(request.login()))
            throw new DuplicateUserDataException("Login já cadastrado.");

        User user = new User(request.name().trim(), request.email().trim().toLowerCase(),
                request.login().trim(), passwordEncoder.encode(request.password()),
                request.address().trim(), request.userType());
        return UserResponse.from(repository.save(user));
    }
}
