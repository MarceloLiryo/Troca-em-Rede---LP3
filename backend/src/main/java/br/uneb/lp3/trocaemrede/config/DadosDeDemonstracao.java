package br.uneb.lp3.trocaemrede.config;

import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.CASA_E_JARDIM;
import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.ELETRONICOS;
import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.ESPORTE_E_LAZER;
import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.LIVROS;
import static br.uneb.lp3.trocaemrede.model.CategoriaCodigo.MODA_E_ACESSORIOS;
import static br.uneb.lp3.trocaemrede.model.EstadoConservacao.BOM;
import static br.uneb.lp3.trocaemrede.model.EstadoConservacao.COMO_NOVO;
import static br.uneb.lp3.trocaemrede.model.EstadoConservacao.NOVO;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import br.uneb.lp3.trocaemrede.dto.AvaliacaoEntradaDTO;
import br.uneb.lp3.trocaemrede.dto.PropostaEntradaDTO;
import br.uneb.lp3.trocaemrede.model.Categoria;
import br.uneb.lp3.trocaemrede.model.Item;
import br.uneb.lp3.trocaemrede.model.Usuario;
import br.uneb.lp3.trocaemrede.repository.CategoriaRepository;
import br.uneb.lp3.trocaemrede.repository.ItemRepository;
import br.uneb.lp3.trocaemrede.repository.UsuarioRepository;
import br.uneb.lp3.trocaemrede.service.AvaliacaoService;
import br.uneb.lp3.trocaemrede.service.PropostaService;

@Configuration
@Profile("demo")
public class DadosDeDemonstracao {

