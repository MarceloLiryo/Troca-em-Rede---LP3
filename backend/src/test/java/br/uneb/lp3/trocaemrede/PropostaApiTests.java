package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PropostaApiTests extends ApiAutenticadaTest {

    @Autowired
    private EntityManager entidades;

    @Test
    void gravaPropostaPendenteComDoisItensSemReserva() throws Exception {
        MockHttpSession amanda = entrarDemonstracao("amanda@example.com");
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
        MockHttpSession amanda = entrarDemonstracao("amanda@example.com");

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

    @Test
    void listaSomentePropostasEnviadasERecebidasDaConta() throws Exception {
        mockMvc.perform(get("/api/propostas"))
                .andExpect(status().isUnauthorized());

        MockHttpSession amanda = entrarDemonstracao("amanda@example.com");
        MockHttpSession bruno = entrarDemonstracao("bruno@example.com");
        MockHttpSession camila = entrarDemonstracao("camila@example.com");

        long mochila = item("Mochila de lona");
        long fones = item("Fones de ouvido");
        long camera = item("Câmera analógica");
        long livros = item("Coleção de romances");

        mockMvc.perform(requisicao(mochila, camera + "," + livros).session(amanda))
                .andExpect(status().isCreated());
        mockMvc.perform(requisicao(fones, Long.toString(camera)).session(amanda))
                .andExpect(status().isCreated());
        mockMvc.perform(requisicao(camera, Long.toString(fones)).session(bruno))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/propostas").session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enviadas[*].itemDesejado.titulo", contains("Fones de ouvido", "Mochila de lona")))
                .andExpect(jsonPath("$.enviadas[1].itensOfertados[*].titulo",
                        containsInAnyOrder("Câmera analógica", "Coleção de romances")))
                .andExpect(jsonPath("$.enviadas[1].status").value("PENDENTE"))
                .andExpect(jsonPath("$.enviadas[1].mensagem").value("Vamos trocar?"))
                .andExpect(jsonPath("$.enviadas[1].criadaEm").isString())
                .andExpect(jsonPath("$.enviadas[1].outraPessoa").value("Bruno Rocha"))
                .andExpect(jsonPath("$.recebidas[*].itemDesejado.titulo", contains("Câmera analógica")));

        mockMvc.perform(get("/api/propostas").session(bruno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enviadas", hasSize(1)))
                .andExpect(jsonPath("$.recebidas", hasSize(2)))
                .andExpect(jsonPath("$.recebidas[1].outraPessoa").value("Amanda Lima"));

        Long amandaId = banco.queryForObject("SELECT id FROM usuarios WHERE email = ?", Long.class, "amanda@example.com");
        mockMvc.perform(get("/api/propostas").session(camila).param("contaId", amandaId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enviadas", hasSize(0)))
                .andExpect(jsonPath("$.recebidas", hasSize(0)));
    }

    @Test
    void edicaoRealDesatualizaPendentesNosDoisSentidosEPreservaTitulos() throws Exception {
        var amanda = entrarDemonstracao("amanda@example.com");
        var bruno = entrarDemonstracao("bruno@example.com");
        long fones = item("Fones de ouvido");
        long camera = item("Câmera analógica");
        String resposta = mockMvc.perform(requisicao(fones, Long.toString(camera)).session(amanda))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(resposta, "$.id");
        mockMvc.perform(requisicao(camera, Long.toString(fones)).session(bruno)).andExpect(status().isCreated());
        String dados = mockMvc.perform(get("/api/itens/{id}", fones).session(bruno))
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        mockMvc.perform(comCsrf(put("/api/itens/{id}", fones)).session(bruno)
                .contentType(MediaType.APPLICATION_JSON).content(dados)).andExpect(status().isOk());
        mockMvc.perform(get("/api/propostas").session(amanda)).andExpect(jsonPath("$.enviadas[0].status").value("PENDENTE"));
        mockMvc.perform(comCsrf(put("/api/itens/{id}", fones)).session(bruno)
                .contentType(MediaType.APPLICATION_JSON).content(dados.replace("Fones de ouvido", "Outro anúncio")))
                .andExpect(status().isOk());
        entidades.flush();
        entidades.clear();
        mockMvc.perform(get("/api/propostas").session(amanda))
                .andExpect(jsonPath("$.enviadas[0].itemDesejado.titulo").value("Fones de ouvido"))
                .andExpect(jsonPath("$.recebidas[0].itensOfertados[0].titulo").value("Fones de ouvido"))
                .andExpect(jsonPath("$.enviadas[0].status").value("DESATUALIZADA"))
                .andExpect(jsonPath("$.recebidas[0].status").value("DESATUALIZADA"));
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/aceitar", id)).session(bruno)).andExpect(status().isConflict());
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
}
