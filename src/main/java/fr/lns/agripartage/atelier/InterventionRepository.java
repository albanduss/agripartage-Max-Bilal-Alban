package fr.lns.agripartage.atelier;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {

    List<Intervention> findByMaterielIdOrderByDateInterventionDesc(Long materielId);

    List<Intervention> findByTypeIntervention(TypeIntervention typeIntervention);

    List<Intervention> findByTypeInterventionAndFactureIsNullAndBonOrigineExploitationId(TypeIntervention typeIntervention, Long exploitationId);

    boolean existsByNumIntervention(String numIntervention);
}
