package br.uneb.lp3.trocaemrede.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.ItemDesejo;

public interface ItemDesejoRepository extends JpaRepository<ItemDesejo, Long> {

    @EntityGraph(attributePaths = {"item", "item.categoria", "item.proprietario"})
    List<ItemDesejo> findByUsuario_IdOrderBySalvoEmDescIdDesc(Long usuarioId);

    Optional<ItemDesejo> findByUsuario_IdAndItem_Id(Long usuarioId, Long itemId);

    boolean existsByUsuario_IdAndItem_Id(Long usuarioId, Long itemId);

    void deleteByItem_Id(Long itemId);

    void deleteByUsuario_Id(Long usuarioId);
}
