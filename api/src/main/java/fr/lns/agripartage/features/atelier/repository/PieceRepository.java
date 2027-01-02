package fr.lns.agripartage.features.atelier.repository;

import fr.lns.agripartage.features.atelier.model.Piece;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PieceRepository extends JpaRepository<Piece, Long> {

    Optional<Piece> findByReferenceFournisseur(String referenceFournisseur);

    boolean existsByReferenceFournisseur(String referenceFournisseur);
}
