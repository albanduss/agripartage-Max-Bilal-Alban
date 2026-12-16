package fr.lns.agripartage.categorie;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreerCategorieMaterielDTO(
        @NotBlank(message = "Le libellé de la catégorie est obligatoire.")
        @Size(max = 60)
        String libelleCategorie,
        @NotNull(message = "L'unité de facturation est obligatoire.")
        UniteFacturation uniteFacturation
) {
}
