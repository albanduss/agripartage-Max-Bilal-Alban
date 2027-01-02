package fr.lns.agripartage.features.atelier.dto;

import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.model.enums.TypeIntervention;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InterventionDTO(
        Long id,
        String numIntervention,
        LocalDate dateIntervention,
        TypeIntervention typeIntervention,
        BigDecimal dureeHeures,
        String description,
        Long materielId,
        Long mecanicienId,
        Long bonOrigineId,
        BigDecimal montantFranchise,
        BigDecimal coutPieces,
        List<LignePieceDTO> piecesUtilisees
) {
    public static InterventionDTO fromEntity(Intervention i) {
        return new InterventionDTO(
                i.getId(),
                i.getNumIntervention(),
                i.getDateIntervention(),
                i.getTypeIntervention(),
                i.getDureeHeures(),
                i.getDescription(),
                i.getMateriel().getId(),
                i.getMecanicien().getId(),
                i.getBonOrigine() != null ? i.getBonOrigine().getId() : null,
                i.getMontantFranchise(),
                i.coutPieces(),
                i.getPiecesUtilisees().stream().map(LignePieceDTO::fromEntity).toList()
        );
    }
}
