package fr.lns.agripartage.features.facturation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

public record CreerFactureDTO(
        @NotBlank(message = "Le numéro de facture est obligatoire.")
        @Pattern(regexp = "\\d{4}-\\d{4}", message = "Le numéro doit respecter le format AAAA-NNNN.")
        String numFacture,
        @NotBlank(message = "La période est obligatoire.")
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "La période doit respecter le format AAAA-MM.")
        String periodeFacture,
        @NotNull(message = "La date d'émission est obligatoire.") LocalDate dateEmission,
        @NotNull(message = "L'exploitation est obligatoire.") Long exploitationId,
        List<Long> bonDeTravailIds,
        List<Long> interventionFranchiseIds
) {
}
