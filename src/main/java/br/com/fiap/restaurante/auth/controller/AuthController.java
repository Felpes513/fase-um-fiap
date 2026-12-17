package br.com.fiap.restaurante.auth.controller;

import br.com.fiap.restaurante.auth.dto.LoginRequest;
import br.com.fiap.restaurante.auth.dto.LoginResponse;
import br.com.fiap.restaurante.auth.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Login público", description = "Autentica por login e senha e emite um JWT RS256. Não exige token.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginRequest.class),
                            examples = @ExampleObject(value = """
                                    {"login":"analima","password":"TesteLocal123!"}
                                    """))))
    @ApiResponse(responseCode = "200", description = "Login realizado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class),
                    examples = @ExampleObject(value = """
                            {"message":"Bem-vindo, Ana Lima!","accessToken":"<jwt>","tokenType":"Bearer","expiresIn":3600}
                            """)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = """
                            {"type":"about:blank","title":"Dados inválidos","status":400,"detail":"Verifique os campos obrigatórios e seus formatos.","instance":"/api/v1/auth/login"}
                            """)))
    @ApiResponse(responseCode = "401", description = "Unauthorized",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = """
                            {"type":"about:blank","title":"Unauthorized","status":401,"detail":"Credenciais inválidas.","instance":"/api/v1/auth/login"}
                            """)))
    @ApiResponse(responseCode = "500", description = "Internal Server Error",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(value = """
                            {"type":"about:blank","title":"Internal Server Error","status":500,"detail":"Falha interna na autenticação.","instance":"/api/v1/auth/login"}
                            """)))

    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authService.login(request));
    }
}
