package fr.lns.agripartage.features.materiel.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreerOutilAtteleDTO(
        @NotBlank(message = "Le numéro d'inventaire est obligatoire.") @Size(max = 10) String numInventaire,
        @NotBlank(message = "La désignation est obligatoire.") @Size(max = 100) String designation,
        @NotBlank(message = "La marque est obligatoire.") @Size(max = 50) String marque,
        @NotBlank(message = "Le modèle est obligatoire.") @Size(max = 50) String modele,
        @NotNull(message = "La date d'achat est obligatoire.") LocalDate dateAchat,
        @NotNull @DecimalMin(value = "0.00", message = "Le prix d'achat ne peut pas être négatif.") BigDecimal prixAchat,
        @NotNull(message = "La catégorie est obligatoire.") Long categorieId,
        @NotNull(message = "Le responsable est obligatoire.") Long responsableId,
        @NotNull @DecimalMin(value = "0.01", message = "La largeur de travail doit être positive.") BigDecimal largeurTravail,
        @Positive(message = "La puissance minimale du tracteur doit être positive.") int puissanceMinCh
) {
}
