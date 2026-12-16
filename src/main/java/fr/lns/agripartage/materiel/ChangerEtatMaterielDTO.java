package fr.lns.agripartage.materiel;

import jakarta.validation.constraints.NotNull;

public record ChangerEtatMaterielDTO(
        @NotNull(message = "Le nouvel état du matériel est obligatoire.")
        EtatMateriel etat
) {
}
