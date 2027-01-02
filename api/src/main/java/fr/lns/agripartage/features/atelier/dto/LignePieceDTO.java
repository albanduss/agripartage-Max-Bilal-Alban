package fr.lns.agripartage.features.atelier.dto;

import fr.lns.agripartage.features.atelier.model.LignePiece;

import java.math.BigDecimal;

public record LignePieceDTO(
        Long id,
        Long pieceId,
        String referenceFournisseur,
        String libellePiece,
        int quantiteUtilisee,
        BigDecimal prixUnitaireApplique,
        BigDecimal sousTotal
) {
    public static LignePieceDTO fromEntity(LignePiece l) {
        return new LignePieceDTO(
                l.getId(),
                l.getPiece().getId(),
                l.getPiece().getReferenceFournisseur(),
                l.getPiece().getLibellePiece(),
                l.getQuantiteUtilisee(),
                l.getPrixUnitaireApplique(),
                l.sousTotal()
        );
    }
}
