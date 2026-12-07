package br.uneb.lp3.trocaemrede.dto;

import java.util.List;

public record HistoricoPropostasDTO(List<PropostaHistoricoDTO> enviadas, List<PropostaHistoricoDTO> recebidas) {
}
