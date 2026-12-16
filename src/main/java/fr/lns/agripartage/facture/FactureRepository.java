package fr.lns.agripartage.facture;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    Optional<Facture> findByNumFacture(String numFacture);

    boolean existsByNumFacture(String numFacture);

    List<Facture> findByExploitationIdOrderByDateEmissionDesc(Long exploitationId);

    List<Facture> findByStatut(StatutFacture statut);
}
