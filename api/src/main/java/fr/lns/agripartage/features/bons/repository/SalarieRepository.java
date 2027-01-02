package fr.lns.agripartage.features.bons.repository;

import fr.lns.agripartage.features.bons.model.Salarie;
import fr.lns.agripartage.model.enums.Poste;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalarieRepository extends JpaRepository<Salarie, Long> {

    Optional<Salarie> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    List<Salarie> findByPoste(Poste poste);
}
