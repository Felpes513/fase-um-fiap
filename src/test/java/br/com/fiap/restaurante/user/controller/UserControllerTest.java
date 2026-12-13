
package br.com.fiap.restaurante.user.controller;

import br.com.fiap.restaurante.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
}
