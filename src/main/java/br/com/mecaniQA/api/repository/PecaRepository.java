package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.Peca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data JPA de {@link Peca}.
 * save, findById, findAll, deleteById e existsById são herdados de JpaRepository.
 */
@Repository
public interface PecaRepository extends JpaRepository<Peca, Long> {

    /** Derived query: SELECT p FROM Peca p ORDER BY p.codigo ASC. */
    List<Peca> findAllByOrderByCodigoAsc();
}
