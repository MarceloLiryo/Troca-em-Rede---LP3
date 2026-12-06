package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import jakarta.servlet.http.Cookie;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class ItemApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate banco;

    @Test
    void gerenciaAnuncioDoTitularEProtegeEstadoEProprietario() throws Exception {
        mockMvc.perform(get("/api/itens"))
                .andExpect(status().isUnauthorized());

        MockHttpSession amanda = entrar("amanda@example.com");
        MockHttpSession bruno = entrar("bruno@example.com");
        int categoriaId = categoriaId();
        String local = mockMvc.perform(comCsrf(post("/api/itens")).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Teclado", categoriaId, "https://example.com/teclado.jpg")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.fotoUrl").value("https://example.com/teclado.jpg"))
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get("/api/itens").session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].titulo").value("Teclado"));

        mockMvc.perform(get("/api/itens").session(bruno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get(local).session(bruno)).andExpect(status().isForbidden());
        mockMvc.perform(comCsrf(put(local)).session(bruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Outro título", categoriaId, "https://example.com/outra.jpg")))
                .andExpect(status().isForbidden());
        mockMvc.perform(comCsrf(delete(local)).session(bruno))
                .andExpect(status().isForbidden());

        mockMvc.perform(comCsrf(put(local)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Teclado revisado", categoriaId, "https://example.com/teclado.jpg")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Teclado revisado"))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));

        int itemId = Integer.parseInt(local.substring(local.lastIndexOf('/') + 1));
        banco.update("UPDATE itens SET status = ? WHERE id = ?", "RESERVADO", itemId);
        mockMvc.perform(comCsrf(put(local)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Teclado reservado", categoriaId, "https://example.com/teclado.jpg")))
                .andExpect(status().isConflict());
        mockMvc.perform(comCsrf(delete(local)).session(amanda))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/catalogo").param("busca", "teclado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));

        banco.update("UPDATE itens SET status = ? WHERE id = ?", "TROCADO", itemId);
        mockMvc.perform(get("/api/catalogo").param("busca", "teclado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));

        banco.update("UPDATE itens SET status = ? WHERE id = ?", "DISPONIVEL", itemId);
        mockMvc.perform(comCsrf(delete(local)).session(amanda))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(local).session(amanda))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtraEPaginaCatalogoPublico() throws Exception {
        String categoriasJson = mockMvc.perform(get("/api/categorias"))
                .andReturn().getResponse().getContentAsString();
        List<Integer> idsEletronicos = JsonPath.read(categoriasJson, "$[?(@.codigo == 'ELETRONICOS')].id");
        String eletronicos = idsEletronicos.getFirst().toString();

        mockMvc.perform(get("/api/catalogo").param("tamanho", "2").param("pagina", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(1))
                .andExpect(jsonPath("$.totalElementos").value(5))
                .andExpect(jsonPath("$.totalPaginas").value(3))
                .andExpect(jsonPath("$.itens[*].titulo", contains("Fones de ouvido", "Coleção de romances")));

        mockMvc.perform(get("/api/catalogo").param("busca", "  ALÇA  ")
                        .param("categoriaId", eletronicos).param("estadoConservacao", "BOM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.itens[*].titulo", contains("Câmera analógica")));

        mockMvc.perform(get("/api/catalogo").param("busca", "CÂMERA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[*].titulo", contains("Câmera analógica")));

        mockMvc.perform(get("/api/catalogo").param("busca", "alça")
                        .param("categoriaId", eletronicos).param("estadoConservacao", "NOVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(0)));

        mockMvc.perform(get("/api/catalogo").param("busca", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(0)));

        mockMvc.perform(get("/api/catalogo").param("tamanho", "31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void validaFormularioECategoria() throws Exception {
        MockHttpSession amanda = entrar("amanda@example.com");
        mockMvc.perform(comCsrf(post("/api/itens")).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados(" ", categoriaId(), "arquivo.jpg")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.titulo").value("Informe o título."))
                .andExpect(jsonPath("$.erros.fotoUrl").exists());

        mockMvc.perform(comCsrf(post("/api/itens")).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dados("Teclado", 99999, "https://example.com/teclado.jpg")))
                .andExpect(status().isNotFound());
    }

    private int categoriaId() throws Exception {
        return JsonPath.read(mockMvc.perform(get("/api/categorias"))
                .andReturn().getResponse().getContentAsString(), "$[0].id");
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

    private String dados(String titulo, int categoriaId, String fotoUrl) {
        return """
                {"titulo":"%s","descricao":"Com caixa e manual.","categoriaId":%d,
                 "estadoConservacao":"BOM","fotoUrl":"%s","status":"TROCADO","proprietarioId":9999}
                """.formatted(titulo, categoriaId, fotoUrl);
    }
}
