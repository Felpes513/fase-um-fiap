
package br.com.fiap.restaurante.user;

import br.com.fiap.restaurante.domain.User;
import br.com.fiap.restaurante.domain.UserType;
import br.com.fiap.restaurante.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:restaurante;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository repository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    void deveCadastrarUsuarioComSucesso() throws Exception {

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(
                                "João da Silva",
                                "joao@email.com",
                                "joaosilva"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("João da Silva"))
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.login").value("joaosilva"))
                .andExpect(jsonPath("$.address.zipCode").value("13000000"))
                .andExpect(jsonPath("$.address.street").value("Rua das Flores"))
                .andExpect(jsonPath("$.address.number").value(100))
                .andExpect(jsonPath("$.userType").value("CLIENTE"))
                .andExpect(jsonPath("$.updatedAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist());

        assertEquals(1, repository.count());
    }

    @Test
    void deveCadastrarDonoDeRestaurante() throws Exception {
        String request = requestBody(
                "Ana Restaurante",
                "ana@email.com",
                "ana"
        ).replace("\"userType\": \"CLIENTE\"", "\"userType\": \"DONO_RESTAURANTE\"");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userType").value("DONO_RESTAURANTE"));

        assertEquals(UserType.DONO_RESTAURANTE, repository.findAll().get(0).getUserType());
    }

    @Test
    void naoDeveCadastrarEmailDuplicado() throws Exception {

        cadastrar("joao@email.com", "joaosilva");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(
                                "Maria Silva",
                                "joao@email.com",
                                "mariasilva"
                        )))
                .andExpect(status().isConflict());

        assertEquals(1, repository.count());
    }

    @Test
    void naoDeveCadastrarLoginDuplicado() throws Exception {

        cadastrar("joao@email.com", "joaosilva");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(
                                "Maria Silva",
                                "maria@email.com",
                                "joaosilva"
                        )))
                .andExpect(status().isConflict());

        assertEquals(1, repository.count());
    }

    @Test
    void naoDeveCadastrarUsuarioComDadosInvalidos() throws Exception {

        String jsonInvalido = """
                {
                    "name": "",
                    "email": "email-invalido",
                    "login": "",
                    "password": "123",
                    "address": {
                        "zipCode": "",
                        "street": "",
                        "number": null,
                        "city": "",
                        "state": "",
                        "country": ""
                    },
                    "userType": null
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest());

        assertEquals(0, repository.count());
    }

    @Test
    void deveArmazenarSenhaComBcrypt() throws Exception {

        cadastrar("joao@email.com", "joaosilva");

        User user = repository.findAll().get(0);

        assertNotEquals("Senha123", user.getHashPassword());

        assertTrue(
                passwordEncoder.matches("Senha123", user.getHashPassword())
        );
    }

    @Test
    void devePreencherDataDeAtualizacaoAutomaticamente() throws Exception {

        cadastrar("joao@email.com", "joaosilva");

        User user = repository.findAll().get(0);

        assertNotNull(user.getUpdatedAt());
    }

    private void cadastrar(String email, String login) throws Exception {

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(
                                "João da Silva",
                                email,
                                login
                        )))
                .andExpect(status().isCreated());
    }

    private String requestBody(String name, String email, String login) {

        return """
                {
                    "name": "%s",
                    "email": "%s",
                    "login": "%s",
                    "password": "Senha123",
                    "address": {
                        "zipCode": "13000000",
                        "street": "Rua das Flores",
                        "number": 100,
                        "city": "Campinas",
                        "state": "SP",
                        "country": "Brasil"
                    },
                    "userType": "CLIENTE"
                }
                """.formatted(name, email, login);
    }
}
