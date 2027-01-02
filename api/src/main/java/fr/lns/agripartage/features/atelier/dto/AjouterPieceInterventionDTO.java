package fr.lns.agripartage.features.atelier.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AjouterPieceInterventionDTO(
        @NotNull(message = "L'identifiant de la pièce est obligatoire.") Long pieceId,
        @Positive(message = "La quantité utilisée doit être strictement positive.") int quantiteUtilisee
) {
}
