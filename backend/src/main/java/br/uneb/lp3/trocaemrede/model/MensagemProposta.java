package br.uneb.lp3.trocaemrede.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mensagens_proposta")
public class MensagemProposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposta_id", nullable = false)
    private PropostaTroca proposta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(nullable = false, length = 500)
    private String conteudo;

    @Column(nullable = false)
    private LocalDateTime enviadaEm = LocalDateTime.now();

    protected MensagemProposta() {
    }

    public MensagemProposta(PropostaTroca proposta, Usuario autor, String conteudo) {
        this.proposta = proposta;
        this.autor = autor;
        this.conteudo = conteudo;
    }

    public Long getId() {
        return id;
    }

    public PropostaTroca getProposta() {
        return proposta;
    }

    public Usuario getAutor() {
        return autor;
    }

    public String getConteudo() {
        return conteudo;
    }

    public LocalDateTime getEnviadaEm() {
        return enviadaEm;
    }
}
