package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data JPA de {@link Servico}.
 */
@Repository
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    /** Derived query: SELECT s FROM Servico s ORDER BY s.codigo ASC. */
    List<Servico> findAllByOrderByCodigoAsc();
}
