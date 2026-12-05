package br.uneb.lp3.trocaemrede.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<SessaoDTO> consultar(@AuthenticationPrincipal UsuarioAutenticado conta) {
        if (conta == null) {
            return ResponseEntity.noContent().build();
        }

        return usuarioService.consultarSessao(conta.getId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
