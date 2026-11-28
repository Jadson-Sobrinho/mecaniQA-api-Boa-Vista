package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Entidade JPA mapeada para a tabela {@code itens_pedido_peca}.
 * Cada item pertence a um {@link PedidoPecas} e referencia uma {@link Peca}.
 */
@Entity
@Table(name = "itens_pedido_peca")
public class ItemPedidoPeca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;

    /** FK pedido_codigo -> pedidos_pecas(codigo). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_codigo", nullable = false)
    private PedidoPecas pedido;

    /** FK peca_codigo -> pecas(codigo). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "peca_codigo", nullable = false)
    private Peca peca;

    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    /** Construtor padrão exigido pelo JPA. */
    public ItemPedidoPeca() {
    }

    public ItemPedidoPeca(Long codigo, PedidoPecas pedido, Peca peca, Integer quantidade) {
        this.codigo = codigo;
        this.pedido = pedido;
        this.peca = peca;
        this.quantidade = quantidade;
    }

    public static class Builder {

        private Long codigo;
        private PedidoPecas pedido;
        private Peca peca;
        private Integer quantidade;

        public Builder codigo(Long codigo) {
            this.codigo = codigo;
            return this;
        }

        public Builder pedido(PedidoPecas pedido) {
            this.pedido = pedido;
            return this;
        }

        public Builder peca(Peca peca) {
            this.peca = peca;
            return this;
        }

        public Builder quantidade(Integer quantidade) {
            this.quantidade = quantidade;
            return this;
        }

        public ItemPedidoPeca build() {
            return new ItemPedidoPeca(codigo, pedido, peca, quantidade);
        }
    }

    public Long getCodigo() {
        return codigo;
    }

    public PedidoPecas getPedido() {
        return pedido;
    }

    public Peca getPeca() {
        return peca;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public void setPedido(PedidoPecas pedido) {
        this.pedido = pedido;
    }

    public void setPeca(Peca peca) {
        this.peca = peca;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
