package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UsuarioApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cadastraConsultaAtualizaEExcluiUsuario() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        String local = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Rita Porto", "RITA@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("rita@example.com"))
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(local))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Rita Porto"));

        mockMvc.perform(put(local)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Rita Alves", "rita@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Rita Alves"));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(jsonPath("$", hasSize(6)));

        mockMvc.perform(delete(local))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(local))
                .andExpect(status().isNotFound());
    }

    @Test
    void trataDadosInvalidosEEmailDuplicado() throws Exception {
        mockMvc.perform(get("/api/usuarios/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O ID deve ser positivo."));

        mockMvc.perform(get("/api/usuarios/abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados(" ", "email-invalido")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("Informe o nome."))
                .andExpect(jsonPath("$.erros.email").value("Informe um e-mail válido."));

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Outra pessoa", "AMANDA@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um usuário com esse e-mail."));
    }

    private String dados(String nome, String email) {
        return """
                {"nome":"%s","email":"%s","cidade":"Salvador","telefone":"(71) 90000-0000"}
                """.formatted(nome, email);
    }
}
