package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.uneb.lp3.trocaemrede.model.EstadoConservacao;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.StatusItem;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @EntityGraph(attributePaths = "categoria")
    List<Item> findByProprietario_IdOrderByIdDesc(Long proprietarioId);

    @EntityGraph(attributePaths = "categoria")
    @Query("""
            SELECT i FROM Item i
            WHERE i.status = :status
              AND (:categoriaId IS NULL OR i.categoria.id = :categoriaId)
              AND (:estado IS NULL OR i.estadoConservacao = :estado)
              AND (:busca = '' OR LOCATE(:busca, LOWER(i.titulo)) > 0
                                OR LOCATE(:busca, LOWER(i.descricao)) > 0)
            """)
    Page<Item> buscarCatalogo(@Param("status") StatusItem status, @Param("busca") String busca,
            @Param("categoriaId") Long categoriaId, @Param("estado") EstadoConservacao estado, Pageable pagina);
}
