package fr.lns.agripartage.features.materiel.model;

import fr.lns.agripartage.model.enums.EtatMateriel;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.features.reservations.model.Reservation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "materiels")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numInventaire;

    @Column(nullable = false, length = 100)
    private String designation;

    @Column(nullable = false, length = 50)
    private String marque;

    @Column(nullable = false, length = 50)
    private String modele;

    @Column(nullable = false)
    private LocalDate dateAchat;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixAchat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatMateriel etat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private CategorieMateriel categorie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_id", nullable = false)
    private Agriculteur responsable;

    @OneToMany(mappedBy = "materiel")
    private List<Reservation> reservations = new ArrayList<>();

    @OneToMany(mappedBy = "materiel")
    private List<Intervention> interventions = new ArrayList<>();

    protected Materiel() {
    }

    protected Materiel(
            String numInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            CategorieMateriel categorie,
            Agriculteur responsable
    ) {
        if (numInventaire == null || numInventaire.isBlank()) {
            throw new IllegalArgumentException("Le numéro d'inventaire est obligatoire.");
        }
        if (designation == null || designation.isBlank()) {
            throw new IllegalArgumentException("La désignation est obligatoire.");
        }
        if (marque == null || marque.isBlank()) {
            throw new IllegalArgumentException("La marque est obligatoire.");
        }
        if (modele == null || modele.isBlank()) {
            throw new IllegalArgumentException("Le modèle est obligatoire.");
        }
        if (dateAchat == null) {
            throw new IllegalArgumentException("La date d'achat est obligatoire.");
        }
        if (prixAchat == null || prixAchat.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix d'achat ne peut pas être négatif.");
        }
        if (categorie == null) {
            throw new IllegalArgumentException("La catégorie est obligatoire.");
        }
        if (responsable == null) {
            throw new IllegalArgumentException("Le responsable est obligatoire.");
        }
        this.numInventaire = numInventaire.trim().toUpperCase();
        this.designation = designation.trim();
        this.marque = marque.trim();
        this.modele = modele.trim();
        this.dateAchat = dateAchat;
        this.prixAchat = prixAchat;
        this.etat = EtatMateriel.DISPONIBLE;
        this.categorie = categorie;
        this.responsable = responsable;
    }

    public abstract String getTypeMateriel();

    public boolean isDisponible() {
        return etat == EtatMateriel.DISPONIBLE;
    }

    public void changerEtat(EtatMateriel nouvelEtat) {
        if (nouvelEtat == null) {
            throw new IllegalArgumentException("Le nouvel état est obligatoire.");
        }
        if (this.etat == EtatMateriel.REFORME) {
            throw new IllegalStateException("Un matériel réformé ne peut plus changer d'état.");
        }
        this.etat = nouvelEtat;
    }

    public void changerResponsable(Agriculteur nouveauResponsable) {
        if (nouveauResponsable == null) {
            throw new IllegalArgumentException("Le responsable est obligatoire.");
        }
        this.responsable = nouveauResponsable;
    }

    public Long getId() {
        return id;
    }

    public String getNumInventaire() {
        return numInventaire;
    }

    public String getDesignation() {
        return designation;
    }

    public String getMarque() {
        return marque;
    }

    public String getModele() {
        return modele;
    }

    public LocalDate getDateAchat() {
        return dateAchat;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public EtatMateriel getEtat() {
        return etat;
    }

    public CategorieMateriel getCategorie() {
        return categorie;
    }

    public Agriculteur getResponsable() {
        return responsable;
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public void ajouterReservation(Reservation reservation) {
        if (reservation != null && !reservations.contains(reservation)) {
            reservations.add(reservation);
        }
    }

    public List<Intervention> getInterventions() {
        return Collections.unmodifiableList(interventions);
    }

    public void ajouterIntervention(Intervention intervention) {
        if (intervention != null && !interventions.contains(intervention)) {
            interventions.add(intervention);
        }
    }

    public BigDecimal coutEntretien(int annee) {
        return interventions.stream()
                .filter(i -> i.getDateIntervention().getYear() == annee)
                .map(Intervention::coutPieces)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Materiel that)) return false;
        return Objects.equals(numInventaire, that.numInventaire);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numInventaire);
    }
}
