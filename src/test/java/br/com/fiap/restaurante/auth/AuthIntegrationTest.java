package br.com.fiap.restaurante.auth;

import br.com.fiap.restaurante.user.dto.AddressRequest;
import br.com.fiap.restaurante.user.dto.CreateUserRequest;
import br.com.fiap.restaurante.user.entity.UserType;
import br.com.fiap.restaurante.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@AutoConfigureMockMvc(printOnlyOnFailure = false, print = org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint.NONE)
@Transactional
class AuthIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserService users;
    @Autowired JwtDecoder decoder;
    @Autowired ObjectMapper mapper;

    private ResultActions login(String json) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String register() {
        var address = new AddressRequest("01310100", "Paulista", 100, "São Paulo", "SP", "Brasil");
        return users.create(new CreateUserRequest("Ana", "ana@example.com", "ana", " Senha123 ",
                address, UserType.CLIENTE)).id().toString();
    }

    @Test
    void authenticatesWithoutChangingPasswordAndChecksBearer() throws Exception {
        String id = register();
        var response = login("{\"login\":\"ANA\",\"password\":\" Senha123 \"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Bem-vindo, Ana!"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn().getResponse();
        String token = mapper.readTree(response.getContentAsByteArray()).get("accessToken").asString();
        var jwt = decoder.decode(token);
        assertEquals(id, jwt.getSubject());
        assertEquals("RS256", jwt.getHeaders().get("alg"));
        mvc.perform(get("/").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
        mvc.perform(get("/").header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
    }

    @Test
    void sameErrorForUnknownUserAndWrongPassword() throws Exception {
        register();
        for (String login : new String[]{"ana", "unknown"}) {
            login("{\"login\":\"" + login + "\",\"password\":\"Senha123\"}")
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Credenciais inválidas."))
                    .andExpect(jsonPath("$.accessToken").doesNotExist());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"login\":\"ana\"}", "{\"password\":\"secret\"}", "{", "{}"})
    void invalidRequests(String body) throws Exception {
        login(body).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }
}
