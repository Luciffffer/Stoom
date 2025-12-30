package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.match.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JpaMatchRepository extends JpaRepository<JpaMatchEntity, UUID> {


}
