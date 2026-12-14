package br.uneb.lp3.trocaemrede.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.CatalogoPaginaDTO;
import br.uneb.lp3.trocaemrede.dto.ItemDTO;
import br.uneb.lp3.trocaemrede.dto.ItemEntradaDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Categoria;
import br.uneb.lp3.trocaemrede.model.EstadoConservacao;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.PropostaTroca;
import br.uneb.lp3.trocaemrede.model.StatusItem;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.CategoriaRepository;
import br.uneb.lp3.trocaemrede.repository.ControleTrocaRepository;
import br.uneb.lp3.trocaemrede.repository.ItemDesejoRepository;
import br.uneb.lp3.trocaemrede.repository.ItemRepository;
import br.uneb.lp3.trocaemrede.repository.PropostaRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itens;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final ControleTrocaRepository controle;
    private final PropostaRepository propostas;
    private final ItemDesejoRepository desejos;

    public ItemService(ItemRepository itens, CategoriaRepository categorias, UsuarioRepository usuarios,
            ControleTrocaRepository controle, PropostaRepository propostas, ItemDesejoRepository desejos) {
        this.itens = itens;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.controle = controle;
        this.propostas = propostas;
        this.desejos = desejos;
    }

    public List<ItemDTO> listar(Long contaId) {
        return itens.findByProprietario_IdOrderByIdDesc(contaId).stream()
                .map(this::paraDTO)
                .toList();
    }

    public ItemDTO buscar(Long id, Long contaId) {
        return paraDTO(buscarItemDoTitular(id, contaId));
    }

    public CatalogoPaginaDTO buscarCatalogo(String busca, Long categoriaId, EstadoConservacao estadoConservacao,
            int pagina, int tamanho, Long contaId) {
        PageRequest paginacao = PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.DESC, "id"));
        Page<Item> resultado = itens.buscarCatalogo(StatusItem.DISPONIVEL,
                busca.strip().toLowerCase(Locale.ROOT), categoriaId, estadoConservacao, paginacao);
        List<Long> itensPropriosIds = contaId == null ? List.of() : resultado.getContent().stream()
                .filter(item -> item.getProprietario().getId().equals(contaId))
                .map(Item::getId)
                .toList();
        return new CatalogoPaginaDTO(resultado.map(this::paraDTO).getContent(), resultado.getNumber(),
                resultado.getTotalElements(), resultado.getTotalPages(), itensPropriosIds);
    }

    public ItemDTO buscarAnuncioParaTroca(Long id, Long contaId) {
        Item item = buscarEntidade(id);
        if (item.getProprietario().getId().equals(contaId)) {
            throw new ConflitoException("Escolha um anúncio de outra pessoa para propor a troca.");
        }
        if (item.getStatus() != StatusItem.DISPONIVEL) {
            throw new ConflitoException("Este anúncio não está disponível para troca.");
        }
        return paraDTO(item);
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
        controle.bloquear();
        Item item = buscarItemDoTitular(id, contaId);
        verificarDisponibilidade(item);
        ItemDTO anterior = paraDTO(item);
        Categoria categoria = buscarCategoria(dados.categoriaId());
        item.atualizarDados(dados.titulo().strip(), dados.descricao().strip(), categoria,
                dados.estadoConservacao(), normalizarFoto(dados.fotoUrl()));
        ItemDTO atualizado = paraDTO(item);
        // Se o conteúdo do anúncio mudou de fato, propostas pendentes ficam desatualizadas para não trocar sob outra descrição.
        if (!anterior.equals(atualizado)) {
            propostas.buscarPendentesComItens(List.of(id)).forEach(PropostaTroca::desatualizar);
        }
        return atualizado;
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        controle.bloquear();
        Item item = buscarItemDoTitular(id, contaId);
        verificarDisponibilidade(item);
        try {
            // Remove favoritos vinculados antes da exclusão para evitar erro de chave estrangeira em anúncios sem propostas.
            desejos.deleteByItem_Id(id);
            itens.delete(item);
            itens.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ConflitoException("Não é possível excluir um anúncio com registros vinculados.", erro);
        }
    }

    private Item buscarItemDoTitular(Long id, Long contaId) {
        Item item = buscarEntidade(id);
        if (!item.getProprietario().getId().equals(contaId)) {
            throw new AccessDeniedException("Apenas o dono pode gerenciar este anúncio.");
        }
        return item;
    }

    private Item buscarEntidade(Long id) {
        return itens.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Anúncio não encontrado."));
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
