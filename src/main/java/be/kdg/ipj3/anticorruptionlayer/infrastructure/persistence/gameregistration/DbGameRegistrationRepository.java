package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.gameregistration;

import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistration;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationRepository;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.gameregistration.jpa.JpaGameRegistrationEntity;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.gameregistration.jpa.JpaGameRegistryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbGameRegistrationRepository implements GameRegistrationRepository {
    private final JpaGameRegistryRepository jpaGameRegistryRepository;

    public DbGameRegistrationRepository(JpaGameRegistryRepository jpaGameRegistryRepository) {
        this.jpaGameRegistryRepository = jpaGameRegistryRepository;
    }

    @Override
    public Optional<GameRegistration> findById(GameRegistrationId gameRegistrationId) {
        return jpaGameRegistryRepository.findById(gameRegistrationId.value()).map(JpaGameRegistrationEntity::toDomain);
    }

    @Override
    public List<GameRegistration> findAll() {
        return jpaGameRegistryRepository.findAll().stream().map(JpaGameRegistrationEntity::toDomain).toList();
    }

    @Override
    public long count() {
        return jpaGameRegistryRepository.count();
    }

    @Override
    public void save(GameRegistration entity) {
        jpaGameRegistryRepository.save(JpaGameRegistrationEntity.fromDomain(entity));
    }

    @Override
    public void delete(GameRegistration entity) {
        jpaGameRegistryRepository.deleteById(entity.getRegistrationId().value());
    }
}
