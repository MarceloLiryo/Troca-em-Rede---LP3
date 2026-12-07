package br.uneb.lp3.trocaemrede.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.uneb.lp3.trocaemrede.model.StatusProposta;

public record PropostaDTO(Long id, Long itemDesejadoId, List<Long> itensOfertadosIds, String mensagem,
        StatusProposta status, LocalDateTime criadaEm) {
}
