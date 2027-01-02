package fr.lns.agripartage.features.facturation.dto;

import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.model.enums.StatutFacture;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FactureDTO(
        Long id,
        String numFacture,
        String periodeFacture,
        LocalDate dateEmission,
        LocalDate dateEcheance,
        LocalDate datePaiement,
        StatutFacture statut,
        Long exploitationId,
        String exploitationRaisonSociale,
        List<Long> bonDeTravailIds,
        List<Long> interventionFranchiseIds,
        BigDecimal totalHT,
        BigDecimal montantTVA,
        BigDecimal totalTTC
) {
    public static FactureDTO fromEntity(Facture f) {
        return new FactureDTO(
                f.getId(),
                f.getNumFacture(),
                f.getPeriodeFacture(),
                f.getDateEmission(),
                f.getDateEcheance(),
                f.getDatePaiement(),
                f.getStatut(),
                f.getExploitation().getId(),
                f.getExploitation().getRaisonSociale(),
                f.getBons().stream().map(b -> b.getId()).toList(),
                f.getFranchises().stream().map(i -> i.getId()).toList(),
                f.totalHT(),
                f.montantTVA(),
                f.totalTTC()
        );
    }
}
