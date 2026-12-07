package br.uneb.lp3.trocaemrede.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.uneb.lp3.trocaemrede.model.StatusProposta;

public record PropostaHistoricoDTO(Long id, String outraPessoa, Anuncio itemDesejado, List<Anuncio> itensOfertados,
        String mensagem, StatusProposta status, LocalDateTime criadaEm) {

    public record Anuncio(Long id, String titulo) {
    }
}
