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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "avaliacoes",
        uniqueConstraints = @UniqueConstraint(name = "uk_avaliacao_proposta_avaliador",
                columnNames = {"proposta_id", "avaliador_id"}))
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposta_id", nullable = false)
    private PropostaTroca proposta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avaliador_id", nullable = false)
    private Usuario avaliador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avaliado_id", nullable = false)
    private Usuario avaliado;

    @Column(nullable = false)
    private Integer nota;

    @Column(length = 500)
    private String comentario;

    @Column(nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    protected Avaliacao() {
    }

    public Avaliacao(PropostaTroca proposta, Usuario avaliador, Usuario avaliado, Integer nota, String comentario) {
        this.proposta = proposta;
        this.avaliador = avaliador;
        this.avaliado = avaliado;
        this.nota = nota;
        this.comentario = comentario;
    }

    public Long getId() {
        return id;
    }

    public PropostaTroca getProposta() {
        return proposta;
    }

    public Usuario getAvaliador() {
        return avaliador;
    }

    public Usuario getAvaliado() {
        return avaliado;
    }

    public Integer getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
