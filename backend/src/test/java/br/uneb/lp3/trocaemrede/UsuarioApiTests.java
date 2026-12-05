package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class UsuarioApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cadastraConsultaAtualizaEExcluiPropriaConta() throws Exception {
        String email = "rita@example.com";
        String local = mockMvc.perform(comCsrf(post("/api/usuarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro("Rita Porto", "RITA@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andReturn().getResponse().getHeader("Location");

        MockHttpSession sessao = entrar(email);

        mockMvc.perform(get(local).session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Rita Porto"));

        mockMvc.perform(comCsrf(put(local)).session(sessao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Rita Alves", email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Rita Alves"));

        mockMvc.perform(get("/api/usuarios").session(sessao))
                .andExpect(jsonPath("$", hasSize(6)));

        mockMvc.perform(comCsrf(delete(local)).session(sessao))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/sessao"))
                .andExpect(status().isNoContent());
        mockMvc.perform(comCsrf(post("/api/sessao")).param("email", email).param("senha", "lp3-demo-2026"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void trataDadosInvalidosEEmailDuplicado() throws Exception {
        MockHttpSession sessao = entrar("amanda@example.com");

        mockMvc.perform(get("/api/usuarios/-1").session(sessao))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O ID deve ser positivo."));

        mockMvc.perform(get("/api/usuarios/abc").session(sessao))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/usuarios/99999").session(sessao))
                .andExpect(status().isNotFound());

        mockMvc.perform(comCsrf(post("/api/usuarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro(" ", "email-invalido")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros['dados.nome']").value("Informe o nome."))
                .andExpect(jsonPath("$.erros['dados.email']").value("Informe um e-mail válido."));

        mockMvc.perform(comCsrf(post("/api/usuarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro("Outra pessoa", "AMANDA@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um usuário com esse e-mail."));
    }

    @Test
    void protegeContaComSessaoECsrf() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/sessao").param("email", "amanda@example.com").param("senha", "lp3-demo-2026"))
                .andExpect(status().isForbidden());
        mockMvc.perform(comCsrf(post("/api/sessao")).param("email", "amanda@example.com").param("senha", "errada"))
                .andExpect(status().isUnauthorized());

        MockHttpSession amanda = entrar("amanda@example.com");
        MockHttpSession bruno = entrar("bruno@example.com");

        mockMvc.perform(get("/api/sessao").session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("amanda@example.com"));

        int idBruno = JsonPath.read(
                mockMvc.perform(get("/api/sessao").session(bruno)).andReturn().getResponse().getContentAsString(), "$.id");
        mockMvc.perform(comCsrf(put("/api/usuarios/{id}", idBruno)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Outro nome", "outro@example.com")))
                .andExpect(status().isForbidden());
        mockMvc.perform(comCsrf(delete("/api/usuarios/{id}", idBruno)).session(amanda))
                .andExpect(status().isForbidden());

        mockMvc.perform(comCsrf(delete("/api/sessao")).session(amanda))
                .andExpect(status().isNoContent());
        assertTrue(amanda.isInvalid());
        mockMvc.perform(get("/api/sessao").session(bruno))
                .andExpect(jsonPath("$.email").value("bruno@example.com"));
    }

    private MockHttpSession entrar(String email) throws Exception {
        return (MockHttpSession) mockMvc.perform(comCsrf(post("/api/sessao"))
                        .param("email", email).param("senha", "lp3-demo-2026"))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }

    private MockHttpServletRequestBuilder comCsrf(MockHttpServletRequestBuilder requisicao) throws Exception {
        Cookie token = mockMvc.perform(get("/api/sessao")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return requisicao.cookie(token).header("X-XSRF-TOKEN", token.getValue());
    }

    private String cadastro(String nome, String email) {
        return """
                {"dados":%s,"senha":"lp3-demo-2026"}
                """.formatted(dados(nome, email));
    }

    private String dados(String nome, String email) {
        return """
                {"nome":"%s","email":"%s","cidade":"Salvador","telefone":"(71) 90000-0000"}
                """.formatted(nome, email);
    }
}
