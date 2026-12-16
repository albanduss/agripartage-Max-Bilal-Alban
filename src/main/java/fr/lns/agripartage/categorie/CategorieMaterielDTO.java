package fr.lns.agripartage.categorie;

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
