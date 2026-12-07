package br.uneb.lp3.trocaemrede.dto;

import br.uneb.lp3.trocaemrede.model.EstadoConservacao;
import br.uneb.lp3.trocaemrede.model.StatusItem;

public record ItemDTO(
        Long id, String titulo, String descricao, Long categoriaId, String categoriaNome,
        EstadoConservacao estadoConservacao, String fotoUrl, StatusItem status) {
}
