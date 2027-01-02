package fr.lns.agripartage.features.atelier.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreerPieceDTO(
        @NotBlank(message = "La référence fournisseur est obligatoire.") @Size(max = 30) String referenceFournisseur,
        @NotBlank(message = "Le libellé est obligatoire.") @Size(max = 100) String libellePiece,
        @NotNull @DecimalMin(value = "0.00", message = "Le prix unitaire ne peut pas être négatif.") BigDecimal prixUnitairePiece,
        @Min(value = 0, message = "La quantité en stock ne peut pas être négative.") int quantiteStock
) {
}
