package fr.lns.agripartage.salarie;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalarieDTO(
        Long id,
        String matricule,
        String nomSalarie,
        String prenomSalarie,
        LocalDate dateEmbauche,
        Poste poste,
        BigDecimal tauxHoraire
) {
    public static SalarieDTO fromEntity(Salarie s) {
        return new SalarieDTO(
                s.getId(),
                s.getMatricule(),
                s.getNomSalarie(),
                s.getPrenomSalarie(),
                s.getDateEmbauche(),
                s.getPoste(),
                s.getTauxHoraire()
        );
    }
}
