package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:demo")
@AutoConfigureMockMvc
class CategoriaApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaCategoriasCarregadasDoBancoEmOrdemAlfabetica() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[*].nome", contains(
                        "Casa e jardim", "Eletrônicos", "Esporte e lazer", "Livros", "Moda e acessórios")))
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].codigo").value("CASA_E_JARDIM"))
                .andExpect(jsonPath("$[0].descricao").value("Utensílios, decoração e itens de jardim."));
    }
}
