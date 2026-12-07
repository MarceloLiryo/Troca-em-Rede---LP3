package br.uneb.lp3.trocaemrede.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.HistoricoPropostasDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaEntradaDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.PropostaService;

@RestController
@RequestMapping("/api/propostas")
public class PropostaController {

    private final PropostaService propostas;

    public PropostaController(PropostaService propostas) {
        this.propostas = propostas;
    }

    @GetMapping
    public HistoricoPropostasDTO listar(@AuthenticationPrincipal UsuarioAutenticado conta) {
        return propostas.listar(conta.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropostaDTO criar(@AuthenticationPrincipal UsuarioAutenticado conta,
            @RequestBody @Valid PropostaEntradaDTO dados) {
        return propostas.criar(conta.getId(), dados);
    }
}
