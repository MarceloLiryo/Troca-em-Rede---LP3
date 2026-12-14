package br.uneb.lp3.trocaemrede;

import static org.hamcrest.Matchers.hasSize;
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
class AvaliacaoApiTests extends ApiAutenticadaTest {

    @Test
    void avaliaParticipanteAposConclusaoEBloqueiaAntesDeConcluirOuDuplicada() throws Exception {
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

        // Antes de concluir não pode avaliar (409)
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/avaliacoes", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":5,\"comentario\":\"Ainda pendente\"}"))
                .andExpect(status().isConflict());

        // Aceitar e concluir a troca
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/aceite", propostaId)).session(bruno))
                .andExpect(status().isNoContent());
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/conclusao", propostaId)).session(amanda))
                .andExpect(status().isNoContent());

        // Terceiro não participante recebe 403
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/avaliacoes", propostaId)).session(camila)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":4,\"comentario\":\"Intruso\"}"))
                .andExpect(status().isForbidden());

        // Nota fora de 1..5 recebe 400
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/avaliacoes", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":6,\"comentario\":\"Nota inválida\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nota").exists());

        // Amanda avalia Bruno (avaliado definido automaticamente no backend)
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/avaliacoes", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":5,\"comentario\":\"Troca rápida e item impecável!\",\"avaliadoId\":9999}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avaliadorNome").value("Amanda Lima"))
                .andExpect(jsonPath("$.avaliadoNome").value("Bruno Rocha"))
                .andExpect(jsonPath("$.nota").value(5));

        // Segunda avaliação da mesma conta recebe 409
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/avaliacoes", propostaId)).session(amanda)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":3,\"comentario\":\"Duplicada\"}"))
                .andExpect(status().isConflict());

        // Bruno também pode avaliar Amanda
        mockMvc.perform(comCsrf(post("/api/propostas/{id}/avaliacoes", propostaId)).session(bruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":4,\"comentario\":\"Ótima negociação.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avaliadorNome").value("Bruno Rocha"))
                .andExpect(jsonPath("$.avaliadoNome").value("Amanda Lima"));

        // Consulta por proposta (apenas participantes)
        mockMvc.perform(get("/api/propostas/{id}/avaliacoes", propostaId).session(amanda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/propostas/{id}/avaliacoes", propostaId).session(camila))
                .andExpect(status().isForbidden());

        // Consulta de reputação do usuário Bruno
        Long brunoId = banco.queryForObject("SELECT id FROM usuarios WHERE email = ?", Long.class, "bruno@example.com");
        mockMvc.perform(get("/api/usuarios/{id}/avaliacoes", brunoId).session(camila))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioNome").value("Bruno Rocha"))
                .andExpect(jsonPath("$.totalAvaliacoes").value(1))
                .andExpect(jsonPath("$.mediaNotas").value(5.0));
    }

    private long item(String titulo) {
        return banco.queryForObject("SELECT id FROM itens WHERE titulo = ?", Long.class, titulo);
    }
}
