package fr.lns.agripartage.materiel;

import fr.lns.agripartage.agriculteur.Agriculteur;
import fr.lns.agripartage.categorie.CategorieMateriel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "outils_atteles")
public class OutilAttele extends Materiel {

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal largeurTravail;

    @Column(nullable = false)
    private int puissanceMinCh;

    protected OutilAttele() {
    }

    public OutilAttele(
            String numInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            CategorieMateriel categorie,
            Agriculteur responsable,
            BigDecimal largeurTravail,
            int puissanceMinCh
    ) {
        super(numInventaire, designation, marque, modele, dateAchat, prixAchat, categorie, responsable);
        if (largeurTravail == null || largeurTravail.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La largeur de travail doit être strictement positive.");
        }
        if (puissanceMinCh <= 0) {
            throw new IllegalArgumentException("La puissance minimale du tracteur doit être strictement positive.");
        }
        this.largeurTravail = largeurTravail;
        this.puissanceMinCh = puissanceMinCh;
    }

    @Override
    public String getTypeMateriel() {
        return "OUTIL_ATTELE";
    }

    public BigDecimal getLargeurTravail() {
        return largeurTravail;
    }

    public int getPuissanceMinCh() {
        return puissanceMinCh;
    }
}
