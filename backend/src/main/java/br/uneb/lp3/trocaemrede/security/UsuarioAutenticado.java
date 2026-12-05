package br.uneb.lp3.trocaemrede.security;

import java.util.List;

import org.springframework.security.core.userdetails.User;

import br.uneb.lp3.trocaemrede.model.Usuario;

public class UsuarioAutenticado extends User {

    private final Long id;

    public UsuarioAutenticado(Usuario usuario) {
        super(usuario.getEmail(), usuario.getSenhaHash(), List.of());
        this.id = usuario.getId();
    }

    public Long getId() {
        return id;
    }
}
