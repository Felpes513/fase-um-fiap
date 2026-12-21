
package br.com.fiap.restaurante.user.controller;

import br.com.fiap.restaurante.user.dto.ChangePasswordRequest;
import br.com.fiap.restaurante.user.entity.User;
import br.com.fiap.restaurante.user.exception.ApiExceptionHandler;
import br.com.fiap.restaurante.user.exception.DadosDivergentesException;
import br.com.fiap.restaurante.user.exception.UsuarioDesconhecidoException;
import br.com.fiap.restaurante.user.repository.UserRepository;
import br.com.fiap.restaurante.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import java.util.UUID;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:users-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateUserAndReturnTimestampWithoutExposingPassword() throws Exception {

        String body = """
                {
                    "name": "Maria Silva",
                    "email": "maria@email.com",
                    "login": "maria",
                    "password": "SenhaSegura123",
                    "address": {
                        "zipCode": "13000000",
                        "street": "Rua das Flores",
                        "number": 100,
                        "city": "Campinas",
                        "state": "São Paulo",
                        "country": "Brasil"
                    },
                    "userType": "CLIENTE"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name").value("Maria Silva"))
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.login").value("maria"))
                .andExpect(jsonPath("$.address.zipCode").value("13000000"))
                .andExpect(jsonPath("$.userType").value("CLIENTE"))
                .andExpect(jsonPath("$.lastUpdatedAt", notNullValue()))
                .andExpect(jsonPath("$.password").doesNotExist());

        var saved = userRepository.findAll().get(0);

        org.junit.jupiter.api.Assertions.assertNotEquals(
                "SenhaSegura123", saved.getPassword()
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                saved.getPassword().startsWith("$2a$")
        );

        org.junit.jupiter.api.Assertions.assertNotNull(
                saved.getLastUpdatedAt()
        );
    }

    @Test
    void shouldRejectMissingRequiredFields() throws Exception {

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
    }

    @Test
    void shouldRejectDuplicateEmailWithConflict() throws Exception {

        String body = """
                {
                    "name": "Maria Silva",
                    "email": "maria@email.com",
                    "login": "maria",
                    "password": "SenhaSegura123",
                    "address": {
                        "zipCode": "13000000",
                        "street": "Rua das Flores",
                        "number": 100,
                        "city": "Campinas",
                        "state": "São Paulo",
                        "country": "Brasil"
                    },
                    "userType": "CLIENTE"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        String duplicate = body.replace(
                "\"login\": \"maria\"",
                "\"login\": \"maria2\""
        );

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicate))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de cadastro"));
    }

    @Test
    void deveConfirmarAlteracaoDeSenha() {
        UserService service = mock(UserService.class);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000010");
        org.springframework.security.oauth2.jwt.Jwt jwt = mock(org.springframework.security.oauth2.jwt.Jwt.class);
        ChangePasswordRequest request =
                new ChangePasswordRequest("SenhaAtual123", "NovaSenha456");
        when(jwt.getSubject()).thenReturn(userId.toString());

        var response = new UserController(service).changePassword(request, jwt);

        verify(service).changePassword(
                userId,
                request
        );
        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals(
                "Password changed successfully",
                response.getBody().getDetail()
        );
    }

    @Test
    void deveRetornarErroQuandoServicoRejeitaSenhaAtual() {
        UserService service = mock(UserService.class);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        org.springframework.security.oauth2.jwt.Jwt jwt = mock(org.springframework.security.oauth2.jwt.Jwt.class);
        ChangePasswordRequest request =
                new ChangePasswordRequest("SenhaErrada123", "NovaSenha456");
        when(jwt.getSubject()).thenReturn(userId.toString());
        doThrow(new DadosDivergentesException("Invalid data"))
                .when(service)
                .changePassword(userId, request);

        assertThrows(
                DadosDivergentesException.class,
                () -> new UserController(service).changePassword(request, jwt)
        );

        verify(service).changePassword(userId, request);
    }

    @Test
    void deveRejeitarPayloadInvalidoSemChamarServico() throws Exception {
        UserService service = mock(UserService.class);
        MockMvc controllerMock = MockMvcBuilders
                .standaloneSetup(new UserController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000012");

        controllerMock.perform(patch("/api/v1/users/change-password")
                        .with(jwt().jwt(token -> token
                                .subject(userId.toString())
                                .tokenValue("mock-token")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "currentPassword": "123",
                                    "newPassword": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(service);
    }

    @Test
    void deveCodificarNovaSenhaESalvarUsuario() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        User user = mock(User.class);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000013");
        ChangePasswordRequest request =
                new ChangePasswordRequest("SenhaAtual123", "NovaSenha456");

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("SenhaAtual123", "hash-atual")).thenReturn(true);
        when(user.getPassword()).thenReturn("hash-atual");
        when(passwordEncoder.encode("NovaSenha456")).thenReturn("hash-novo");
        when(repository.save(user)).thenReturn(user);

        new UserService(repository, passwordEncoder).changePassword(userId, request);

        verify(user).setPassword("hash-novo");
        verify(repository).save(user);
    }

    @Test
    void naoDeveCodificarOuSalvarQuandoSenhaAtualNaoConfere() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        User user = mock(User.class);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000014");
        ChangePasswordRequest request =
                new ChangePasswordRequest("SenhaIncorreta", "NovaSenha456");

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(user.getPassword()).thenReturn("hash-atual");
        when(passwordEncoder.matches("SenhaIncorreta", "hash-atual")).thenReturn(false);

        assertThrows(
                DadosDivergentesException.class,
                () -> new UserService(repository, passwordEncoder)
                        .changePassword(userId, request)
        );

        verify(passwordEncoder, never()).encode(any());
        verify(user, never()).setPassword(any());
        verify(repository, never()).save(any());
    }

    @Test
    void deveFalharQuandoUsuarioNaoExisteNoServicoMockado() {
        UserRepository repository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000015");
        ChangePasswordRequest request =
                new ChangePasswordRequest("SenhaAtual123", "NovaSenha456");

        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(
                UsuarioDesconhecidoException.class,
                () -> new UserService(repository, passwordEncoder)
                        .changePassword(userId, request)
        );

        verifyNoInteractions(passwordEncoder);
    }

        @Test
        void deveRetornarErroUsuarioNaoEncontrado() throws Exception {
        UUID unknownUserId = UUID.fromString(
                "00000000-0000-0000-0000-000000000999"
        );

        mockMvc.perform(patch("/api/v1/users/change-password")
                        .with(jwt().jwt(token ->
                                token.subject(unknownUserId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                        "currentPassword": "SenhaAtual123",
                                        "newPassword": "NovaSenha456"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Unknown user"));
        }

}
