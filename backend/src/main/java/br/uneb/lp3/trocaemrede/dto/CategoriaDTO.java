package br.uneb.lp3.trocaemrede.dto;

import br.uneb.lp3.trocaemrede.model.CategoriaCodigo;

public record CategoriaDTO(Long id, CategoriaCodigo codigo, String nome, String descricao) {
}
