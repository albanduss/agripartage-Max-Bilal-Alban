package fr.lns.agripartage.features.dashboard.dto;

import fr.lns.agripartage.features.atelier.dto.PieceDTO;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDTO(
        long nbExploitations,
        long nbAgriculteurs,
        long nbSalaries,
        long nbMaterielsTotal,
        long nbMaterielsDisponibles,
        long nbMaterielsEnPanne,
        long nbMaterielsEnRevision,
        long nbMaterielsReformes,
        long nbReservationsDemandees,
        long nbReservationsConfirmees,
        long nbBonsTravailTotal,
        long nbBonsNonFactures,
        long nbFacturesEmises,
        long nbFacturesPayees,
        long nbFacturesEnRetard,
        BigDecimal montantTotalFactureTTC,
        BigDecimal montantImpayeTTC,
        int seuilStockBas,
        List<PieceDTO> piecesStockBas
) {
}
