package br.uneb.lp3.trocaemrede.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "propostas")
public class PropostaTroca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proponente_id", nullable = false)
    private Usuario proponente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_desejado_id", nullable = false)
    private Item itemDesejado;

    @ManyToMany
    @JoinTable(name = "proposta_itens_ofertados",
            joinColumns = @JoinColumn(name = "proposta_id"),
            inverseJoinColumns = @JoinColumn(name = "item_id"))
    private Set<Item> itensOfertados = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "proposta_titulos", joinColumns = @JoinColumn(name = "proposta_id"))
    @MapKeyColumn(name = "item_id")
    @Column(name = "titulo", nullable = false, length = 120)
    private Map<Long, String> titulosNoEnvio = new HashMap<>();

    @Column(length = 500)
    private String mensagem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatusProposta status = StatusProposta.PENDENTE;

    @Column(nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    protected PropostaTroca() {
    }

    public PropostaTroca(Usuario proponente, Item itemDesejado, List<Item> itensOfertados, String mensagem) {
        this.proponente = proponente;
        this.itemDesejado = itemDesejado;
        this.itensOfertados.addAll(itensOfertados);
        for (Item item : itensEnvolvidos()) {
            titulosNoEnvio.put(item.getId(), item.getTitulo());
        }
        this.mensagem = mensagem;
    }

    public Long getId() {
        return id;
    }

    public Usuario getProponente() {
        return proponente;
    }

    public Item getItemDesejado() {
        return itemDesejado;
    }

    public Set<Item> getItensOfertados() {
        return itensOfertados;
    }

    public String getMensagem() {
        return mensagem;
    }

    public StatusProposta getStatus() {
        return status;
    }

    public void aceitar() {
        status = StatusProposta.ACEITA;
    }

    public void recusar() {
        status = StatusProposta.RECUSADA;
    }

    public void cancelar() {
        status = StatusProposta.CANCELADA;
    }

    public void concluir() {
        status = StatusProposta.CONCLUIDA;
    }

    public void desatualizar() {
        status = StatusProposta.DESATUALIZADA;
    }

    public String tituloNoEnvio(Item item) {
        return titulosNoEnvio.getOrDefault(item.getId(), item.getTitulo());
    }

    public List<Item> itensEnvolvidos() {
        List<Item> itens = new ArrayList<>(itensOfertados);
        itens.add(itemDesejado);
        return itens;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
