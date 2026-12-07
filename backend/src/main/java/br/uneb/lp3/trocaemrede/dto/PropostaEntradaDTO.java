package br.uneb.lp3.trocaemrede.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PropostaEntradaDTO(
        @NotNull(message = "Informe o anúncio desejado.")
        @Positive(message = "Informe um anúncio desejado válido.")
        Long itemDesejadoId,

        @NotEmpty(message = "Ofereça pelo menos um dos seus anúncios.")
        List<@NotNull @Positive Long> itensOfertadosIds,

        @Size(max = 500, message = "Use até 500 caracteres na mensagem.")
        String mensagem) {
}
