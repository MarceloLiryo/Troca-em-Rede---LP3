package br.uneb.lp3.trocaemrede.config;

import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.ELETRONICOS;
import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.LIVROS;
import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.MODA_E_ACESSORIOS;
import static br.uneb.lp3.trocaemrede.model.EstadoConservacao.BOM;
import static br.uneb.lp3.trocaemrede.model.EstadoConservacao.COMO_NOVO;
import static br.uneb.lp3.trocaemrede.model.EstadoConservacao.NOVO;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.uneb.lp3.trocaemrede.model.Categoria;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.CategoriaRepository;
import br.uneb.lp3.trocaemrede.repository.ItemRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;

@Configuration
@Profile("demo")
public class DadosDeDemonstracao {

    @Bean
    CommandLineRunner carregarDados(UsuarioRepository usuarios, CategoriaRepository categorias,
            ItemRepository itens, PasswordEncoder encoder) {
        return args -> {
            String senha = "lp3demo";
            Usuario amanda = new Usuario("Amanda Lima", "amanda@example.com", "Salvador", "(71) 90000-0001", encoder.encode(senha));
            Usuario bruno = new Usuario("Bruno Rocha", "bruno@example.com", "Camaçari", "(71) 90000-0002", encoder.encode(senha));
            Usuario camila = new Usuario("Camila Santos", "camila@example.com", "Lauro de Freitas", "(71) 90000-0003", encoder.encode(senha));
            usuarios.saveAll(List.of(amanda, bruno, camila,
                    new Usuario("Diego Almeida", "diego@example.com", "Salvador", "(71) 90000-0004", encoder.encode(senha)),
                    new Usuario("Elisa Costa", "elisa@example.com", "Simões Filho", "(71) 90000-0005", encoder.encode(senha))));

            var porCodigo = categorias.findAll().stream()
                    .collect(Collectors.toMap(Categoria::getCodigo, Function.identity()));

            itens.saveAll(List.of(
                    new Item(amanda, "Câmera analógica", "Inclui alça e tampa da lente.", porCodigo.get(ELETRONICOS), BOM, null),
                    new Item(amanda, "Coleção de romances", "Três livros de ficção de capa comum.", porCodigo.get(LIVROS), COMO_NOVO, null),
                    new Item(bruno, "Fones de ouvido", "Fones com fio e almofadas em bom estado.", porCodigo.get(ELETRONICOS), BOM, null),
                    new Item(bruno, "Mochila de lona", "Mochila verde com compartimento frontal.", porCodigo.get(MODA_E_ACESSORIOS), COMO_NOVO, null),
                    new Item(camila, "Livro de fotografia", "Edição de capa dura ainda sem uso.", porCodigo.get(LIVROS), NOVO, null)));
        };
    }
}
