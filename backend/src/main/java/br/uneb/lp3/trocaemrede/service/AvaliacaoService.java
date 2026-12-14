package br.uneb.lp3.trocaemrede.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.AvaliacaoDTO;
import br.uneb.lp3.trocaemrede.dto.AvaliacaoEntradaDTO;
import br.uneb.lp3.trocaemrede.dto.ResumoAvaliacoesDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Avaliacao;
import br.uneb.lp3.trocaemrede.model.PropostaTroca;
import br.uneb.lp3.trocaemrede.model.StatusProposta;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.AvaliacaoRepository;
import br.uneb.lp3.trocaemrede.repository.PropostaRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacoes;
    private final PropostaRepository propostas;
    private final UsuarioRepository usuarios;

    public AvaliacaoService(AvaliacaoRepository avaliacoes, PropostaRepository propostas, UsuarioRepository usuarios) {
        this.avaliacoes = avaliacoes;
        this.propostas = propostas;
        this.usuarios = usuarios;
    }

    @Transactional
    public AvaliacaoDTO criar(Long propostaId, Long contaId, AvaliacaoEntradaDTO dados) {
        PropostaTroca proposta = buscarProposta(propostaId);
        Usuario proponente = proposta.getProponente();
        Usuario proprietario = proposta.getItemDesejado().getProprietario();

        // Somente os dois participantes da troca podem avaliar; o avaliado é sempre a outra parte.
        Usuario avaliador;
        Usuario avaliado;
        if (proponente.getId().equals(contaId)) {
            avaliador = proponente;
            avaliado = proprietario;
        } else if (proprietario.getId().equals(contaId)) {
            avaliador = proprietario;
            avaliado = proponente;
        } else {
            throw new AccessDeniedException("Somente os participantes da troca podem avaliá-la.");
        }

        // A avaliação só faz sentido depois que a troca foi efetivamente concluída.
        if (proposta.getStatus() != StatusProposta.CONCLUIDA) {
            throw new ConflitoException("A avaliação só pode ser enviada após a conclusão da troca.");
        }

        if (avaliacoes.existsByProposta_IdAndAvaliador_Id(propostaId, contaId)) {
            throw new ConflitoException("Você já avaliou esta troca.");
        }

        String comentario = dados.comentario() == null || dados.comentario().isBlank()
                ? null : dados.comentario().strip();
        Avaliacao avaliacao = new Avaliacao(proposta, avaliador, avaliado, dados.nota(), comentario);

        try {
            return paraDTO(avaliacoes.saveAndFlush(avaliacao));
        } catch (DataIntegrityViolationException erro) {
            // Protege contra dois envios simultâneos da mesma conta para a mesma proposta.
            throw new ConflitoException("Você já avaliou esta troca.", erro);
        }
    }

    public List<AvaliacaoDTO> listarPorProposta(Long propostaId, Long contaId) {
        PropostaTroca proposta = buscarProposta(propostaId);
        verificarParticipante(proposta, contaId);
        return avaliacoes.findByProposta_IdOrderByCriadaEmAscIdAsc(propostaId).stream()
                .map(this::paraDTO)
                .toList();
    }

    public ResumoAvaliacoesDTO resumirPorUsuario(Long usuarioId) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
        List<AvaliacaoDTO> lista = avaliacoes.findByAvaliado_IdOrderByCriadaEmDescIdDesc(usuarioId).stream()
                .map(this::paraDTO)
                .toList();
        Double media = lista.isEmpty() ? null
                : Math.round(lista.stream().mapToInt(AvaliacaoDTO::nota).average().orElse(0.0) * 10.0) / 10.0;
        return new ResumoAvaliacoesDTO(usuario.getId(), usuario.getNome(), media, lista.size(), lista);
    }

    private PropostaTroca buscarProposta(Long propostaId) {
        return propostas.findById(propostaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Proposta não encontrada."));
    }

    private void verificarParticipante(PropostaTroca proposta, Long contaId) {
        if (!proposta.getProponente().getId().equals(contaId)
                && !proposta.getItemDesejado().getProprietario().getId().equals(contaId)) {
            throw new AccessDeniedException("Somente os participantes podem consultar as avaliações desta troca.");
        }
    }

    private AvaliacaoDTO paraDTO(Avaliacao avaliacao) {
        return new AvaliacaoDTO(
                avaliacao.getId(),
                avaliacao.getProposta().getId(),
                avaliacao.getAvaliador().getId(),
                avaliacao.getAvaliador().getNome(),
                avaliacao.getAvaliado().getId(),
                avaliacao.getAvaliado().getNome(),
                avaliacao.getNota(),
                avaliacao.getComentario(),
                avaliacao.getCriadaEm());
    }
}
