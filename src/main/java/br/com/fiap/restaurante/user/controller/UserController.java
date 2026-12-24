package br.com.fiap.restaurante.user.controller;

import br.com.fiap.restaurante.user.dto.ChangePasswordRequest;
import br.com.fiap.restaurante.user.dto.CreateUserRequest;
import br.com.fiap.restaurante.user.dto.UserResponse;
import br.com.fiap.restaurante.user.entity.User;
import br.com.fiap.restaurante.user.service.UserService;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import java.awt.print.Pageable;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }

    @io.swagger.v3.oas.annotations.Operation(summary = "Cadastro público de usuário")
    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return service.create(request);
    }

    @PatchMapping("/change-password")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProblemDetail> changePassword(@RequestBody @Valid ChangePasswordRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        if (userId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Unknown user"));
        }
        service.changePassword(userId, request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.OK, "Password changed successfully"));
    }

    // Funcionalidade de pesquisa de usuários
    //GET /api/v1/users?name={name}

    @GetMapping
    public ResponseEntity<UserResponse> pesquisarPorLogin(@PathVariable @NotNull CreateUserRequest createUserRequest) {

        UserResponse userResponse = service.pesquisarPorLogin(createUserRequest.login());
        return ResponseEntity.ok(userResponse);

    }

    // Funcionalidade de atualização de usuários
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> atualizar(@PathVariable @NotNull Long id, @RequestBody @Valid UserResponse dto) {
        UserResponse atualizado = service.atualizarById(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    // Funcionalidade de exclusão de usuários
    @DeleteMapping("/{id}")
    public ResponseEntity<UserResponse> excluir(@PathVariable @NotNull Long id) {
        service.excluirById(id);
        return ResponseEntity.noContent().build();
    }
}
