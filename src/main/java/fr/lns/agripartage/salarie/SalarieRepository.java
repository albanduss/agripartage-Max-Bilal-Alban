package fr.lns.agripartage.salarie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalarieRepository extends JpaRepository<Salarie, Long> {

    Optional<Salarie> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    List<Salarie> findByPoste(Poste poste);
}
