package fr.lns.agripartage.features.materiel.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(
        name = "tarifs_annuels",
        uniqueConstraints = @UniqueConstraint(name = "uk_tarif_categorie_annee", columnNames = {"categorie_id", "annee_tarif"})
)
public class TarifAnnuel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "annee_tarif", nullable = false)
    private int anneeTarif;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal tarifHt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private CategorieMateriel categorie;

    protected TarifAnnuel() {
    }

    TarifAnnuel(CategorieMateriel categorie, int anneeTarif, BigDecimal tarifHt) {
        if (categorie == null) {
            throw new IllegalArgumentException("La catégorie est obligatoire.");
        }
        if (anneeTarif < 2000 || anneeTarif > 2100) {
            throw new IllegalArgumentException("L'année du tarif doit contenir 4 chiffres valides.");
        }
        if (tarifHt == null || tarifHt.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le tarif HT doit être strictement positif.");
        }
        this.categorie = categorie;
        this.anneeTarif = anneeTarif;
        this.tarifHt = tarifHt;
    }

    public Long getId() {
        return id;
    }

    public int getAnneeTarif() {
        return anneeTarif;
    }

    public BigDecimal getTarifHt() {
        return tarifHt;
    }

    public CategorieMateriel getCategorie() {
        return categorie;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TarifAnnuel that)) return false;
        return anneeTarif == that.anneeTarif && Objects.equals(categorie, that.categorie);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categorie, anneeTarif);
    }
}
