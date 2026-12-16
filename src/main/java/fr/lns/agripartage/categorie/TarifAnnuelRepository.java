package fr.lns.agripartage.categorie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TarifAnnuelRepository extends JpaRepository<TarifAnnuel, Long> {

    Optional<TarifAnnuel> findByCategorieIdAndAnneeTarif(Long categorieId, int anneeTarif);

    List<TarifAnnuel> findByAnneeTarif(int anneeTarif);
}
