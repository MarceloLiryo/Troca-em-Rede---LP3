package br.uneb.lp3.trocaemrede.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.DeferredCsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.SessaoDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.UsuarioService;

@RestController
@RequestMapping("/api/sessao")
public class SessaoController {

    private final UsuarioService usuarioService;

    public SessaoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<SessaoDTO> consultar(@AuthenticationPrincipal UsuarioAutenticado conta,
            HttpServletRequest requisicao, HttpServletResponse resposta) {
        // O REST Client pode reutilizar o valor do cookie, inclusive quando a sessão retorna 204.
        var token = (DeferredCsrfToken) requisicao.getAttribute(DeferredCsrfToken.class.getName());
        resposta.setHeader("X-XSRF-TOKEN", token.get().getToken());
        if (conta == null) {
            return ResponseEntity.noContent().build();
        }

        return usuarioService.consultarSessao(conta.getId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
