package br.uneb.lp3.trocaemrede.controller;

import java.net.URI;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.UsuarioCadastroDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioEntradaDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioResumoDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResumoDTO> listar(@AuthenticationPrincipal UsuarioAutenticado conta) {
        return usuarioService.listar(conta.getId());
    }

    @GetMapping("/{id}")
    public UsuarioDTO buscar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        return usuarioService.buscar(id, conta.getId());
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> criar(@RequestBody @Valid UsuarioCadastroDTO dados) {
        UsuarioDTO usuario = usuarioService.criar(dados);
        return ResponseEntity.created(URI.create("/api/usuarios/" + usuario.id())).body(usuario);
    }

    @PutMapping("/{id}")
    public UsuarioDTO atualizar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta, @RequestBody @Valid UsuarioEntradaDTO dados) {
        return usuarioService.atualizar(id, conta.getId(), dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta, Authentication autenticacao,
            HttpServletRequest requisicao, HttpServletResponse resposta) {
        usuarioService.excluir(id, conta.getId());
        new SecurityContextLogoutHandler().logout(requisicao, resposta, autenticacao);
        return ResponseEntity.noContent().build();
    }
}
