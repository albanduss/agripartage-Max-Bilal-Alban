package fr.lns.agripartage.atelier;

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
