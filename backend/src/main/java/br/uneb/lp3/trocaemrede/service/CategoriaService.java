package br.uneb.lp3.trocaemrede.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.CategoriaDTO;
import br.uneb.lp3.trocaemrede.repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listar() {
        return categoriaRepository.findAllByOrderByNomeAsc().stream()
                .map(categoria -> new CategoriaDTO(
                        categoria.getId(),
                        categoria.getCodigo(),
                        categoria.getNome(),
                        categoria.getDescricao()))
                .toList();
    }
}
