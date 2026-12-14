package br.uneb.lp3.trocaemrede.dto;

import java.time.LocalDateTime;

public record MensagemPropostaDTO(
        Long id,
        Long propostaId,
        Long autorId,
        String autorNome,
        String conteudo,
        LocalDateTime enviadaEm) {
}
