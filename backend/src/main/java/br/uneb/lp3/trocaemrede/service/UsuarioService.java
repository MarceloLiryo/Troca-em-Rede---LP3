package br.uneb.lp3.trocaemrede.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uneb.lp3.trocaemrede.dto.SessaoDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioCadastroDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioEntradaDTO;
import br.uneb.lp3.trocaemrede.dto.UsuarioResumoDTO;
import br.uneb.lp3.trocaemrede.exception.ConflitoException;
import br.uneb.lp3.trocaemrede.exception.RegistroNaoEncontradoException;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.ItemDesejoRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ItemDesejoRepository desejos;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
            ItemDesejoRepository desejos) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.desejos = desejos;
    }

    public List<UsuarioResumoDTO> listar(Long contaId) {
        buscarEntidade(contaId);
        return usuarioRepository.findAllByOrderByNomeAscIdAsc().stream()
                .map(usuario -> new UsuarioResumoDTO(usuario.getId(), usuario.getNome(), usuario.getCidade()))
                .toList();
    }

    public UsuarioDTO buscar(Long id, Long contaId) {
        Usuario usuario = buscarEntidade(id);
        verificarTitular(id, contaId);
        return paraDTO(usuario);
    }

    public Optional<SessaoDTO> consultarSessao(Long contaId) {
        return usuarioRepository.findById(contaId)
                .map(usuario -> new SessaoDTO(usuario.getId(), usuario.getNome(), usuario.getEmail()));
    }

    @Transactional
    public UsuarioDTO criar(UsuarioCadastroDTO cadastro) {
        UsuarioEntradaDTO dados = cadastro.dados();
        Usuario usuario = new Usuario(dados.nome().strip(), normalizarEmail(dados.email()),
                dados.cidade().strip(), dados.telefone().strip(), passwordEncoder.encode(cadastro.senha()));
        return persistir(usuario);
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, Long contaId, UsuarioEntradaDTO dados) {
        verificarTitular(id, contaId);
        Usuario usuario = buscarEntidade(id);
        usuario.atualizarDados(dados.nome().strip(), normalizarEmail(dados.email()),
                dados.cidade().strip(), dados.telefone().strip());
        return persistir(usuario);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        verificarTitular(id, contaId);
        Usuario usuario = buscarEntidade(id);
        try {
            desejos.deleteByUsuario_Id(id);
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

    private void verificarTitular(Long id, Long contaId) {
        if (!id.equals(contaId)) {
            throw new AccessDeniedException("Apenas o titular pode gerenciar esta conta.");
        }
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
