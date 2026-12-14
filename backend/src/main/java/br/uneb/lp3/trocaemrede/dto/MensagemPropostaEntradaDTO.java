package br.uneb.lp3.trocaemrede.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MensagemPropostaEntradaDTO(
        @NotBlank(message = "Escreva uma mensagem antes de enviar.")
        @Size(max = 500, message = "A mensagem pode ter no máximo 500 caracteres.")
        String conteudo) {
}
