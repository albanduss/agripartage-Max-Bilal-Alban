package fr.lns.agripartage.features.atelier.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(
        name = "lignes_pieces",
        uniqueConstraints = @UniqueConstraint(name = "uk_intervention_piece", columnNames = {"intervention_id", "piece_id"})
)
public class LignePiece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "intervention_id", nullable = false)
    private Intervention intervention;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "piece_id", nullable = false)
    private Piece piece;

    @Column(nullable = false)
    private int quantiteUtilisee;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prixUnitaireApplique;

    protected LignePiece() {
    }

    LignePiece(Intervention intervention, Piece piece, int quantiteUtilisee) {
        if (intervention == null || piece == null) {
            throw new IllegalArgumentException("L'intervention et la pièce sont obligatoires.");
        }
        if (quantiteUtilisee <= 0) {
            throw new IllegalArgumentException("La quantité utilisée doit être strictement positive.");
        }
        this.intervention = intervention;
        this.piece = piece;
        this.quantiteUtilisee = quantiteUtilisee;
        this.prixUnitaireApplique = piece.getPrixUnitairePiece();
    }

    public BigDecimal sousTotal() {
        return prixUnitaireApplique.multiply(BigDecimal.valueOf(quantiteUtilisee)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Intervention getIntervention() {
        return intervention;
    }

    public Piece getPiece() {
        return piece;
    }

    public int getQuantiteUtilisee() {
        return quantiteUtilisee;
    }

    public BigDecimal getPrixUnitaireApplique() {
        return prixUnitaireApplique;
    }
}
