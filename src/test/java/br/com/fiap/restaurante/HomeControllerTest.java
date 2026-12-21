package br.com.fiap.restaurante;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class HomeControllerTest {
    @Test
    void returnsApiNameAtRoot() throws Exception {
        MockMvcBuilders.standaloneSetup(new HomeController()).build()
                .perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Restaurantes FIAP - API de Pedidos"));
    }
}
