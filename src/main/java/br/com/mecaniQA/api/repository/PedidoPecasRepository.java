package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.PedidoPecas;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório Spring Data JPA de {@link PedidoPecas}.
 * Os itens são carregados junto com o pedido (EntityGraph) para evitar N+1.
 */
@Repository
public interface PedidoPecasRepository extends JpaRepository<PedidoPecas, Long> {

    @Override
    @EntityGraph(attributePaths = {"itens", "itens.peca"})
    Optional<PedidoPecas> findById(Long codigo);

    /** Derived query com os itens carregados: pedidos ordenados pelo código. */
    @EntityGraph(attributePaths = {"itens", "itens.peca"})
    List<PedidoPecas> findAllByOrderByCodigoAsc();

    /**
     * Derived query: existe algum pedido com item que use esta peça?
     * Gera: SELECT ... FROM pedidos_pecas p JOIN itens_pedido_peca i ... WHERE i.peca_codigo = ?
     */
    boolean existsByItens_Peca_Codigo(Long pecaCodigo);

    /**
     * JPQL com lock pessimista (equivalente ao antigo SELECT ... FOR UPDATE):
     * garante que duas requisições não alterem o mesmo pedido ao mesmo tempo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PedidoPecas p WHERE p.codigo = :codigo")
    Optional<PedidoPecas> findByIdForUpdate(@Param("codigo") Long codigo);
}
