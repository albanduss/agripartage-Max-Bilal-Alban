package fr.lns.agripartage.features.bons.repository;

import fr.lns.agripartage.features.bons.model.BonDeTravail;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BonDeTravailRepository extends JpaRepository<BonDeTravail, Long> {

    List<BonDeTravail> findByExploitationIdOrderByDateUtilisationDesc(Long exploitationId);

    List<BonDeTravail> findByExploitationIdAndFactureIsNullOrderByDateUtilisationDesc(Long exploitationId);

    List<BonDeTravail> findByFactureIsNullOrderByDateUtilisationDesc();

    List<BonDeTravail> findByMaterielIdOrderByDateUtilisationDesc(Long materielId);

    List<BonDeTravail> findByExploitationIdAndDateUtilisationBetween(Long exploitationId, LocalDate debut, LocalDate fin);

    List<BonDeTravail> findByExploitationIdAndFactureIsNullAndDateUtilisationBetween(Long exploitationId, LocalDate debut, LocalDate fin);

    boolean existsByNumBon(String numBon);
}
