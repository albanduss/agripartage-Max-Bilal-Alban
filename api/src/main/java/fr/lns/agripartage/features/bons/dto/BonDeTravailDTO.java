package fr.lns.agripartage.features.bons.dto;

import fr.lns.agripartage.features.bons.model.BonDeTravail;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BonDeTravailDTO(
        Long id,
        String numBon,
        LocalDate dateUtilisation,
        Long exploitationId,
        Long auteurId,
        Long materielId,
        Long reservationId,
        BigDecimal quantiteRealisee,
        String commune,
        String observations,
        BigDecimal compteurDepart,
        BigDecimal compteurRetour,
        Long chauffeurId,
        BigDecimal heuresChauffeur,
        BigDecimal montantHT
) {
    public static BonDeTravailDTO fromEntity(BonDeTravail b) {
        return new BonDeTravailDTO(
                b.getId(),
                b.getNumBon(),
                b.getDateUtilisation(),
                b.getExploitation().getId(),
                b.getAuteur().getId(),
                b.getMateriel().getId(),
                b.getReservation() != null ? b.getReservation().getId() : null,
                b.getQuantiteRealisee(),
                b.getCommune(),
                b.getObservations(),
                b.getCompteurDepart(),
                b.getCompteurRetour(),
                b.getChauffeur() != null ? b.getChauffeur().getId() : null,
                b.getHeuresChauffeur(),
                b.montantHT()
        );
    }
}
