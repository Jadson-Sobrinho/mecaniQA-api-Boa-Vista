package br.com.mecaniQA.api.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA mapeada para a tabela {@code pedidos_pecas}.
 * Os itens são gravados/removidos em cascata junto com o pedido.
 */
@Entity
@Table(name = "pedidos_pecas")
public class PedidoPecas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusPedidoPecas status;

    /** Lado inverso do relacionamento: a FK fica em itens_pedido_peca.pedido_codigo. */
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("codigo ASC")
    private List<ItemPedidoPeca> itens = new ArrayList<>();

    /** Construtor padrão exigido pelo JPA. */
    public PedidoPecas() {
    }

    public PedidoPecas(Long codigo, StatusPedidoPecas status, List<ItemPedidoPeca> itens) {
        this.codigo = codigo;
        this.status = status;
        this.itens = itens != null ? itens : new ArrayList<>();
    }

    public static class Builder {

        private Long codigo;
        private StatusPedidoPecas status = StatusPedidoPecas.EM_ORCAMENTO;
        private List<ItemPedidoPeca> itens = new ArrayList<>();

        public Builder codigo(Long codigo) {
            this.codigo = codigo;
            return this;
        }

        public Builder status(StatusPedidoPecas status) {
            if (status != null) {
                this.status = status;
            }
            return this;
        }

        public Builder itens(List<ItemPedidoPeca> itens) {
            if (itens != null) {
                this.itens = itens;
            }
            return this;
        }

        public Builder adicionarItem(ItemPedidoPeca item) {
            if (item != null) {
                this.itens.add(item);
            }
            return this;
        }

        public PedidoPecas build() {
            PedidoPecas pedido = new PedidoPecas(codigo, status, itens);
            for (ItemPedidoPeca item : itens) {
                if (item != null) {
                    item.setPedido(pedido);
                }
            }
            return pedido;
        }
    }

    /** Mantém os dois lados do relacionamento sincronizados. */
    public boolean adicionarItem(ItemPedidoPeca item) {
        if (item == null) {
            return false;
        }
        if (!itens.contains(item)) {
            itens.add(item);
        }
        item.setPedido(this);
        return true;
    }

    public boolean removerItem(ItemPedidoPeca item) {
        if (item == null || !itens.remove(item)) {
            return false;
        }
        if (item.getPedido() == this) {
            item.setPedido(null);
        }
        return true;
    }

    public Long getCodigo() {
        return codigo;
    }

    public StatusPedidoPecas getStatus() {
        return status;
    }

    public List<ItemPedidoPeca> getItens() {
        return itens;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public void setStatus(StatusPedidoPecas status) {
        this.status = status;
    }

    public void setItens(List<ItemPedidoPeca> itens) {
        this.itens = itens;
    }
}
