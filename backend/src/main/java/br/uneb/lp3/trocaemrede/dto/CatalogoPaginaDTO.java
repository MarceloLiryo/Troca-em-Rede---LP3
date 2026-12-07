package br.uneb.lp3.trocaemrede.dto;

import java.util.List;

public record CatalogoPaginaDTO(List<ItemDTO> itens, int pagina, long totalElementos, int totalPaginas,
        List<Long> itensPropriosIds) {
}
