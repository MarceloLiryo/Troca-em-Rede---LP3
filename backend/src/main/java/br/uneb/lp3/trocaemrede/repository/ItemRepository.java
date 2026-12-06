package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @EntityGraph(attributePaths = "categoria")
    List<Item> findByProprietario_IdOrderByIdDesc(Long proprietarioId);
}
