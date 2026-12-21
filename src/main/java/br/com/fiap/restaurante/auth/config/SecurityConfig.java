package br.com.fiap.restaurante.auth.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.DispatcherType;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(
                        UserDetailsService userDetailsService,
                        PasswordEncoder passwordEncoder) {
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

                provider.setPasswordEncoder(passwordEncoder);

                return new ProviderManager(provider);
        }

        @Bean
        AuthenticationEntryPoint authenticationRequiredEntryPoint(
                        ObjectMapper objectMapper) {

                return (request, response, exception) -> {

                        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                        HttpStatus.UNAUTHORIZED,
                                        "Full authentication is required to access this resource");
                        problem.setTitle("Unauthorized");
                        problem.setInstance(URI.create(request.getRequestURI()));

                        response.setStatus(HttpStatus.UNAUTHORIZED.value());

                        response.setContentType("application/problem+json");
                        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    
                        objectMapper.writeValue(response.getOutputStream(), problem);
                };
        }

        @Bean
        public AuthenticationEntryPoint invalidTokenEntryPoint(ObjectMapper objectMapper) {
                return (request, response, exception) -> {
                        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                        HttpStatus.UNAUTHORIZED,
                                        "The access token is invalid or has expired. Please obtain a new token and try again.");
                        problem.setTitle("Token is invalid or has expired");
                        problem.setInstance(URI.create(request.getRequestURI()));

                        response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

                        objectMapper.writeValue(response.getOutputStream(), problem);
                };
        }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("authenticationRequiredEntryPoint")
            AuthenticationEntryPoint authenticationRequiredEntryPoint,
            @Qualifier("invalidTokenEntryPoint")
            AuthenticationEntryPoint invalidTokenEntryPoint
    ) throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/users",
                                "/api/v1/auth/login"
                        ).permitAll()
                        
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/users/change-password")
                        .authenticated()
                        
                        .anyRequest().denyAll()
                )
                .exceptionHandling( exception -> exception
                        .authenticationEntryPoint(authenticationRequiredEntryPoint)
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(invalidTokenEntryPoint)
                )

                .build();
    }
}