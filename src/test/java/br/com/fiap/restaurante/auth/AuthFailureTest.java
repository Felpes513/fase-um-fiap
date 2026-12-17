package br.com.fiap.restaurante.auth;

import br.com.fiap.restaurante.auth.controller.AuthController;
import br.com.fiap.restaurante.auth.security.AuthenticatedUser;
import br.com.fiap.restaurante.auth.service.AuthService;
import br.com.fiap.restaurante.auth.service.JwtService;
import br.com.fiap.restaurante.user.exception.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtEncodingException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthFailureTest {
    private final AuthenticationManager manager = mock(AuthenticationManager.class);
    private final JwtService jwt = mock(JwtService.class);

    @Test
    void databaseFailure() throws Exception {
        when(manager.authenticate(any())).thenThrow(new DataAccessResourceFailureException("internal"));
        expectServerError();
        verifyNoInteractions(jwt);
    }

    @Test
    void signingFailure() throws Exception {
        var auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(mock(AuthenticatedUser.class));
        when(manager.authenticate(any())).thenReturn(auth);
        when(jwt.generateToken(any())).thenThrow(new JwtEncodingException("internal"));
        expectServerError();
    }

    private void expectServerError() throws Exception {
        var controller = new AuthController(new AuthService(manager, jwt));
        MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new ApiExceptionHandler()).build()
                .perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"ana\",\"password\":\"Senha123\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Falha interna na autenticação."));
    }
}
