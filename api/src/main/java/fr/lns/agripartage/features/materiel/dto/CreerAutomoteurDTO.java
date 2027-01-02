package fr.lns.agripartage.features.materiel.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreerAutomoteurDTO(
        @NotBlank(message = "Le numéro d'inventaire est obligatoire.") @Size(max = 10) String numInventaire,
        @NotBlank(message = "La désignation est obligatoire.") @Size(max = 100) String designation,
        @NotBlank(message = "La marque est obligatoire.") @Size(max = 50) String marque,
        @NotBlank(message = "Le modèle est obligatoire.") @Size(max = 50) String modele,
        @NotNull(message = "La date d'achat est obligatoire.") LocalDate dateAchat,
        @NotNull @DecimalMin(value = "0.00", message = "Le prix d'achat ne peut pas être négatif.") BigDecimal prixAchat,
        @NotNull(message = "La catégorie est obligatoire.") Long categorieId,
        @NotNull(message = "Le responsable est obligatoire.") Long responsableId,
        @Positive(message = "La puissance en chevaux doit être positive.") int puissanceCh,
        @NotNull @DecimalMin(value = "0.0", message = "Le compteur horaire ne peut pas être négatif.") BigDecimal compteurHoraire,
        @Size(max = 15) String immatriculation
) {
}
