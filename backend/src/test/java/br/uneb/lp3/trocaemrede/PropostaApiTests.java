package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PropostaApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate banco;

    @Autowired
    private EntityManager entidades;

    @Test
    void gravaPropostaPendenteComDoisItensSemReserva() throws Exception {
        MockHttpSession amanda = entrar("amanda@example.com");
        long desejado = item("Mochila de lona");
        long camera = item("Câmera analógica");
        long livros = item("Coleção de romances");

        mockMvc.perform(get("/api/catalogo").session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itensPropriosIds", containsInAnyOrder((int) camera, (int) livros)));
        mockMvc.perform(get("/api/catalogo/{id}", desejado).session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Mochila de lona"));

        String json = mockMvc.perform(requisicao(desejado, camera + "," + livros).session(amanda))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.itemDesejadoId").value((int) desejado))
                .andExpect(jsonPath("$.itensOfertadosIds", containsInAnyOrder((int) camera, (int) livros)))
                .andExpect(jsonPath("$.mensagem").value("Vamos trocar?"))
                .andReturn().getResponse().getContentAsString();

        int propostaId = JsonPath.read(json, "$.id");
        Long amandaId = banco.queryForObject("SELECT id FROM usuarios WHERE email = ?",
                Long.class, "amanda@example.com");

        assertEquals(amandaId, banco.queryForObject(
                "SELECT proponente_id FROM propostas WHERE id = ?", Long.class, propostaId));
        assertEquals(2, banco.queryForObject(
                "SELECT COUNT(*) FROM proposta_itens_ofertados WHERE proposta_id = ?", Integer.class, propostaId));
        assertEquals(3, banco.queryForObject(
                "SELECT COUNT(*) FROM itens WHERE id IN (?, ?, ?) AND status = ?",
                Integer.class, desejado, camera, livros, "DISPONIVEL"));
    }

    @Test
    void recusaFaltaDeSessaoItensAlheiosEAnunciosIndisponiveis() throws Exception {
        long desejado = item("Mochila de lona");
        long camera = item("Câmera analógica");
        long fones = item("Fones de ouvido");
        MockHttpSession amanda = entrar("amanda@example.com");

        mockMvc.perform(requisicao(desejado, Long.toString(camera)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(requisicao(desejado, "").session(amanda))
                .andExpect(status().isBadRequest());
        mockMvc.perform(requisicao(camera, Long.toString(camera)).session(amanda))
                .andExpect(status().isConflict());
        mockMvc.perform(requisicao(desejado, Long.toString(fones)).session(amanda))
                .andExpect(status().isForbidden());
        mockMvc.perform(requisicao(desejado, camera + "," + camera).session(amanda))
                .andExpect(status().isConflict());

        banco.update("UPDATE itens SET status = ? WHERE id = ?", "RESERVADO", desejado);
        entidades.clear();
        mockMvc.perform(get("/api/catalogo/{id}", desejado).session(amanda))
                .andExpect(status().isConflict());
        mockMvc.perform(requisicao(desejado, Long.toString(camera)).session(amanda))
                .andExpect(status().isConflict());

        banco.update("UPDATE itens SET status = ? WHERE id = ?", "DISPONIVEL", desejado);
        banco.update("UPDATE itens SET status = ? WHERE id = ?", "TROCADO", camera);
        entidades.clear();
        mockMvc.perform(requisicao(desejado, Long.toString(camera)).session(amanda))
                .andExpect(status().isConflict());

        assertEquals(0, banco.queryForObject("SELECT COUNT(*) FROM propostas", Integer.class));
    }

    private long item(String titulo) {
        return banco.queryForObject("SELECT id FROM itens WHERE titulo = ?", Long.class, titulo);
    }

    private MockHttpServletRequestBuilder requisicao(long desejado, String ofertados) throws Exception {
        return comCsrf(post("/api/propostas")).contentType(MediaType.APPLICATION_JSON).content("""
                {"itemDesejadoId":%d,"itensOfertadosIds":[%s],"mensagem":" Vamos trocar? ",
                 "proponenteId":9999,"status":"ACEITA"}
                """.formatted(desejado, ofertados));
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
}
