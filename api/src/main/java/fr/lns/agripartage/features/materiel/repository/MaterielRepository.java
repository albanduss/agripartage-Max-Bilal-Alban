package fr.lns.agripartage.features.materiel.repository;

import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.model.enums.EtatMateriel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterielRepository extends JpaRepository<Materiel, Long> {

    Optional<Materiel> findByNumInventaire(String numInventaire);

    boolean existsByNumInventaire(String numInventaire);

    List<Materiel> findByEtat(EtatMateriel etat);

    List<Materiel> findByCategorieId(Long categorieId);
}
