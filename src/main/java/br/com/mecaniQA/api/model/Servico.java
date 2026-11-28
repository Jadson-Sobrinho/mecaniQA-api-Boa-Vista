package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade JPA mapeada para a tabela {@code servicos} (database/schema.sql).
 */
@Entity
@Table(name = "servicos")
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    /** Tempo estimado em minutos (coluna tempo_estimado_minutos). */
    @Column(name = "tempo_estimado_minutos", nullable = false)
    private Integer tempoEstimado;

    @Column(name = "custo_tabelado", nullable = false, precision = 12, scale = 2)
    private BigDecimal custoTabelado;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_ultima_atualizacao", nullable = false)
    private LocalDateTime dataUltimaAtualizacao;

    /** Construtor padrão exigido pelo JPA. */
    protected Servico() {
    }

    public Servico(String nome, Integer tempoEstimado, BigDecimal custoTabelado) {
        this.nome = nome;
        this.tempoEstimado = tempoEstimado;
        this.custoTabelado = custoTabelado;
    }

    @PrePersist
    protected void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.dataCriacao = agora;
        this.dataUltimaAtualizacao = agora;
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.dataUltimaAtualizacao = LocalDateTime.now();
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getTempoEstimado() {
        return tempoEstimado;
    }

    public void setTempoEstimado(Integer tempoEstimado) {
        this.tempoEstimado = tempoEstimado;
    }

    public BigDecimal getCustoTabelado() {
        return custoTabelado;
    }

    public void setCustoTabelado(BigDecimal custoTabelado) {
        this.custoTabelado = custoTabelado;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataUltimaAtualizacao() {
        return dataUltimaAtualizacao;
    }
}
