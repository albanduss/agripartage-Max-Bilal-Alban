package fr.lns.agripartage.features.bons.model;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.model.enums.StatutReservation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "bons_de_travail")
public class BonDeTravail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numBon;

    @Column(nullable = false)
    private LocalDate dateUtilisation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exploitation_id", nullable = false)
    private Exploitation exploitation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Agriculteur auteur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "materiel_id", nullable = false)
    private Materiel materiel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal quantiteRealisee;

    @Column(nullable = false, length = 100)
    private String commune;

    @Column(length = 500)
    private String observations;

    @Column(precision = 8, scale = 1)
    private BigDecimal compteurDepart;

    @Column(precision = 8, scale = 1)
    private BigDecimal compteurRetour;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chauffeur_id")
    private Salarie chauffeur;

    @Column(precision = 5, scale = 2)
    private BigDecimal heuresChauffeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id")
    private Facture facture;

    protected BonDeTravail() {
    }

    public BonDeTravail(
            String numBon,
            LocalDate dateUtilisation,
            Exploitation exploitation,
            Agriculteur auteur,
            Materiel materiel,
            Reservation reservation,
            BigDecimal quantiteRealisee,
            String commune,
            String observations,
            BigDecimal compteurDepart,
            BigDecimal compteurRetour,
            Salarie chauffeur,
            BigDecimal heuresChauffeur
    ) {
        if (numBon == null || numBon.isBlank()) {
            throw new IllegalArgumentException("Le numéro du bon de travail est obligatoire.");
        }
        if (dateUtilisation == null) {
            throw new IllegalArgumentException("La date d'utilisation est obligatoire.");
        }
        if (exploitation == null || auteur == null || materiel == null) {
            throw new IllegalArgumentException("Exploitation, auteur et matériel sont obligatoires.");
        }
        if (!exploitation.equals(auteur.getExploitation())) {
            throw new IllegalArgumentException("L'auteur doit appartenir à l'exploitation du bon.");
        }
        if (quantiteRealisee == null || quantiteRealisee.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La quantité réalisée doit être strictement positive.");
        }
        if (commune == null || commune.isBlank()) {
            throw new IllegalArgumentException("La commune est obligatoire.");
        }

        if (materiel instanceof Automoteur) {
            if (compteurDepart == null || compteurRetour == null) {
                throw new IllegalArgumentException("Les compteurs départ et retour sont obligatoires pour un automoteur.");
            }
            if (compteurDepart.compareTo(BigDecimal.ZERO) < 0 || compteurRetour.compareTo(compteurDepart) < 0) {
                throw new IllegalArgumentException("Le compteur de retour doit être supérieur ou égal au compteur de départ.");
            }
        } else if (compteurDepart != null || compteurRetour != null) {
            throw new IllegalArgumentException("Un outil attelé ne possède pas de compteur horaire.");
        }

        if (chauffeur != null) {
            if (heuresChauffeur == null || heuresChauffeur.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Les heures du chauffeur doivent être strictement positives.");
            }
        } else if (heuresChauffeur != null) {
            throw new IllegalArgumentException("Impossible de saisir des heures chauffeur sans salarié chauffeur.");
        }

        if (reservation != null) {
            if (reservation.getStatutReservation() == StatutReservation.ANNULEE) {
                throw new IllegalStateException("Impossible de rattacher un bon à une réservation annulée.");
            }
            if (!reservation.getMateriel().equals(materiel) || !reservation.getExploitation().equals(exploitation)) {
                throw new IllegalArgumentException("La réservation ne correspond pas au matériel ou à l'exploitation du bon.");
            }
        }

        this.numBon = numBon.trim().toUpperCase();
        this.dateUtilisation = dateUtilisation;
        this.exploitation = exploitation;
        this.auteur = auteur;
        this.materiel = materiel;
        this.reservation = reservation;
        this.quantiteRealisee = quantiteRealisee;
        this.commune = commune.trim();
        this.observations = observations != null ? observations.trim() : null;
        this.compteurDepart = compteurDepart;
        this.compteurRetour = compteurRetour;
        this.chauffeur = chauffeur;
        this.heuresChauffeur = heuresChauffeur;

        if (reservation != null) {
            reservation.ajouterBonDeTravail(this);
        }
    }

    public BigDecimal montantMaterielHT() {
        BigDecimal tarifAnnee = materiel.getCategorie().getTarifPourAnnee(dateUtilisation.getYear());
        return quantiteRealisee.multiply(tarifAnnee).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal montantChauffeurHT() {
        if (chauffeur == null || heuresChauffeur == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return heuresChauffeur.multiply(chauffeur.getTauxHoraire()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal montantHT() {
        return montantMaterielHT().add(montantChauffeurHT()).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public String getNumBon() {
        return numBon;
    }

    public LocalDate getDateUtilisation() {
        return dateUtilisation;
    }

    public Exploitation getExploitation() {
        return exploitation;
    }

    public Agriculteur getAuteur() {
        return auteur;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public BigDecimal getQuantiteRealisee() {
        return quantiteRealisee;
    }

    public String getCommune() {
        return commune;
    }

    public String getObservations() {
        return observations;
    }

    public BigDecimal getCompteurDepart() {
        return compteurDepart;
    }

    public BigDecimal getCompteurRetour() {
        return compteurRetour;
    }

    public Salarie getChauffeur() {
        return chauffeur;
    }

    public BigDecimal getHeuresChauffeur() {
        return heuresChauffeur;
    }

    public Facture getFacture() {
        return facture;
    }

    public void setFactureInternal(Facture facture) {
        this.facture = facture;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BonDeTravail that)) return false;
        return Objects.equals(numBon, that.numBon);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numBon);
    }
}
