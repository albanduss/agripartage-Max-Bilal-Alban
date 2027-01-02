package fr.lns.agripartage.features.atelier.dto;

import fr.lns.agripartage.features.atelier.model.Piece;

import java.math.BigDecimal;

public record PieceDTO(
        Long id,
        String referenceFournisseur,
        String libellePiece,
        BigDecimal prixUnitairePiece,
        int quantiteStock
) {
    public static PieceDTO fromEntity(Piece p) {
        return new PieceDTO(
                p.getId(),
                p.getReferenceFournisseur(),
                p.getLibellePiece(),
                p.getPrixUnitairePiece(),
                p.getQuantiteStock()
        );
    }
}
