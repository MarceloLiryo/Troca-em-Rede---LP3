package br.uneb.lp3.trocaemrede.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioEntradaDTO(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "Use até 100 caracteres no nome.")
        String nome,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "Use até 254 caracteres no e-mail.")
        String email,

        @NotBlank(message = "Informe a cidade.")
        @Size(max = 100, message = "Use até 100 caracteres na cidade.")
        String cidade,

        @NotBlank(message = "Informe o telefone.")
        @Size(max = 30, message = "Use até 30 caracteres no telefone.")
        @Pattern(regexp = "^[+()0-9 .-]*[0-9][+()0-9 .-]*$", message = "Informe um telefone válido.")
        String telefone) {
}
