package br.uneb.lp3.trocaemrede.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Configuration
public class UsuariosDeDemonstracao {

    @Bean
    CommandLineRunner carregarUsuarios(UsuarioRepository usuarios, PasswordEncoder encoder) {
        return args -> {
            String senha = "lp3-demo-2026";
            usuarios.saveAll(List.of(
                    new Usuario("Amanda Lima", "amanda@example.com", "Salvador", "(71) 90000-0001", encoder.encode(senha)),
                    new Usuario("Bruno Rocha", "bruno@example.com", "Camaçari", "(71) 90000-0002", encoder.encode(senha)),
                    new Usuario("Camila Santos", "camila@example.com", "Lauro de Freitas", "(71) 90000-0003", encoder.encode(senha)),
                    new Usuario("Diego Almeida", "diego@example.com", "Salvador", "(71) 90000-0004", encoder.encode(senha)),
                    new Usuario("Elisa Costa", "elisa@example.com", "Simões Filho", "(71) 90000-0005", encoder.encode(senha))));
        };
    }
}
