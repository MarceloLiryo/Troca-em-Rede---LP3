package br.uneb.lp3.trocaemrede.dto;

import java.time.LocalDateTime;

public record AvaliacaoDTO(
        Long id,
        Long propostaId,
        Long avaliadorId,
        String avaliadorNome,
        Long avaliadoId,
        String avaliadoNome,
        Integer nota,
        String comentario,
        LocalDateTime criadaEm) {
}
