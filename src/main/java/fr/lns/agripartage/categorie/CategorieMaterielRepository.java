package fr.lns.agripartage.categorie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategorieMaterielRepository extends JpaRepository<CategorieMateriel, Long> {

    Optional<CategorieMateriel> findByLibelleCategorieIgnoreCase(String libelleCategorie);

    boolean existsByLibelleCategorieIgnoreCase(String libelleCategorie);
}
