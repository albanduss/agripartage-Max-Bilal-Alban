package fr.lns.agripartage.features.materiel.dto;

import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.model.enums.UniteFacturation;

import java.util.List;

public record CategorieMaterielDTO(
        Long id,
        String libelleCategorie,
        UniteFacturation uniteFacturation,
        List<TarifAnnuelDTO> tarifs
) {
    public static CategorieMaterielDTO fromEntity(CategorieMateriel c) {
        return new CategorieMaterielDTO(
                c.getId(),
                c.getLibelleCategorie(),
                c.getUniteFacturation(),
                c.getTarifs().stream().map(TarifAnnuelDTO::fromEntity).toList()
        );
    }
}
