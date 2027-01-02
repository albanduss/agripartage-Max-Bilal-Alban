package fr.lns.agripartage.features.facturation.repository;

import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.model.enums.StatutFacture;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    Optional<Facture> findByNumFacture(String numFacture);

    boolean existsByNumFacture(String numFacture);

    List<Facture> findByExploitationIdOrderByDateEmissionDesc(Long exploitationId);

    List<Facture> findByStatut(StatutFacture statut);
}
