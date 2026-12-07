package br.uneb.lp3.trocaemrede.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "itens")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Usuario proprietario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EstadoConservacao estadoConservacao;

    @Column(length = 2048)
    private String fotoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatusItem status = StatusItem.DISPONIVEL;

    protected Item() {
    }

    public Item(Usuario proprietario, String titulo, String descricao, Categoria categoria,
            EstadoConservacao estadoConservacao, String fotoUrl) {
        this.proprietario = proprietario;
        atualizarDados(titulo, descricao, categoria, estadoConservacao, fotoUrl);
    }

    public void atualizarDados(String titulo, String descricao, Categoria categoria,
            EstadoConservacao estadoConservacao, String fotoUrl) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.categoria = categoria;
        this.estadoConservacao = estadoConservacao;
        this.fotoUrl = fotoUrl;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Usuario getProprietario() {
        return proprietario;
    }

    public EstadoConservacao getEstadoConservacao() {
        return estadoConservacao;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public StatusItem getStatus() {
        return status;
    }

    public void reservar() {
        status = StatusItem.RESERVADO;
    }

    public void marcarComoTrocado() {
        status = StatusItem.TROCADO;
    }
}
