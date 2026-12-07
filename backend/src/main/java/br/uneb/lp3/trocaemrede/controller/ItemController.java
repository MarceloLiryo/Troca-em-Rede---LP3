package br.uneb.lp3.trocaemrede.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.ItemDTO;
import br.uneb.lp3.trocaemrede.dto.ItemEntradaDTO;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.ItemService;

@RestController
@RequestMapping("/api/itens")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemDTO> listar(@AuthenticationPrincipal UsuarioAutenticado conta) {
        return itemService.listar(conta.getId());
    }

    @GetMapping("/{id}")
    public ItemDTO buscar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        return itemService.buscar(id, conta.getId());
    }

    @PostMapping
    public ResponseEntity<ItemDTO> criar(@AuthenticationPrincipal UsuarioAutenticado conta,
            @RequestBody @Valid ItemEntradaDTO dados) {
        ItemDTO item = itemService.criar(conta.getId(), dados);
        return ResponseEntity.created(URI.create("/api/itens/" + item.id())).body(item);
    }

    @PutMapping("/{id}")
    public ItemDTO atualizar(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta, @RequestBody @Valid ItemEntradaDTO dados) {
        return itemService.atualizar(id, conta.getId(), dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        itemService.excluir(id, conta.getId());
        return ResponseEntity.noContent().build();
    }
}
