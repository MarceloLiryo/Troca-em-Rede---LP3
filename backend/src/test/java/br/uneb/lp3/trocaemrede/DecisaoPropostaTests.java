package br.uneb.lp3.trocaemrede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.uneb.lp3.trocaemrede.dto.PropostaEntradaDTO;
import br.uneb.lp3.trocaemrede.service.PropostaService;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:decisoes")
@AutoConfigureMockMvc
class DecisaoPropostaTests extends ApiAutenticadaTest {

    @Autowired
    private PropostaService propostas;
    private MockHttpSession amanda, bruno, camila;
    private long camera, romances, fones, mochila, livro;

    @BeforeEach
    void preparar() throws Exception {
        amanda = entrarDemonstracao("amanda@example.com");
        bruno = entrarDemonstracao("bruno@example.com");
        camila = entrarDemonstracao("camila@example.com");
        camera = item("Câmera analógica");
        romances = item("Coleção de romances");
        fones = item("Fones de ouvido");
        mochila = item("Mochila de lona");
        livro = item("Livro de fotografia");
    }

    @AfterEach
    void limparBancoDeTeste() {
        banco.update("DELETE FROM proposta_itens_ofertados");
        banco.update("DELETE FROM proposta_titulos");
        banco.update("DELETE FROM propostas");
        banco.update("UPDATE itens SET status = 'DISPONIVEL'");
    }

    @Test
    void aceitaOfertaMultiplaERecusaSomentePendentesComAlgumItemEmComum() throws Exception {
        long aceita = propor("amanda", mochila, camera, romances);
        long mesmoDesejado = propor("camila", mochila, livro);
        long mesmaOferta = propor("amanda", fones, romances);
        long ofertaComoDesejado = propor("camila", camera, livro);
        long desejadoComoOferta = propor("bruno", livro, mochila);
        long independente = propor("bruno", livro, fones);
        long cancelada = propor("amanda", livro, camera);

        assertEquals(204, decidir(amanda, cancelada, "cancelar"));
        assertEquals(204, decidir(bruno, aceita, "aceitar"));
        assertEquals("ACEITA", estado(aceita));
        for (long id : List.of(mesmoDesejado, mesmaOferta, ofertaComoDesejado, desejadoComoOferta)) {
            assertEquals("RECUSADA", estado(id));
        }
        assertEquals("PENDENTE", estado(independente));
        assertEquals("CANCELADA", estado(cancelada));
        assertEquals(List.of(camera, romances, mochila).stream().sorted().toList(), reservados());
        mockMvc.perform(get("/api/catalogo")).andExpect(jsonPath("$.totalElementos").value(2));
        assertEquals(409, decidir(bruno, aceita, "aceitar"));
        assertEquals(409, decidir(bruno, mesmoDesejado, "aceitar"));
    }

    @Test
    void verificaSessaoPapelEEstadoParaCadaAcao() throws Exception {
        long id = propor("amanda", mochila, camera);
        for (String acao : List.of("aceitar", "recusar", "cancelar")) {
            mockMvc.perform(comCsrf(post("/api/propostas/{id}/{acao}", id, acao)))
                    .andExpect(status().isUnauthorized());
            assertEquals(403, decidir(camila, id, acao));
        }
        assertEquals(403, decidir(amanda, id, "aceitar"));
        assertEquals(403, decidir(amanda, id, "recusar"));
        assertEquals(403, decidir(bruno, id, "cancelar"));
        assertEquals(204, decidir(bruno, id, "recusar"));
        assertEquals(409, decidir(amanda, id, "cancelar"));
        assertEquals("RECUSADA", estado(id));
        long segunda = propor("amanda", mochila, camera);
        assertEquals(204, decidir(amanda, segunda, "cancelar"));
        assertEquals(409, decidir(bruno, segunda, "aceitar"));
        assertEquals("CANCELADA", estado(segunda));
        assertTrue(reservados().isEmpty());
    }

    @Test
    void doisDestinatariosAceitamAoMesmoTempoMasApenasUmReservaACamera() throws Exception {
        long primeira = propor("amanda", mochila, camera);
        long segunda = propor("bruno", camera, fones);

        List<Integer> respostas = simultaneamente(() -> decidir(bruno, primeira, "aceitar"),
                () -> decidir(amanda, segunda, "aceitar"));
        assertEquals(List.of(204, 409), respostas.stream().sorted().toList());
        boolean primeiraVenceu = respostas.getFirst() == 204;
        assertEquals("ACEITA", estado(primeiraVenceu ? primeira : segunda));
        assertEquals("RECUSADA", estado(primeiraVenceu ? segunda : primeira));
        assertEquals(List.of(camera, primeiraVenceu ? mochila : fones).stream().sorted().toList(), reservados());
    }

