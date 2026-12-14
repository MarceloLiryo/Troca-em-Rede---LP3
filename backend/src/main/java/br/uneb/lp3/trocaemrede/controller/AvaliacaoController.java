package br.uneb.lp3.trocaemrede.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.AvaliacaoDTO;
import br.uneb.lp3.trocaemrede.dto.AvaliacaoEntradaDTO;
import br.uneb.lp3.trocaemrede.dto.ResumoAvaliacoesDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.AvaliacaoService;

@RestController
@RequestMapping("/api")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    public AvaliacaoController(AvaliacaoService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @PostMapping("/propostas/{id}/avaliacoes")
    public ResponseEntity<AvaliacaoDTO> criar(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta,
            @RequestBody @Valid AvaliacaoEntradaDTO dados) {
        AvaliacaoDTO criada = avaliacaoService.criar(id, conta.getId(), dados);
        return ResponseEntity.created(URI.create("/api/propostas/" + id + "/avaliacoes/" + criada.id())).body(criada);
    }

    @GetMapping("/propostas/{id}/avaliacoes")
    public List<AvaliacaoDTO> listarPorProposta(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        return avaliacaoService.listarPorProposta(id, conta.getId());
    }

    @GetMapping("/usuarios/{id}/avaliacoes")
    public ResumoAvaliacoesDTO resumirPorUsuario(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long id) {
        return avaliacaoService.resumirPorUsuario(id);
    }
}
