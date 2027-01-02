package fr.lns.agripartage.features.bons.dto;

import fr.lns.agripartage.model.enums.Poste;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreerSalarieDTO(
        @NotBlank(message = "Le matricule est obligatoire.") @Size(max = 10) String matricule,
        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 50) String nomSalarie,
        @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 50) String prenomSalarie,
        @NotNull(message = "La date d'embauche est obligatoire.") LocalDate dateEmbauche,
        @NotNull(message = "Le poste est obligatoire.") Poste poste,
        @NotNull @DecimalMin(value = "0.01", message = "Le taux horaire doit être positif.") BigDecimal tauxHoraire
) {
}
