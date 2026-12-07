package br.uneb.lp3.trocaemrede.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.uneb.lp3.trocaemrede.dto.CatalogoPaginaDTO;
import br.uneb.lp3.trocaemrede.dto.ItemDTO;
import br.uneb.lp3.trocaemrede.model.EstadoConservacao;
import br.uneb.lp3.trocaemrede.security.UsuarioAutenticado;
import br.uneb.lp3.trocaemrede.service.ItemService;

@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private static final int TAMANHO_MAXIMO = 30;

    private final ItemService itemService;

    public CatalogoController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public CatalogoPaginaDTO listar(
            @RequestParam(defaultValue = "") @Size(max = 120, message = "Use até 120 caracteres na busca.")
            String busca,
            @RequestParam(required = false) @Positive(message = "Informe uma categoria válida.")
            Long categoriaId,
            @RequestParam(required = false) EstadoConservacao estadoConservacao,
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "Informe uma página válida.")
            @Max(value = Integer.MAX_VALUE / TAMANHO_MAXIMO, message = "Informe uma página válida.")
            int pagina,
            @RequestParam(defaultValue = "6") @Positive(message = "O tamanho da página deve ser positivo.")
            @Max(value = TAMANHO_MAXIMO, message = "A página pode ter até 30 anúncios.")
            int tamanho,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        Long contaId = conta == null ? null : conta.getId();
        return itemService.buscarCatalogo(busca, categoriaId, estadoConservacao, pagina, tamanho, contaId);
    }

    @GetMapping("/{id}")
    public ItemDTO buscarAnuncioParaTroca(@PathVariable @Positive(message = "O ID deve ser positivo.") Long id,
            @AuthenticationPrincipal UsuarioAutenticado conta) {
        return itemService.buscarAnuncioParaTroca(id, conta.getId());
    }
}
