package br.uneb.lp3.trocaemrede.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.uneb.lp3.trocaemrede.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findAllByOrderByNomeAscIdAsc();
}
