package be.kdg.ipj3.platform.backend.common.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EntityRepository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    long count();
    void save(T entity);
    void delete(T entity);
}
