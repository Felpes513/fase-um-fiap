package br.com.fiap.restaurante.auth.service;

import br.com.fiap.restaurante.auth.dto.LoginRequest;
import br.com.fiap.restaurante.auth.dto.LoginResponse;
import br.com.fiap.restaurante.auth.exception.InvalidCredentialsException;
import br.com.fiap.restaurante.auth.exception.AuthenticationFailureException;
import br.com.fiap.restaurante.auth.security.AuthenticatedUser;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        try {
            return authenticate(request);
        } catch (InvalidCredentialsException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new AuthenticationFailureException(ex);
        }
    }

    private LoginResponse authenticate(LoginRequest request) {

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidCredentialsException();
        }

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.login().trim(),
                            request.password()
                    )
            );

        } catch (BadCredentialsException | UsernameNotFoundException exception) {
            throw new InvalidCredentialsException();
        }

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        Jwt jwt = jwtService.generateToken(user);

        long expiresIn = Duration.between(
                jwt.getIssuedAt(),
                jwt.getExpiresAt()
        ).toSeconds();

        return new LoginResponse(
                "Bem-vindo, " + user.getName() + "!",
                jwt.getTokenValue(),
                "Bearer",
                expiresIn
        );
    }
}