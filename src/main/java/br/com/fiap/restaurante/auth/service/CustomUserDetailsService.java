package br.com.fiap.restaurante.auth.service;

import br.com.fiap.restaurante.auth.security.AuthenticatedUser;
import br.com.fiap.restaurante.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository repository;

    public CustomUserDetailsService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {

        return repository.findByLoginIgnoreCase(username.trim())
                .map(AuthenticatedUser::new)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Credenciais inválidas."
                        )
                );
    }
}