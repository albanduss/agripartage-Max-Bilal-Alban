package fr.lns.agripartage.features.reservations.model;

import fr.lns.agripartage.model.enums.StatutReservation;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.features.materiel.model.Materiel;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numReservation;

    @Column(nullable = false)
    private LocalDateTime dateDemande;

    @Column(nullable = false)
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutReservation statutReservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "materiel_id", nullable = false)
    private Materiel materiel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exploitation_id", nullable = false)
    private Exploitation exploitation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demandeur_id", nullable = false)
    private Agriculteur demandeur;

    @OneToMany(mappedBy = "reservation")
    private List<BonDeTravail> bons = new ArrayList<>();

    protected Reservation() {
    }

    public Reservation(
            String numReservation,
            LocalDateTime dateDemande,
            LocalDateTime dateDebut,
            LocalDateTime dateFin,
            Materiel materiel,
            Agriculteur demandeur
    ) {
        if (numReservation == null || numReservation.isBlank()) {
            throw new IllegalArgumentException("La référence de réservation est obligatoire.");
        }
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être strictement postérieure à date_debut.");
        }
        if (materiel == null) {
            throw new IllegalArgumentException("Le matériel est obligatoire.");
        }
        if (demandeur == null || demandeur.getExploitation() == null) {
            throw new IllegalArgumentException("Le demandeur et son exploitation sont obligatoires.");
        }
        this.numReservation = numReservation.trim().toUpperCase();
        this.dateDemande = dateDemande != null ? dateDemande : LocalDateTime.now();
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statutReservation = StatutReservation.DEMANDEE;
        this.materiel = materiel;
        this.demandeur = demandeur;
        this.exploitation = demandeur.getExploitation();
        materiel.ajouterReservation(this);
    }

    public boolean chevauche(Reservation autre) {
        if (autre == null || !Objects.equals(this.materiel, autre.materiel)) {
            return false;
        }
        return this.dateDebut.isBefore(autre.dateFin) && autre.dateDebut.isBefore(this.dateFin);
    }

    public void confirmer() {
        confirmer(this.materiel.getReservations());
    }

    public void confirmer(Collection<Reservation> reservationsDuMateriel) {
        if (this.statutReservation != StatutReservation.DEMANDEE) {
            throw new IllegalStateException("Seule une réservation au statut DEMANDEE peut être confirmée.");
        }
        if (!this.materiel.isDisponible()) {
            throw new IllegalStateException("Impossible de confirmer : le matériel n'est pas disponible.");
        }
        boolean conflit = reservationsDuMateriel.stream()
                .filter(autre -> autre != this && (this.id == null || !this.id.equals(autre.getId())))
                .filter(autre -> autre.getStatutReservation() == StatutReservation.CONFIRMEE)
                .anyMatch(this::chevauche);
        if (conflit) {
            throw new IllegalStateException("Chevauchement détecté avec une réservation déjà confirmée.");
        }
        this.statutReservation = StatutReservation.CONFIRMEE;
    }

    public void annuler() {
        if (this.statutReservation == StatutReservation.ANNULEE) {
            throw new IllegalStateException("Cette réservation est déjà annulée.");
        }
        if (!this.bons.isEmpty()) {
            throw new IllegalStateException("Impossible d'annuler une réservation ayant déjà donné lieu à un bon de travail.");
        }
        this.statutReservation = StatutReservation.ANNULEE;
    }

    public List<BonDeTravail> getBons() {
        return Collections.unmodifiableList(bons);
    }

    public void ajouterBonDeTravail(BonDeTravail bon) {
        if (bon != null && !bons.contains(bon)) {
            bons.add(bon);
        }
    }

    public Long getId() {
        return id;
    }

    public String getNumReservation() {
        return numReservation;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public StatutReservation getStatutReservation() {
        return statutReservation;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public Exploitation getExploitation() {
        return exploitation;
    }

    public Agriculteur getDemandeur() {
        return demandeur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation that)) return false;
        return Objects.equals(numReservation, that.numReservation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numReservation);
    }
}
