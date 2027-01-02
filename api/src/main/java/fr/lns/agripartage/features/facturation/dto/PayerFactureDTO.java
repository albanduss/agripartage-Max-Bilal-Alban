package fr.lns.agripartage.features.facturation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PayerFactureDTO(
        @NotNull(message = "La date de paiement est obligatoire.")
        LocalDate datePaiement
) {
}
