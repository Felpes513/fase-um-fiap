package br.com.fiap.restaurante.user.controller;

import br.com.fiap.restaurante.user.dto.CreateUserRequest;
import br.com.fiap.restaurante.user.dto.UserResponse;
import br.com.fiap.restaurante.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return service.create(request);
    }
}
