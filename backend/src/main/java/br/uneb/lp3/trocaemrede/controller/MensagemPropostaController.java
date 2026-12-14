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

import br.uneb.lp3.trocaemrede.dto.MensagemPropostaDTO;
import br.uneb.lp3.trocaemrede.dto.MensagemPropostaEntradaDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.MensagemPropostaService;

@RestController
@RequestMapping("/api/propostas/{id}/mensagens")
public class MensagemPropostaController {

    private final MensagemPropostaService mensagemService;

    public MensagemPropostaController(MensagemPropostaService mensagemService) {
        this.mensagemService = mensagemService;
    }

    @GetMapping
    public List<MensagemPropostaDTO> listar(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        return mensagemService.listar(id, conta.getId());
    }

    @PostMapping
    public ResponseEntity<MensagemPropostaDTO> enviar(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta,
            @RequestBody @Valid MensagemPropostaEntradaDTO dados) {
        MensagemPropostaDTO salva = mensagemService.enviar(id, conta.getId(), dados);
        return ResponseEntity.created(URI.create("/api/propostas/" + id + "/mensagens/" + salva.id())).body(salva);
    }
}
