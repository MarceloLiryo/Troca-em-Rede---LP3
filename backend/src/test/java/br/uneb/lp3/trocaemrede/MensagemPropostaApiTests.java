package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MensagemPropostaApiTests extends ApiAutenticadaTest {

    @Test
    void trocaMensagensEntreParticipantesEBloqueiaTerceirosEPropostaEncerrada() throws Exception {
        MockHttpSession amanda = entrarDemonstracao("amanda@example.com");
        MockHttpSession bruno = entrarDemonstracao("bruno@example.com");
        MockHttpSession camila = entrarDemonstracao("camila@example.com");

        long mochila = item("Mochila de lona");
        long camera = item("Câmera analógica");

        String resposta = mockMvc.perform(comCsrf(post("/api/propostas")).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemDesejadoId\":%d,\"itensOfertadosIds\":[%d]}".formatted(mochila, camera)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int propostaId = JsonPath.read(resposta, "$.id");

        // Validação de mensagem vazia (400)
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/mensagens", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.conteudo").exists());

        // Terceiro não pode enviar nem ler (403)
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/mensagens", propostaId)).session(camila)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Oi\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/propostas/{id}/mensagens", propostaId).session(camila))
                .andExpect(status().isForbidden());

        // Participantes trocam mensagens enquanto pendente
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/mensagens", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Podemos entregar na UNEB?\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autorNome").value("Amanda Lima"));

        mockMvc.perform(comCsrf(post("/api/propostas/{id}/mensagens", propostaId)).session(bruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Sim, quinta às 14h!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autorNome").value("Bruno Rocha"));

        mockMvc.perform(get("/api/propostas/{id}/mensagens", propostaId).session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].conteudo", contains("Podemos entregar na UNEB?", "Sim, quinta às 14h!")));

        // Após recusar, não aceita novas mensagens (409), mas o histórico continua legível
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/recusa", propostaId)).session(bruno))
                .andExpect(status().isNoContent());
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/mensagens", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Mensagem tardia\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/propostas/{id}/mensagens", propostaId).session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].conteudo", contains("Podemos entregar na UNEB?", "Sim, quinta às 14h!")));
    }

    private long item(String titulo) {
        return banco.queryForObject("SELECT id FROM itens WHERE titulo = ?", Long.class, titulo);
    }
}
