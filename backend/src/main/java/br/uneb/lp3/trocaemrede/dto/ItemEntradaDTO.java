package br.uneb.lp3.trocaemrede.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import br.uneb.lp3.trocaemrede.model.EstadoConservacao;

public record ItemEntradaDTO(
        @NotBlank(message = "Informe o título.")
        @Size(max = 120, message = "Use até 120 caracteres no título.")
        String titulo,

        @NotBlank(message = "Informe a descrição.")
        @Size(max = 1000, message = "Use até 1000 caracteres na descrição.")
        String descricao,

        @NotNull(message = "Selecione uma categoria.")
        @Positive(message = "Selecione uma categoria válida.")
        Long categoriaId,

        @NotNull(message = "Selecione o estado de conservação.")
        EstadoConservacao estadoConservacao,

        @FotoUrl
        @Size(max = 2048, message = "Use até 2048 caracteres na URL da foto.")
        String fotoUrl) {
}
