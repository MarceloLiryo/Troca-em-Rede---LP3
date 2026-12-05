package br.uneb.lp3.trocaemrede.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.UsuarioDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioEntradaDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAllByOrderByNomeAscIdAsc().stream()
                .map(this::paraDTO)
                .toList();
    }

    public UsuarioDTO buscar(Long id) {
        return paraDTO(buscarEntidade(id));
    }

    @Transactional
    public UsuarioDTO criar(UsuarioEntradaDTO dados) {
        Usuario usuario = new Usuario(dados.nome().strip(), normalizarEmail(dados.email()),
                dados.cidade().strip(), dados.telefone().strip());
        return persistir(usuario);
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioEntradaDTO dados) {
        Usuario usuario = buscarEntidade(id);
        usuario.atualizarDados(dados.nome().strip(), normalizarEmail(dados.email()),
                dados.cidade().strip(), dados.telefone().strip());
        return persistir(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = buscarEntidade(id);
        try {
            usuarioRepository.delete(usuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            throw new ConflitoException("Não é possível excluir um usuário com registros vinculados.", erro);
        }
    }

    private Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
    }

    private UsuarioDTO persistir(Usuario usuario) {
        try {
            // A restrição do banco vale também quando dois cadastros chegam ao mesmo tempo.
            return paraDTO(usuarioRepository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException erro) {
            throw new ConflitoException("Já existe um usuário com esse e-mail.", erro);
        }
    }

    private String normalizarEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    private UsuarioDTO paraDTO(Usuario usuario) {
        return new UsuarioDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getCidade(), usuario.getTelefone());
    }
}
