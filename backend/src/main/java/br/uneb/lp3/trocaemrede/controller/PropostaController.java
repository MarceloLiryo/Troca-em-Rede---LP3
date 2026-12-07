package br.uneb.lp3.trocaemrede.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    @PostMapping({"/{id}/aceite", "/{id}/aceitar"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void aceitar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        propostas.aceitar(id, conta.getId());
    }

    @PostMapping({"/{id}/recusa", "/{id}/recusar"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recusar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        propostas.recusar(id, conta.getId());
    }

    @PostMapping({"/{id}/cancelamento", "/{id}/cancelar"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        propostas.cancelar(id, conta.getId());
    }

    @PostMapping("/{id}/conclusao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void concluir(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        propostas.concluir(id, conta.getId());
    }
}
