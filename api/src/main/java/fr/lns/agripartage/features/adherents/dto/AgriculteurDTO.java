package fr.lns.agripartage.features.adherents.dto;

import fr.lns.agripartage.features.adherents.model.Agriculteur;

public record AgriculteurDTO(
        Long id,
        String nom,
        String prenom,
        String telephoneMobile,
        String email,
        Long exploitationId
) {
    public static AgriculteurDTO fromEntity(Agriculteur a) {
        return new AgriculteurDTO(
                a.getId(),
                a.getNom(),
                a.getPrenom(),
                a.getTelephoneMobile(),
                a.getEmail(),
                a.getExploitation() != null ? a.getExploitation().getId() : null
        );
    }
}
