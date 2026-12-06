package br.uneb.lp3.trocaemrede.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.ItemDTO;
import br.uneb.lp3.trocaemrede.dto.ItemEntradaDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Categoria;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.StatusItem;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.CategoriaRepository;
import br.uneb.lp3.trocaemrede.repository.ItemRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itens;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;

    public ItemService(ItemRepository itens, CategoriaRepository categorias, UsuarioRepository usuarios) {
        this.itens = itens;
        this.categorias = categorias;
        this.usuarios = usuarios;
    }

    public List<ItemDTO> listar(Long contaId) {
        return itens.findByProprietario_IdOrderByIdDesc(contaId).stream()
                .map(this::paraDTO)
                .toList();
    }

    public ItemDTO buscar(Long id, Long contaId) {
        return paraDTO(buscarItemDoTitular(id, contaId));
    }

    @Transactional
    public ItemDTO criar(Long contaId, ItemEntradaDTO dados) {
        Usuario proprietario = usuarios.findById(contaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
        Categoria categoria = buscarCategoria(dados.categoriaId());
        Item item = new Item(proprietario, dados.titulo().strip(), dados.descricao().strip(),
                categoria, dados.estadoConservacao(), normalizarFoto(dados.fotoUrl()));
        return paraDTO(itens.save(item));
    }

    @Transactional
    public ItemDTO atualizar(Long id, Long contaId, ItemEntradaDTO dados) {
        Item item = buscarItemDoTitular(id, contaId);
        verificarDisponibilidade(item);
        Categoria categoria = buscarCategoria(dados.categoriaId());
        item.atualizarDados(dados.titulo().strip(), dados.descricao().strip(), categoria,
                dados.estadoConservacao(), normalizarFoto(dados.fotoUrl()));
        return paraDTO(item);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        Item item = buscarItemDoTitular(id, contaId);
        verificarDisponibilidade(item);
        try {
            itens.delete(item);
            itens.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ConflitoException("Não é possível excluir um anúncio com registros vinculados.", erro);
        }
    }

    private Item buscarItemDoTitular(Long id, Long contaId) {
        Item item = itens.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Anúncio não encontrado."));
        if (!item.getProprietario().getId().equals(contaId)) {
            throw new AccessDeniedException("Apenas o dono pode gerenciar este anúncio.");
        }
        return item;
    }

    private Categoria buscarCategoria(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Categoria não encontrada."));
    }

    private void verificarDisponibilidade(Item item) {
        if (item.getStatus() != StatusItem.DISPONIVEL) {
            throw new ConflitoException("Anúncios reservados ou trocados não podem ser editados ou excluídos.");
        }
    }

    private String normalizarFoto(String fotoUrl) {
        return fotoUrl == null || fotoUrl.isBlank() ? null : fotoUrl.strip();
    }

    private ItemDTO paraDTO(Item item) {
        Categoria categoria = item.getCategoria();
        return new ItemDTO(item.getId(), item.getTitulo(), item.getDescricao(), categoria.getId(),
                categoria.getNome(), item.getEstadoConservacao(), item.getFotoUrl(), item.getStatus());
    }
}
