package fr.lns.agripartage.features.bons.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreerBonDeTravailDTO(
        @NotBlank(message = "Le numéro du bon est obligatoire.") @Size(max = 10) String numBon,
        @NotNull(message = "La date d'utilisation est obligatoire.") LocalDate dateUtilisation,
        @NotNull(message = "L'exploitation est obligatoire.") Long exploitationId,
        @NotNull(message = "L'auteur est obligatoire.") Long auteurId,
        @NotNull(message = "Le matériel est obligatoire.") Long materielId,
        Long reservationId,
        @NotNull @DecimalMin(value = "0.01", message = "La quantité réalisée doit être positive.") BigDecimal quantiteRealisee,
        @NotBlank(message = "La commune est obligatoire.") @Size(max = 100) String commune,
        @Size(max = 500) String observations,
        BigDecimal compteurDepart,
        BigDecimal compteurRetour,
        Long chauffeurId,
        BigDecimal heuresChauffeur
) {
}