    @Bean
    CommandLineRunner carregarDados(UsuarioRepository usuarios, CategoriaRepository categorias,
            ItemRepository itens, PasswordEncoder encoder, PropostaService propostas, AvaliacaoService avaliacoes,
            TransactionTemplate transacao, @Value("${demo.historico:true}") boolean carregarHistorico) {
        return args -> transacao.executeWithoutResult(status -> {
            String senha = "lp3demo";
            Usuario amanda = new Usuario("Amanda Lima", "amanda@example.com", "Salvador", "(71) 90000-0001", encoder.encode(senha));
            Usuario bruno = new Usuario("Bruno Rocha", "bruno@example.com", "Camaçari", "(71) 90000-0002", encoder.encode(senha));
            Usuario camila = new Usuario("Camila Santos", "camila@example.com", "Lauro de Freitas", "(71) 90000-0003", encoder.encode(senha)); //salvados em variaveis antes pq sao referenciados nos itens iniciais
            Usuario diego = new Usuario("Diego Almeida", "diego@example.com", "Salvador", "(71) 90000-0004", encoder.encode(senha));
            Usuario elisa = new Usuario("Elisa Costa", "elisa@example.com", "Simões Filho", "(71) 90000-0005", encoder.encode(senha));
            usuarios.saveAll(List.of(amanda, bruno, camila, diego,
                    new Usuario("teste", "aaa@aaa.aaa", "Salvador", "(71) 98888-9999", encoder.encode("111222333")),
                    elisa));

            var porCodigo = categorias.findAll().stream()
                    .collect(Collectors.toMap(Categoria::getCodigo, Function.identity()));

            Categoria eletronicos = porCodigo.get(ELETRONICOS);
            Categoria livros = porCodigo.get(LIVROS);
            Categoria moda = porCodigo.get(MODA_E_ACESSORIOS);
            Categoria casa = porCodigo.get(CASA_E_JARDIM);
            Categoria esporte = porCodigo.get(ESPORTE_E_LAZER);

            // Os cinco primeiros anúncios ficam livres para uma troca nova durante a apresentação.
            itens.saveAll(List.of(
                    new Item(amanda, "Câmera analógica", "Inclui alça e tampa da lente.", eletronicos, BOM, foto("camera")),
                    new Item(amanda, "Coleção de romances", "Livros de ficção de capa comum.", livros, COMO_NOVO, foto("romances")),
                    new Item(bruno, "Fones de ouvido", "Fones pretos com almofadas em bom estado.", eletronicos, BOM, foto("fones")),
                    new Item(bruno, "Mochila de lona", "Mochila azul com compartimento frontal.", moda, COMO_NOVO, foto("mochila")),
                    new Item(camila, "Livro de fotografia", "Edição ilustrada, ainda sem uso.", livros, NOVO, foto("fotografia"))));
            if (!carregarHistorico) {
                return;
            }

            Item relogio = new Item(amanda, "Relógio de pulso", "Pulseira de couro marrom.", moda, BOM, foto("relogio"));
            Item teclado = new Item(bruno, "Teclado compacto", "Teclado branco sem fio.", eletronicos, BOM, foto("teclado"));
            Item tenis = new Item(camila, "Tênis de corrida", "Par vermelho, tamanho 39.", esporte, COMO_NOVO, foto("tenis"));
            Item oculos = new Item(diego, "Óculos de sol", "Armação dourada com estojo.", moda, BOM, foto("oculos"));
            Item planta = new Item(elisa, "Suculenta", "Acompanha vaso de cerâmica.", casa, NOVO, foto("planta"));
            Item caneca = new Item(amanda, "Caneca branca", "Caneca de porcelana de 300 ml.", casa, NOVO, foto("caneca"));
            Item bicicleta = new Item(diego, "Bicicleta urbana", "Quadro de aço e pneus novos.", esporte, BOM, foto("bicicleta"));
            Item vinil = new Item(bruno, "Disco de vinil", "Edição de colecionador com encarte.", eletronicos, COMO_NOVO, foto("vinil"));
            Item bola = new Item(elisa, "Bola de futebol", "Usada em dois jogos.", esporte, BOM, foto("bola"));
            Item poesia = new Item(camila, "Livro de poesia", "Edição em inglês, sem anotações.", livros, COMO_NOVO, foto("poesia"));
            itens.saveAll(List.of(relogio, teclado, tenis, oculos, planta, caneca, bicicleta, vinil, bola, poesia));

            Long primeira = concluir(propostas, relogio, teclado, "Aceita o relógio pelo teclado?");
            avaliacoes.criar(primeira, amanda.getId(), new AvaliacaoEntradaDTO(5, "Todas as teclas funcionam bem."));
            avaliacoes.criar(primeira, bruno.getId(), new AvaliacaoEntradaDTO(4, "Relógio bem cuidado. Reagendamos a entrega uma vez."));

            Long segunda = concluir(propostas, tenis, oculos, "Posso levar o tênis ao campus na sexta.");
            avaliacoes.criar(segunda, camila.getId(), new AvaliacaoEntradaDTO(5, "Óculos sem riscos e com estojo."));
            avaliacoes.criar(segunda, diego.getId(), new AvaliacaoEntradaDTO(5, "O tamanho ficou perfeito. Obrigado!"));

            Long terceira = concluir(propostas, planta, caneca, "Troca a caneca por uma suculenta?");
            avaliacoes.criar(terceira, elisa.getId(), new AvaliacaoEntradaDTO(5, "A caneca chegou muito bem embalada."));

            Long aceita = propor(propostas, vinil, bicicleta, "É a edição que você estava procurando?");
            propostas.aceitar(aceita, diego.getId());
            propor(propostas, bola, poesia, "Tenho interesse no livro. Que tal uma bola de futebol?");
        });
    }

    private String foto(String nome) {
        return "/imagens/anuncios/" + nome + ".jpg";
    }

    private Long propor(PropostaService propostas, Item oferta, Item desejado, String mensagem) {
        var dados = new PropostaEntradaDTO(desejado.getId(), List.of(oferta.getId()), mensagem);
        return propostas.criar(oferta.getProprietario().getId(), dados).id();
    }

    private Long concluir(PropostaService propostas, Item oferta, Item desejado, String mensagem) {
        Long id = propor(propostas, oferta, desejado, mensagem);
        propostas.aceitar(id, desejado.getProprietario().getId());
        propostas.concluir(id, oferta.getProprietario().getId());
        return id;
    }
}
