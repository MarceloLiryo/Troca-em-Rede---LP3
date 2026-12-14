package br.uneb.lp3.trocaemrede.dto;

import java.util.List;

public record ResumoAvaliacoesDTO(
        Long usuarioId,
        String usuarioNome,
        Double mediaNotas,
        int totalAvaliacoes,
        List<AvaliacaoDTO> avaliacoes) {
}
