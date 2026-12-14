package br.uneb.lp3.trocaemrede.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.MensagemPropostaDTO;
import br.uneb.lp3.trocaemrede.dto.MensagemPropostaEntradaDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.MensagemProposta;
import br.uneb.lp3.trocaemrede.model.PropostaTroca;
import br.uneb.lp3.trocaemrede.model.StatusProposta;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.MensagemPropostaRepository;
import br.uneb.lp3.trocaemrede.repository.PropostaRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class MensagemPropostaService {

    private final MensagemPropostaRepository mensagens;
    private final PropostaRepository propostas;
    private final UsuarioRepository usuarios;

    public MensagemPropostaService(MensagemPropostaRepository mensagens, PropostaRepository propostas,
            UsuarioRepository usuarios) {
        this.mensagens = mensagens;
        this.propostas = propostas;
        this.usuarios = usuarios;
    }

    public List<MensagemPropostaDTO> listar(Long propostaId, Long contaId) {
        PropostaTroca proposta = buscarProposta(propostaId);
        verificarParticipante(proposta, contaId);
        return mensagens.findByProposta_IdOrderByEnviadaEmAscIdAsc(propostaId).stream()
                .map(this::paraDTO)
                .toList();
    }

    @Transactional
    public MensagemPropostaDTO enviar(Long propostaId, Long contaId, MensagemPropostaEntradaDTO dados) {
        PropostaTroca proposta = buscarProposta(propostaId);
        verificarParticipante(proposta, contaId);

        // Novas mensagens só são permitidas enquanto a negociação está ativa; o histórico permanece legível depois.
        if (proposta.getStatus() != StatusProposta.PENDENTE && proposta.getStatus() != StatusProposta.ACEITA) {
            throw new ConflitoException("Não é possível enviar mensagens em uma proposta encerrada.");
        }

        Usuario autor = usuarios.findById(contaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
        MensagemProposta salva = mensagens.save(new MensagemProposta(proposta, autor, dados.conteudo().strip()));
        return paraDTO(salva);
    }

    private PropostaTroca buscarProposta(Long propostaId) {
        return propostas.findById(propostaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Proposta não encontrada."));
    }

    private void verificarParticipante(PropostaTroca proposta, Long contaId) {
        if (!proposta.getProponente().getId().equals(contaId)
                && !proposta.getItemDesejado().getProprietario().getId().equals(contaId)) {
            throw new AccessDeniedException("Somente os participantes podem acessar as mensagens desta proposta.");
        }
    }

    private MensagemPropostaDTO paraDTO(MensagemProposta mensagem) {
        return new MensagemPropostaDTO(
                mensagem.getId(),
                mensagem.getProposta().getId(),
                mensagem.getAutor().getId(),
                mensagem.getAutor().getNome(),
                mensagem.getConteudo(),
                mensagem.getEnviadaEm());
    }
}
