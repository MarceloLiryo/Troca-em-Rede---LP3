package br.uneb.lp3.trocaemrede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:demo")
@AutoConfigureMockMvc
class DadosDeDemonstracaoTests {

    @Autowired
    private JdbcTemplate banco;

    @Test
    void carregaHistoricoComAvaliacoesEDeixaOsAnunciosDoRoteiroLivres() {
        assertTrue(banco.queryForObject("SELECT COUNT(*) FROM propostas", Integer.class) >= 5);
        assertTrue(banco.queryForObject("SELECT COUNT(*) FROM avaliacoes", Integer.class) >= 5);
        assertEquals(0, banco.queryForObject("""
                SELECT COUNT(*) FROM avaliacoes a JOIN propostas p ON p.id = a.proposta_id
                WHERE p.status <> 'CONCLUIDA' OR a.avaliador_id = a.avaliado_id
                """, Integer.class));
        assertEquals(List.of("Câmera analógica", "Coleção de romances", "Fones de ouvido", "Mochila de lona"),
                banco.queryForList("""
                        SELECT titulo FROM itens WHERE id BETWEEN 1 AND 4 AND status = 'DISPONIVEL'
                        AND foto_url LIKE '/imagens/anuncios/%.jpg' ORDER BY id
                        """, String.class));
    }

    @Test
    void colecaoHttpRecebeApenasOValorDoCookie(@Autowired MockMvc mvc) throws Exception {
        var resposta = mvc.perform(get("/api/sessao")).andExpect(status().isNoContent())
                .andReturn().getResponse();
        assertEquals(resposta.getCookie("XSRF-TOKEN").getValue(), resposta.getHeader("X-XSRF-TOKEN"));
    }
}
