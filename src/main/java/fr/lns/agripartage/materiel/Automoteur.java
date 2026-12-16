package fr.lns.agripartage.materiel;

import fr.lns.agripartage.agriculteur.Agriculteur;
import fr.lns.agripartage.categorie.CategorieMateriel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "automoteurs")
public class Automoteur extends Materiel {

    @Column(nullable = false)
    private int puissanceCh;

    @Column(nullable = false, precision = 8, scale = 1)
    private BigDecimal compteurHoraire;

    @Column(unique = true, length = 15)
    private String immatriculation;

    protected Automoteur() {
    }

    public Automoteur(
            String numInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            CategorieMateriel categorie,
            Agriculteur responsable,
            int puissanceCh,
            BigDecimal compteurHoraire,
            String immatriculation
    ) {
        super(numInventaire, designation, marque, modele, dateAchat, prixAchat, categorie, responsable);
        if (puissanceCh <= 0) {
            throw new IllegalArgumentException("La puissance en chevaux doit être strictement positive.");
        }
        if (compteurHoraire == null || compteurHoraire.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le compteur horaire ne peut pas être négatif.");
        }
        this.puissanceCh = puissanceCh;
        this.compteurHoraire = compteurHoraire;
        this.immatriculation = (immatriculation != null && !immatriculation.isBlank())
                ? immatriculation.trim().toUpperCase()
                : null;
    }

    @Override
    public String getTypeMateriel() {
        return "AUTOMOTEUR";
    }

    public void mettreAJourCompteur(BigDecimal nouveauCompteur) {
        if (nouveauCompteur == null || nouveauCompteur.compareTo(this.compteurHoraire) < 0) {
            throw new IllegalArgumentException("Le nouveau compteur doit être supérieur ou égal au compteur actuel.");
        }
        this.compteurHoraire = nouveauCompteur;
    }

    public int getPuissanceCh() {
        return puissanceCh;
    }

    public BigDecimal getCompteurHoraire() {
        return compteurHoraire;
    }

    public String getImmatriculation() {
        return immatriculation;
    }
}
