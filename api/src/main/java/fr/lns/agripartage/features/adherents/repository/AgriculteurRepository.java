package fr.lns.agripartage.features.adherents.repository;

import fr.lns.agripartage.features.adherents.model.Agriculteur;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AgriculteurRepository extends JpaRepository<Agriculteur, Long> {

    Optional<Agriculteur> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Agriculteur> findByExploitationId(Long exploitationId);
}
