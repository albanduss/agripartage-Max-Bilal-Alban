package fr.lns.agripartage.features.reservations.dto;

import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.model.enums.StatutReservation;

import java.time.LocalDateTime;

public record ReservationDTO(
        Long id,
        String numReservation,
        LocalDateTime dateDemande,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        StatutReservation statutReservation,
        Long materielId,
        String numInventaire,
        Long exploitationId,
        Long demandeurId
) {
    public static ReservationDTO fromEntity(Reservation r) {
        return new ReservationDTO(
                r.getId(),
                r.getNumReservation(),
                r.getDateDemande(),
                r.getDateDebut(),
                r.getDateFin(),
                r.getStatutReservation(),
                r.getMateriel().getId(),
                r.getMateriel().getNumInventaire(),
                r.getExploitation().getId(),
                r.getDemandeur().getId()
        );
    }
}
