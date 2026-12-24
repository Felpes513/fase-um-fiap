
package br.com.fiap.restaurante.user.service;

import br.com.fiap.restaurante.user.dto.ChangePasswordRequest;
import br.com.fiap.restaurante.user.dto.CreateUserRequest;
import br.com.fiap.restaurante.user.dto.UserResponse;
import br.com.fiap.restaurante.user.entity.Address;
import br.com.fiap.restaurante.user.entity.User;
import br.com.fiap.restaurante.user.exception.DadosDivergentesException;
import br.com.fiap.restaurante.user.exception.DuplicateUserDataException;
import br.com.fiap.restaurante.user.exception.UsuarioDesconhecidoException;
import br.com.fiap.restaurante.user.repository.UserRepository;

import java.util.UUID;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest dto) {
        User user = repository.findById(userId).orElseThrow(UsuarioDesconhecidoException::new);

        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new DadosDivergentesException("Invalid data.");
        }
        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        repository.save(user);
    }


    public UserResponse pesquisarPorLogin(@NotBlank @Size(max = 60) String login)  {

        return UserResponse.from(repository.findByLoginIgnoreCase(login));

    }

    public UserResponse atualizarById(Long id, UserResponse dto) {
        User user = modelMapper.map(dto, User.class);
        user = repository.save(user);
        return modelMapper.map(user, UserResponse.class);
    }

    public void excluirById(Long id) {
        repository.deleteById(id);
    }

}
