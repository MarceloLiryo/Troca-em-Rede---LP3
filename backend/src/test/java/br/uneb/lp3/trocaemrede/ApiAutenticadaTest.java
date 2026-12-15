package br.uneb.lp3.trocaemrede;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@TestPropertySource(properties = "demo.historico=false")
abstract class ApiAutenticadaTest {

    protected static final String SENHA_TESTE = "lp3-teste-2026";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate banco;

    protected MockHttpSession entrarDemonstracao(String email) throws Exception {
        return entrar(email, "lp3demo");
    }

    protected MockHttpSession entrar(String email) throws Exception {
        return entrar(email, SENHA_TESTE);
    }

    private MockHttpSession entrar(String email, String senha) throws Exception {
        return (MockHttpSession) mockMvc.perform(comCsrf(post("/api/sessao"))
                        .param("email", email).param("senha", senha))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }

    protected MockHttpServletRequestBuilder comCsrf(MockHttpServletRequestBuilder requisicao) throws Exception {
        Cookie token = mockMvc.perform(get("/api/sessao")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return requisicao.cookie(token).header("X-XSRF-TOKEN", token.getValue());
    }
}
