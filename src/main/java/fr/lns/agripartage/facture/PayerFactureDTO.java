package fr.lns.agripartage.facture;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PayerFactureDTO(
        @NotNull(message = "La date de paiement est obligatoire.")
        LocalDate datePaiement
) {
}
