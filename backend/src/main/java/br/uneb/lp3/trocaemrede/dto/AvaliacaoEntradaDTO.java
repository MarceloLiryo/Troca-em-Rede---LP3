package br.uneb.lp3.trocaemrede.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvaliacaoEntradaDTO(
        @NotNull(message = "Informe uma nota de 1 a 5.")
        @Min(value = 1, message = "A nota deve ser no mínimo 1.")
        @Max(value = 5, message = "A nota deve ser no máximo 5.")
        Integer nota,
        @Size(max = 500, message = "O comentário pode ter no máximo 500 caracteres.")
        String comentario) {
}
