package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.gameregistration.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface JpaGameRegistryRepository extends JpaRepository<JpaGameRegistrationEntity, UUID> {
}
