package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.playerprojection;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjectionRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.playerprojection.jpa.JpaPlayerProjectionEntity;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.persistence.playerprojection.jpa.JpaPlayerProjectionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbPlayerProjectionRepository implements PlayerProjectionRepository {
    private final JpaPlayerProjectionRepository jpaPlayerProjectionRepository;

    public DbPlayerProjectionRepository(JpaPlayerProjectionRepository jpaPlayerProjectionRepository) {
        this.jpaPlayerProjectionRepository = jpaPlayerProjectionRepository;
    }

    @Override
    public Optional<PlayerProjection> findById(PlayerProjectionId playerProjectionId) {
        return jpaPlayerProjectionRepository.findById(playerProjectionId.id())
                .map(JpaPlayerProjectionEntity::toDomain);
    }

    @Override
    public List<PlayerProjection> findAll() {
        return jpaPlayerProjectionRepository.findAll()
                .stream()
                .map(JpaPlayerProjectionEntity::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return jpaPlayerProjectionRepository.count();
    }

    @Override
    public void save(PlayerProjection entity) {
        jpaPlayerProjectionRepository.save(JpaPlayerProjectionEntity.fromDomain(entity));
    }

    @Override
    public void delete(PlayerProjection entity) {
        jpaPlayerProjectionRepository.delete(JpaPlayerProjectionEntity.fromDomain(entity));
    }
}