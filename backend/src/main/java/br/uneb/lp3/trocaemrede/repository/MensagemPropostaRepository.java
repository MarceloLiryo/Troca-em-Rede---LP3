package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.MensagemProposta;

public interface MensagemPropostaRepository extends JpaRepository<MensagemProposta, Long> {

    @EntityGraph(attributePaths = {"autor"})
    List<MensagemProposta> findByProposta_IdOrderByEnviadaEmAscIdAsc(Long propostaId);
}
