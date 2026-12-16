package fr.lns.agripartage.atelier;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PieceRepository extends JpaRepository<Piece, Long> {

    Optional<Piece> findByReferenceFournisseur(String referenceFournisseur);

    boolean existsByReferenceFournisseur(String referenceFournisseur);
}
