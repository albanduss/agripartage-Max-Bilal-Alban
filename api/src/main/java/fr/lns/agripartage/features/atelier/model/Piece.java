package fr.lns.agripartage.features.atelier.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "pieces")
public class Piece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String referenceFournisseur;

    @Column(nullable = false, length = 100)
    private String libellePiece;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prixUnitairePiece;

    @Column(nullable = false)
    private int quantiteStock;

    protected Piece() {
    }

    public Piece(String referenceFournisseur, String libellePiece, BigDecimal prixUnitairePiece, int quantiteStock) {
        if (referenceFournisseur == null || referenceFournisseur.isBlank()) {
            throw new IllegalArgumentException("La référence fournisseur est obligatoire.");
        }
        if (libellePiece == null || libellePiece.isBlank()) {
            throw new IllegalArgumentException("Le libellé de la pièce est obligatoire.");
        }
        if (prixUnitairePiece == null || prixUnitairePiece.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif.");
        }
        if (quantiteStock < 0) {
            throw new IllegalArgumentException("La quantité en stock ne peut pas être négative.");
        }
        this.referenceFournisseur = referenceFournisseur.trim().toUpperCase();
        this.libellePiece = libellePiece.trim();
        this.prixUnitairePiece = prixUnitairePiece;
        this.quantiteStock = quantiteStock;
    }

    public void reapprovisionner(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité de réapprovisionnement doit être strictement positive.");
        }
        this.quantiteStock += quantite;
    }

    public void consommerStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité consommée doit être strictement positive.");
        }
        if (quantite > this.quantiteStock) {
            throw new IllegalStateException("Stock insuffisant pour la pièce '" + referenceFournisseur
                    + "' (disponible : " + quantiteStock + ", demandé : " + quantite + ").");
        }
        this.quantiteStock -= quantite;
    }

    public Long getId() {
        return id;
    }

    public String getReferenceFournisseur() {
        return referenceFournisseur;
    }

    public String getLibellePiece() {
        return libellePiece;
    }

    public BigDecimal getPrixUnitairePiece() {
        return prixUnitairePiece;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece that)) return false;
        return Objects.equals(referenceFournisseur, that.referenceFournisseur);
    }

    @Override
    public int hashCode() {
        return Objects.hash(referenceFournisseur);
    }
}
