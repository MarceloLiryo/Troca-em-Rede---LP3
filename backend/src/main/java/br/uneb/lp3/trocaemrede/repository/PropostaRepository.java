package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.uneb.lp3.trocaemrede.model.PropostaTroca;

public interface PropostaRepository extends JpaRepository<PropostaTroca, Long> {

    @EntityGraph(attributePaths = {"proponente", "itemDesejado.proprietario", "itensOfertados"})
    List<PropostaTroca> findByProponente_IdOrItemDesejado_Proprietario_IdOrderByCriadaEmDescIdDesc(
            Long proponenteId, Long destinatarioId);

    @Query("""
            SELECT p FROM PropostaTroca p
            WHERE p.id <> :aceitaId AND p.status = PENDENTE
              AND (p.itemDesejado.id IN :itens OR EXISTS (
                  SELECT ofertado.id FROM p.itensOfertados ofertado WHERE ofertado.id IN :itens))
            """)
    List<PropostaTroca> buscarPendentesComItens(@Param("aceitaId") Long aceitaId,
            @Param("itens") List<Long> itens);
}
