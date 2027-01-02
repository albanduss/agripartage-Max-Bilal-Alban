package fr.lns.agripartage.features.atelier.dto;

import fr.lns.agripartage.model.enums.TypeIntervention;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreerInterventionDTO(
        @NotBlank(message = "La référence de la fiche est obligatoire.") @Size(max = 15) String numIntervention,
        @NotNull(message = "La date d'intervention est obligatoire.") LocalDate dateIntervention,
        @NotNull(message = "Le type d'intervention est obligatoire.") TypeIntervention typeIntervention,
        @NotNull @DecimalMin(value = "0.01", message = "La durée doit être positive.") BigDecimal dureeHeures,
        @NotBlank(message = "La description est obligatoire.") @Size(max = 500) String description,
        @NotNull(message = "Le matériel est obligatoire.") Long materielId,
        @NotNull(message = "Le mécanicien est obligatoire.") Long mecanicienId,
        Long bonOrigineId,
        @DecimalMin(value = "0.00", message = "La franchise ne peut pas être négative.") BigDecimal montantFranchise
) {
}
