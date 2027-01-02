package fr.lns.agripartage.features.materiel.dto;

import fr.lns.agripartage.model.enums.EtatMateriel;

import jakarta.validation.constraints.NotNull;

public record ChangerEtatMaterielDTO(
        @NotNull(message = "Le nouvel état du matériel est obligatoire.")
        EtatMateriel etat
) {
}
