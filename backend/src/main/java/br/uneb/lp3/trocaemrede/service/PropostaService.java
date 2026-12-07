package br.uneb.lp3.trocaemrede.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.HistoricoPropostasDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaEntradaDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaHistoricoDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaHistoricoDTO.Anuncio;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.PropostaTroca;
import br.uneb.lp3.trocaemrede.model.StatusItem;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.ItemRepository;
import br.uneb.lp3.trocaemrede.repository.PropostaRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
public class PropostaService {

    private final PropostaRepository propostas;
    private final ItemRepository itens;
    private final UsuarioRepository usuarios;

    public PropostaService(PropostaRepository propostas, ItemRepository itens, UsuarioRepository usuarios) {
        this.propostas = propostas;
        this.itens = itens;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public HistoricoPropostasDTO listar(Long contaId) {
        List<PropostaHistoricoDTO> enviadas = new ArrayList<>();
        List<PropostaHistoricoDTO> recebidas = new ArrayList<>();

        for (PropostaTroca proposta : propostas
                .findByProponente_IdOrItemDesejado_Proprietario_IdOrderByCriadaEmDescIdDesc(contaId, contaId)) {
            if (proposta.getProponente().getId().equals(contaId)) {
                enviadas.add(resumir(proposta, proposta.getItemDesejado().getProprietario().getNome()));
            } else {
                recebidas.add(resumir(proposta, proposta.getProponente().getNome()));
            }
        }

        return new HistoricoPropostasDTO(enviadas, recebidas);
    }

    @Transactional
    public PropostaDTO criar(Long contaId, PropostaEntradaDTO dados) {
        Usuario proponente = usuarios.findById(contaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
        Item desejado = itens.findById(dados.itemDesejadoId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("Anúncio desejado não encontrado."));

        if (desejado.getProprietario().getId().equals(contaId)) {
            throw new ConflitoException("Escolha um anúncio de outra pessoa para propor a troca.");
        }

        verificarDisponibilidade(desejado);

        Set<Long> ids = new LinkedHashSet<>(dados.itensOfertadosIds());
        if (ids.size() != dados.itensOfertadosIds().size()) {
            throw new ConflitoException("Cada anúncio só pode ser ofertado uma vez na proposta.");
        }

        List<Item> ofertados = itens.findAllById(ids);
        if (ofertados.size() != ids.size()) {
            throw new RegistroNaoEncontradoException("Um dos anúncios ofertados não foi encontrado.");
        }

        for (Item item : ofertados) {
            if (!item.getProprietario().getId().equals(contaId)) {
                throw new AccessDeniedException("Você só pode ofertar anúncios seus.");
            }
            verificarDisponibilidade(item);
        }

        String mensagem = dados.mensagem() == null || dados.mensagem().isBlank() ? null : dados.mensagem().strip();
        PropostaTroca proposta = new PropostaTroca(proponente, desejado, ofertados, mensagem);

        try {
            propostas.saveAndFlush(proposta);
        } catch (DataIntegrityViolationException erro) {
            throw new ConflitoException("Um dos anúncios deixou de estar disponível para a proposta.", erro);
        }

        return new PropostaDTO(proposta.getId(), desejado.getId(), List.copyOf(ids), proposta.getMensagem(),
                proposta.getStatus(), proposta.getCriadaEm());
    }

    private void verificarDisponibilidade(Item item) {
        if (item.getStatus() != StatusItem.DISPONIVEL) {
            throw new ConflitoException("Todos os anúncios da proposta precisam estar disponíveis.");
        }
    }

    private PropostaHistoricoDTO resumir(PropostaTroca proposta, String outraPessoa) {
        Item desejado = proposta.getItemDesejado();
        List<Anuncio> ofertados = proposta.getItensOfertados().stream()
                .sorted(Comparator.comparing(Item::getId))
                .map(item -> new Anuncio(item.getId(), item.getTitulo()))
                .toList();
        return new PropostaHistoricoDTO(proposta.getId(), outraPessoa, new Anuncio(desejado.getId(), desejado.getTitulo()),
                ofertados, proposta.getMensagem(), proposta.getStatus(), proposta.getCriadaEm());
    }
}
