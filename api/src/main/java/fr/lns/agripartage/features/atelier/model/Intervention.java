package fr.lns.agripartage.features.atelier.model;

import fr.lns.agripartage.model.enums.TypeIntervention;

import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.bons.model.Salarie;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "interventions")
public class Intervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String numIntervention;

    @Column(nullable = false)
    private LocalDate dateIntervention;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TypeIntervention typeIntervention;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal dureeHeures;

    @Column(nullable = false, length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "materiel_id", nullable = false)
    private Materiel materiel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mecanicien_id", nullable = false)
    private Salarie mecanicien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_origine_id")
    private BonDeTravail bonOrigine;

    @Column(precision = 8, scale = 2)
    private BigDecimal montantFranchise;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id")
    private Facture facture;

    @OneToMany(mappedBy = "intervention", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LignePiece> piecesUtilisees = new ArrayList<>();

    protected Intervention() {
    }

    public Intervention(
            String numIntervention,
            LocalDate dateIntervention,
            TypeIntervention typeIntervention,
            BigDecimal dureeHeures,
            String description,
            Materiel materiel,
            Salarie mecanicien,
            BonDeTravail bonOrigine,
            BigDecimal montantFranchise
    ) {
        if (numIntervention == null || numIntervention.isBlank()) {
            throw new IllegalArgumentException("La référence de la fiche d'atelier est obligatoire.");
        }
        if (dateIntervention == null) {
            throw new IllegalArgumentException("La date de l'intervention est obligatoire.");
        }
        if (typeIntervention == null) {
            throw new IllegalArgumentException("Le type d'intervention est obligatoire.");
        }
        if (dureeHeures == null || dureeHeures.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La durée en heures doit être strictement positive.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire.");
        }
        if (materiel == null || mecanicien == null) {
            throw new IllegalArgumentException("Le matériel et le mécanicien sont obligatoires.");
        }

        if (typeIntervention == TypeIntervention.REPARATION_CASSE) {
            if (bonOrigine == null) {
                throw new IllegalArgumentException("Une réparation après casse doit être rattachée à un bon de travail.");
            }
            if (!bonOrigine.getMateriel().equals(materiel)) {
                throw new IllegalArgumentException("Le bon de travail d'origine ne concerne pas ce matériel.");
            }
            if (montantFranchise != null && montantFranchise.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("La franchise de casse ne peut pas être négative.");
            }
        } else {
            if (bonOrigine != null) {
                throw new IllegalArgumentException("Seule une réparation après casse est rattachée à un bon de travail.");
            }
            if (montantFranchise != null) {
                throw new IllegalArgumentException("Une franchise ne s'applique qu'à une réparation après casse.");
            }
        }

        this.numIntervention = numIntervention.trim().toUpperCase();
        this.dateIntervention = dateIntervention;
        this.typeIntervention = typeIntervention;
        this.dureeHeures = dureeHeures;
        this.description = description.trim();
        this.materiel = materiel;
        this.mecanicien = mecanicien;
        this.bonOrigine = bonOrigine;
        this.montantFranchise = montantFranchise;
        materiel.ajouterIntervention(this);
    }

    public LignePiece ajouterPiece(Piece piece, int quantiteUtilisee) {
        if (piece == null) {
            throw new IllegalArgumentException("La pièce est obligatoire.");
        }
        boolean dejaUtilisee = piecesUtilisees.stream().anyMatch(l -> l.getPiece().equals(piece));
        if (dejaUtilisee) {
            throw new IllegalStateException("Cette pièce est déjà enregistrée sur l'intervention.");
        }
        piece.consommerStock(quantiteUtilisee);
        LignePiece ligne = new LignePiece(this, piece, quantiteUtilisee);
        piecesUtilisees.add(ligne);
        return ligne;
    }

    public BigDecimal coutPieces() {
        return piecesUtilisees.stream()
                .map(LignePiece::sousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public String getNumIntervention() {
        return numIntervention;
    }

    public LocalDate getDateIntervention() {
        return dateIntervention;
    }

    public TypeIntervention getTypeIntervention() {
        return typeIntervention;
    }

    public BigDecimal getDureeHeures() {
        return dureeHeures;
    }

    public String getDescription() {
        return description;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public Salarie getMecanicien() {
        return mecanicien;
    }

    public BonDeTravail getBonOrigine() {
        return bonOrigine;
    }

    public BigDecimal getMontantFranchise() {
        return montantFranchise;
    }

    public Facture getFacture() {
        return facture;
    }

    public void setFactureInternal(Facture facture) {
        this.facture = facture;
    }

    public List<LignePiece> getPiecesUtilisees() {
        return Collections.unmodifiableList(piecesUtilisees);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Intervention that)) return false;
        return Objects.equals(numIntervention, that.numIntervention);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numIntervention);
    }
}
