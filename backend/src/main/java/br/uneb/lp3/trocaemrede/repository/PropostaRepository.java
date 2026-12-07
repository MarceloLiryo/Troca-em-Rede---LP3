package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.PropostaTroca;

public interface PropostaRepository extends JpaRepository<PropostaTroca, Long> {

    @EntityGraph(attributePaths = {"proponente", "itemDesejado.proprietario", "itensOfertados"})
    List<PropostaTroca> findByProponente_IdOrItemDesejado_Proprietario_IdOrderByCriadaEmDescIdDesc(
            Long proponenteId, Long destinatarioId);
}
