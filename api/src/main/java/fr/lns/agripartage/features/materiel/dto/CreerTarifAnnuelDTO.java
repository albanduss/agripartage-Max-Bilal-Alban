package fr.lns.agripartage.features.materiel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreerTarifAnnuelDTO(
        @Min(value = 2000, message = "L'année doit être >= 2000.")
        @Max(value = 2100, message = "L'année doit être <= 2100.")
        int anneeTarif,
        @NotNull(message = "Le tarif HT est obligatoire.")
        @DecimalMin(value = "0.01", message = "Le tarif HT doit être strictement positif.")
        BigDecimal tarifHt
) {
}
