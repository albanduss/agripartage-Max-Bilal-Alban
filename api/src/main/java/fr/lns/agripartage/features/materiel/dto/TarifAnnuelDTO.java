package fr.lns.agripartage.features.materiel.dto;

import fr.lns.agripartage.features.materiel.model.TarifAnnuel;

import java.math.BigDecimal;

public record TarifAnnuelDTO(
        Long id,
        int anneeTarif,
        BigDecimal tarifHt
) {
    public static TarifAnnuelDTO fromEntity(TarifAnnuel t) {
        return new TarifAnnuelDTO(t.getId(), t.getAnneeTarif(), t.getTarifHt());
    }
}
