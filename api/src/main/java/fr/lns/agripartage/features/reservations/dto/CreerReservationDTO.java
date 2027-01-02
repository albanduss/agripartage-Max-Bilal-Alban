package fr.lns.agripartage.features.reservations.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreerReservationDTO(
        @NotBlank(message = "La référence de réservation est obligatoire.") @Size(max = 10) String numReservation,
        @NotNull(message = "La date de début est obligatoire.") LocalDateTime dateDebut,
        @NotNull(message = "La date de fin est obligatoire.") LocalDateTime dateFin,
        @NotNull(message = "Le matériel est obligatoire.") Long materielId,
        @NotNull(message = "Le demandeur est obligatoire.") Long demandeurId
) {
}
