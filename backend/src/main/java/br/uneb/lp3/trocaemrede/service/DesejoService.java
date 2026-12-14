package br.uneb.lp3.trocaemrede.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.ItemDesejoDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.ItemDesejo;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.ItemDesejoRepository;
import br.uneb.lp3.trocaemrede.repository.ItemRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class DesejoService {

    private final ItemDesejoRepository desejos;
    private final ItemRepository itens;
    private final UsuarioRepository usuarios;

    public DesejoService(ItemDesejoRepository desejos, ItemRepository itens, UsuarioRepository usuarios) {
        this.desejos = desejos;
        this.itens = itens;
        this.usuarios = usuarios;
    }

    public List<ItemDesejoDTO> listar(Long contaId) {
        return desejos.findByUsuario_IdOrderBySalvoEmDescIdDesc(contaId).stream()
                .map(this::paraDTO)
                .toList();
    }

    @Transactional
    public ItemDesejoDTO adicionar(Long contaId, Long itemId) {
        Usuario usuario = usuarios.findById(contaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
        Item item = itens.findById(itemId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Anúncio não encontrado."));

        // Não faz sentido salvar o próprio anúncio na lista de desejos.
        if (item.getProprietario().getId().equals(contaId)) {
            throw new ConflitoException("Você não pode adicionar seu próprio anúncio à lista de desejos.");
        }

        if (desejos.existsByUsuario_IdAndItem_Id(contaId, itemId)) {
            throw new ConflitoException("Este anúncio já está na sua lista de desejos.");
        }

        try {
            return paraDTO(desejos.saveAndFlush(new ItemDesejo(usuario, item)));
        } catch (DataIntegrityViolationException erro) {
            // Garante consistência caso dois cliques simultâneos tentem salvar o mesmo favorito.
            throw new ConflitoException("Este anúncio já está na sua lista de desejos.", erro);
        }
    }

    @Transactional
    public void remover(Long contaId, Long itemId) {
        ItemDesejo desejo = desejos.findByUsuario_IdAndItem_Id(contaId, itemId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Item não encontrado na lista de desejos."));
        desejos.delete(desejo);
    }

    private ItemDesejoDTO paraDTO(ItemDesejo desejo) {
        Item item = desejo.getItem();
        return new ItemDesejoDTO(
                desejo.getId(),
                item.getId(),
                item.getTitulo(),
                item.getDescricao(),
                item.getCategoria().getNome(),
                item.getEstadoConservacao(),
                item.getFotoUrl(),
                item.getStatus(),
                item.getProprietario().getNome(),
                desejo.getSalvoEm());
    }
}
