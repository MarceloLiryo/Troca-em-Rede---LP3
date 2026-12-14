package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.Avaliacao;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    boolean existsByProposta_IdAndAvaliador_Id(Long propostaId, Long avaliadorId);

    @EntityGraph(attributePaths = {"avaliador", "avaliado"})
    List<Avaliacao> findByProposta_IdOrderByCriadaEmAscIdAsc(Long propostaId);

    @EntityGraph(attributePaths = {"avaliador", "avaliado", "proposta"})
    List<Avaliacao> findByAvaliado_IdOrderByCriadaEmDescIdDesc(Long avaliadoId);
}
