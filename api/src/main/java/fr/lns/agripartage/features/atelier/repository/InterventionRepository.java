package fr.lns.agripartage.features.atelier.repository;

import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.model.enums.TypeIntervention;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {

    List<Intervention> findByMaterielIdOrderByDateInterventionDesc(Long materielId);

    List<Intervention> findByTypeIntervention(TypeIntervention typeIntervention);

    List<Intervention> findByTypeInterventionAndFactureIsNullAndBonOrigineExploitationId(TypeIntervention typeIntervention, Long exploitationId);

    boolean existsByNumIntervention(String numIntervention);
}