    @Test
    void envioSimultaneoAoAceiteNuncaDeixaPendenteComItemReservado() throws Exception {
        long primeira = propor("amanda", mochila, camera);
        MockHttpServletRequestBuilder envio = comCsrf(post("/api/propostas")).session(camila)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itemDesejadoId\":%d,\"itensOfertadosIds\":[%d]}".formatted(camera, livro));
        List<Integer> respostas = simultaneamente(() -> decidir(bruno, primeira, "aceitar"),
                () -> mockMvc.perform(envio).andReturn().getResponse().getStatus());
        assertEquals(204, respostas.getFirst());
        assertTrue(List.of(201, 409).contains(respostas.getLast()));
        assertEquals("ACEITA", estado(primeira));
        assertEquals(0, banco.queryForObject("SELECT COUNT(*) FROM propostas WHERE status = 'PENDENTE'", Integer.class));
        assertEquals(respostas.getLast() == 201 ? 1 : 0,
                banco.queryForObject("SELECT COUNT(*) FROM propostas WHERE status = 'RECUSADA'", Integer.class));
    }

    @Test
    void falhaAoGravarRecusaDesfazTambemOAceiteEAsReservas() {
        long primeira = propor("amanda", mochila, camera);
        long segunda = propor("camila", mochila, livro);
        banco.execute("ALTER TABLE propostas ADD CONSTRAINT falha_simulada CHECK (status <> 'RECUSADA')");
        try {
            assertThrows(DataIntegrityViolationException.class, () -> propostas.aceitar(primeira, conta("bruno")));
            assertEquals("PENDENTE", estado(primeira));
            assertEquals("PENDENTE", estado(segunda));
            assertTrue(reservados().isEmpty());
        } finally {
            banco.execute("ALTER TABLE propostas DROP CONSTRAINT falha_simulada");
        }
    }

    @Test
    void participantesConcluemUmaUnicaVezETrocamTodosOsItens() throws Exception {
        long id = propor("amanda", mochila, camera, romances);
        assertEquals(409, decidir(amanda, id, "conclusao"));
        assertEquals(204, decidir(bruno, id, "aceitar"));
        assertEquals(403, decidir(camila, id, "conclusao"));
        var respostas = simultaneamente(() -> decidir(amanda, id, "conclusao"), () -> decidir(bruno, id, "conclusao"));
        assertEquals(List.of(204, 409), respostas.stream().sorted().toList());
        assertEquals("CONCLUIDA", estado(id));
        assertEquals(List.of(camera, romances, mochila).stream().sorted().toList(),
                banco.queryForList("SELECT id FROM itens WHERE status = 'TROCADO' ORDER BY id", Long.class));
        mockMvc.perform(get("/api/propostas").session(amanda)).andExpect(jsonPath("$.enviadas[0].status").value("CONCLUIDA"));
        mockMvc.perform(get("/api/propostas").session(bruno)).andExpect(jsonPath("$.recebidas[0].status").value("CONCLUIDA"));
        mockMvc.perform(get("/api/catalogo")).andExpect(jsonPath("$.totalElementos").value(2));
    }

    @Test
    void falhaAoConcluirPreservaPropostaAceitaEItensReservados() {
        long id = propor("amanda", mochila, camera, romances);
        propostas.aceitar(id, conta("bruno"));
        banco.execute("ALTER TABLE itens ADD CONSTRAINT falha_conclusao CHECK (status <> 'TROCADO')");
        try {
            assertThrows(DataIntegrityViolationException.class, () -> propostas.concluir(id, conta("amanda")));
            assertEquals("ACEITA", estado(id));
            assertEquals(3, reservados().size());
        } finally {
            banco.execute("ALTER TABLE itens DROP CONSTRAINT falha_conclusao");
        }
    }

    @Test
    void distingueIdInvalidoDePropostaInexistente() throws Exception {
        for (String acao : List.of("aceite", "recusa", "cancelamento", "conclusao", "aceitar", "recusar", "cancelar")) {
            assertEquals(400, decidir(amanda, -1, acao));
            assertEquals(400, decidir(amanda, 0, acao));
            assertEquals(404, decidir(amanda, Long.MAX_VALUE, acao));
        }
    }

    private List<Integer> simultaneamente(Callable<Integer> primeira, Callable<Integer> segunda) throws Exception {
        var largada = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> {
                largada.await(5, TimeUnit.SECONDS);
                return primeira.call();
            });
            var b = executor.submit(() -> {
                largada.await(5, TimeUnit.SECONDS);
                return segunda.call();
            });
            return List.of(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
        }
    }

    private long propor(String usuario, long desejado, Long... ofertados) {
        return propostas.criar(conta(usuario), new PropostaEntradaDTO(desejado, Arrays.asList(ofertados), null)).id();
    }

    private int decidir(MockHttpSession sessao, long id, String acao) throws Exception {
        return mockMvc.perform(comCsrf(post("/api/propostas/{id}/{acao}", id, acao)).session(sessao))
                .andReturn().getResponse().getStatus();
    }

    private long conta(String usuario) {
        return banco.queryForObject("SELECT id FROM usuarios WHERE email = ?", Long.class, usuario + "@example.com");
    }

    private long item(String titulo) {
        return banco.queryForObject("SELECT id FROM itens WHERE titulo = ?", Long.class, titulo);
    }

    private String estado(long id) {
        return banco.queryForObject("SELECT status FROM propostas WHERE id = ?", String.class, id);
    }

    private List<Long> reservados() {
        return banco.queryForList("SELECT id FROM itens WHERE status = 'RESERVADO' ORDER BY id", Long.class);
    }
}
