package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.OrdemServico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório Spring Data JPA de {@link OrdemServico}.
 */
@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    /** Derived query: ordens ordenadas pelo código. */
    List<OrdemServico> findAllByOrderByCodigoAsc();

    /** Derived query: existe alguma ordem de serviço vinculada a esta peça? */
    boolean existsByPecas_Codigo(Long pecaCodigo);

    /** Derived query: existe alguma ordem de serviço vinculada a este serviço? */
    boolean existsByServicos_Codigo(Long servicoCodigo);

    /** JPQL com lock pessimista (equivalente ao antigo SELECT ... FOR UPDATE). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrdemServico o WHERE o.codigo = :codigo")
    Optional<OrdemServico> findByIdForUpdate(@Param("codigo") Long codigo);
}
