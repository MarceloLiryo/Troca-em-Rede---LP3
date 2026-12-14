package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DesejoApiTests extends ApiAutenticadaTest {

    @Test
    void gerenciaListaDeDesejosEBloqueiaProprioAnuncioEDuplicata() throws Exception {
        mockMvc.perform(get("/api/desejos")).andExpect(status().isUnauthorized());

        MockHttpSession amanda = entrarDemonstracao("amanda@example.com");
        MockHttpSession bruno = entrarDemonstracao("bruno@example.com");
        long cameraAmanda = item("Câmera analógica");
        long mochilaBruno = item("Mochila de lona");

        // Não pode favoritar o próprio anúncio (409)
        mockMvc.perform(comCsrf(post("/api/desejos/{id}", cameraAmanda)).session(amanda))
                .andExpect(status().isConflict());

        // ID inválido (400) e inexistente (404)
        mockMvc.perform(comCsrf(post("/api/desejos/{id}", -1)).session(amanda))
                .andExpect(status().isBadRequest());
        mockMvc.perform(comCsrf(post("/api/desejos/{id}", 999999)).session(amanda))
                .andExpect(status().isNotFound());

        // Favorita mochila do Bruno (201)
        mockMvc.perform(comCsrf(post("/api/desejos/{id}", mochilaBruno)).session(amanda))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemId").value((int) mochilaBruno))
                .andExpect(jsonPath("$.titulo").value("Mochila de lona"));

        // Duplicado retorna 409
        mockMvc.perform(comCsrf(post("/api/desejos/{id}", mochilaBruno)).session(amanda))
                .andExpect(status().isConflict());

        // Lista desejos de Amanda
        mockMvc.perform(get("/api/desejos").session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Mochila de lona"));

        // Excluir item favoritado pelo dono não deve dar erro 500
        mockMvc.perform(comCsrf(delete("/api/itens/{id}", mochilaBruno)).session(bruno))
                .andExpect(status().isNoContent());

        // Lista de Amanda fica vazia após exclusão do item
        mockMvc.perform(get("/api/desejos").session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void removeItemDaListaDeDesejos() throws Exception {
        MockHttpSession amanda = entrarDemonstracao("amanda@example.com");
        long livroCamila = item("Livro de fotografia");

        mockMvc.perform(comCsrf(post("/api/desejos/{id}", livroCamila)).session(amanda))
                .andExpect(status().isCreated());
        mockMvc.perform(comCsrf(delete("/api/desejos/{id}", livroCamila)).session(amanda))
                .andExpect(status().isNoContent());
        mockMvc.perform(comCsrf(delete("/api/desejos/{id}", livroCamila)).session(amanda))
                .andExpect(status().isNotFound());
    }

    private long item(String titulo) {
        return banco.queryForObject("SELECT id FROM itens WHERE titulo = ?", Long.class, titulo);
    }
}
