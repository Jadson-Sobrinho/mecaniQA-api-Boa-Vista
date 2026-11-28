package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA mapeada para a tabela {@code ordens_servico}.
 * Peças e serviços são vinculados pelas tabelas associativas
 * {@code ordem_servico_pecas} e {@code ordem_servico_servicos}.
 */
@Entity
@Table(name = "ordens_servico")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;

    @Column(name = "descricao", nullable = false, length = 2000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusOrdemServico status;

    @ManyToMany
    @JoinTable(
            name = "ordem_servico_pecas",
            joinColumns = @JoinColumn(name = "ordem_codigo"),
            inverseJoinColumns = @JoinColumn(name = "peca_codigo"))
    @OrderBy("codigo ASC")
    private List<Peca> pecas = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "ordem_servico_servicos",
            joinColumns = @JoinColumn(name = "ordem_codigo"),
            inverseJoinColumns = @JoinColumn(name = "servico_codigo"))
    @OrderBy("codigo ASC")
    private List<Servico> servicos = new ArrayList<>();

    /** Construtor padrão exigido pelo JPA. */
    protected OrdemServico() {
    }

    private OrdemServico(Builder builder) {
        this.codigo = builder.codigo;
        this.descricao = builder.descricao;
        this.status = builder.status;
        this.pecas = builder.pecas;
        this.servicos = builder.servicos;
    }

    public static class Builder {

        private Long codigo;
        private String descricao;
        private StatusOrdemServico status = StatusOrdemServico.ABERTO;
        private List<Peca> pecas = new ArrayList<>();
        private List<Servico> servicos = new ArrayList<>();

        public Builder codigo(Long codigo) {
            this.codigo = codigo;
            return this;
        }

        public Builder descricao(String descricao) {
            this.descricao = descricao;
            return this;
        }

        public Builder status(StatusOrdemServico status) {
            this.status = status;
            return this;
        }

        public Builder pecas(List<Peca> pecas) {
            this.pecas = new ArrayList<>(pecas);
            return this;
        }

        public Builder servicos(List<Servico> servicos) {
            this.servicos = new ArrayList<>(servicos);
            return this;
        }

        public OrdemServico build() {
            return new OrdemServico(this);
        }
    }

    public Long getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public List<Peca> getPecas() {
        return pecas;
    }

    public List<Servico> getServicos() {
        return servicos;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setStatus(StatusOrdemServico status) {
        this.status = status;
    }

    public void setPecas(List<Peca> pecas) {
        this.pecas = pecas;
    }

    public void setServicos(List<Servico> servicos) {
        this.servicos = servicos;
    }
}
