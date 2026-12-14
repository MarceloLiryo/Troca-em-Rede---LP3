package br.uneb.lp3.trocaemrede.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.ItemDesejoDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.DesejoService;

@RestController
@RequestMapping("/api/desejos")
public class DesejoController {

    private final DesejoService desejoService;

    public DesejoController(DesejoService desejoService) {
        this.desejoService = desejoService;
    }

    @GetMapping
    public List<ItemDesejoDTO> listar(@AuthenticationPrincipal UsuarioAutenticado conta) {
        return desejoService.listar(conta.getId());
    }

    @PostMapping("/{itemId}")
    public ResponseEntity<ItemDesejoDTO> adicionar(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long itemId,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        ItemDesejoDTO salvo = desejoService.adicionar(conta.getId(), itemId);
        return ResponseEntity.created(URI.create("/api/desejos/" + itemId)).body(salvo);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> remover(
            @PathVariable @Positive(message = "O ID deve ser positivo.") Long itemId,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        desejoService.remover(conta.getId(), itemId);
        return ResponseEntity.noContent().build();
    }
}
