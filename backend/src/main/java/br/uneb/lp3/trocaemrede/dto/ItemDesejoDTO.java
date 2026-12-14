package br.uneb.lp3.trocaemrede.dto;

import java.time.LocalDateTime;

import br.uneb.lp3.trocaemrede.model.EstadoConservacao;
import br.uneb.lp3.trocaemrede.model.StatusItem;

public record ItemDesejoDTO(
        Long id,
        Long itemId,
        String titulo,
        String descricao,
        String categoriaNome,
        EstadoConservacao estadoConservacao,
        String fotoUrl,
        StatusItem status,
        String proprietarioNome,
        LocalDateTime salvoEm) {
}
