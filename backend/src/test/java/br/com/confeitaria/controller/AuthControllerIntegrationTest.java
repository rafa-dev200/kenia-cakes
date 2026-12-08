package br.com.confeitaria.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de integração: sobe a aplicação inteira (com banco H2 em memória)
// e faz requisições HTTP de verdade no login e numa rota protegida.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginComDadosCertosDevolveToken() throws Exception {
        mockMvc.perform(login("usuario-teste", "senha-teste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void loginComSenhaErradaDevolve401() throws Exception {
        mockMvc.perform(login("usuario-teste", "errada"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Usuário ou senha inválidos"));
    }

    @Test
    void depoisDe5ErrosBloqueiaMesmoComSenhaCerta() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(login("usuario-teste", "errada"))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(login("usuario-teste", "senha-teste"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.erro", containsString("15 minuto")));
    }

    @Test
    void rotaProtegidaSemTokenDevolve401() throws Exception {
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rotaProtegidaComTokenFunciona() throws Exception {
        MvcResult resultado = mockMvc.perform(login("usuario-teste", "senha-teste"))
                .andExpect(status().isOk())
                .andReturn();

        String token = resultado.getResponse().getContentAsString()
                .replaceAll(".*\"token\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        mockMvc.perform(get("/clientes").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.RequestBuilder login(String usuario, String senha) {
        return post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}");
    }
}
