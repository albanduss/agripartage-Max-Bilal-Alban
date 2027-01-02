package fr.lns.agripartage.features.materiel.dto;

import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import fr.lns.agripartage.model.enums.EtatMateriel;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaterielDTO(
        Long id,
        String typeMateriel,
        String numInventaire,
        String designation,
        String marque,
        String modele,
        LocalDate dateAchat,
        BigDecimal prixAchat,
        EtatMateriel etat,
        Long categorieId,
        String libelleCategorie,
        Long responsableId,
        Integer puissanceCh,
        BigDecimal compteurHoraire,
        String immatriculation,
        BigDecimal largeurTravail,
        Integer puissanceMinCh
) {
    public static MaterielDTO fromEntity(Materiel m) {
        Integer puissanceCh = null;
        BigDecimal compteurHoraire = null;
        String immatriculation = null;
        BigDecimal largeurTravail = null;
        Integer puissanceMinCh = null;

        if (m instanceof Automoteur auto) {
            puissanceCh = auto.getPuissanceCh();
            compteurHoraire = auto.getCompteurHoraire();
            immatriculation = auto.getImmatriculation();
        } else if (m instanceof OutilAttele outil) {
            largeurTravail = outil.getLargeurTravail();
            puissanceMinCh = outil.getPuissanceMinCh();
        }

        return new MaterielDTO(
                m.getId(),
                m.getTypeMateriel(),
                m.getNumInventaire(),
                m.getDesignation(),
                m.getMarque(),
                m.getModele(),
                m.getDateAchat(),
                m.getPrixAchat(),
                m.getEtat(),
                m.getCategorie().getId(),
                m.getCategorie().getLibelleCategorie(),
                m.getResponsable().getId(),
                puissanceCh,
                compteurHoraire,
                immatriculation,
                largeurTravail,
                puissanceMinCh
        );
    }
}
