package fr.lns.agripartage.features.materiel.model;

import fr.lns.agripartage.model.enums.UniteFacturation;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "categories_materiel")
public class CategorieMateriel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String libelleCategorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private UniteFacturation uniteFacturation;

    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TarifAnnuel> tarifs = new ArrayList<>();

    protected CategorieMateriel() {
    }

    public CategorieMateriel(String libelleCategorie, UniteFacturation uniteFacturation) {
        if (libelleCategorie == null || libelleCategorie.isBlank()) {
            throw new IllegalArgumentException("Le libellé de la catégorie est obligatoire.");
        }
        if (uniteFacturation == null) {
            throw new IllegalArgumentException("L'unité de facturation est obligatoire.");
        }
        this.libelleCategorie = libelleCategorie.trim();
        this.uniteFacturation = uniteFacturation;
    }

    public TarifAnnuel definirTarif(int anneeTarif, BigDecimal tarifHt) {
        if (tarifHt == null || tarifHt.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le tarif HT doit être strictement positif.");
        }
        boolean existe = tarifs.stream().anyMatch(t -> t.getAnneeTarif() == anneeTarif);
        if (existe) {
            throw new IllegalStateException("Un tarif existe déjà pour '" + libelleCategorie + "' en " + anneeTarif + ".");
        }
        TarifAnnuel tarif = new TarifAnnuel(this, anneeTarif, tarifHt);
        this.tarifs.add(tarif);
        return tarif;
    }

    public BigDecimal getTarifPourAnnee(int anneeTarif) {
        return tarifs.stream()
                .filter(t -> t.getAnneeTarif() == anneeTarif)
                .map(TarifAnnuel::getTarifHt)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun tarif voté pour '" + libelleCategorie + "' en " + anneeTarif + "."));
    }

    public Long getId() {
        return id;
    }

    public String getLibelleCategorie() {
        return libelleCategorie;
    }

    public UniteFacturation getUniteFacturation() {
        return uniteFacturation;
    }

    public List<TarifAnnuel> getTarifs() {
        return Collections.unmodifiableList(tarifs);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategorieMateriel that)) return false;
        return Objects.equals(libelleCategorie, that.libelleCategorie);
    }

    @Override
    public int hashCode() {
        return Objects.hash(libelleCategorie);
    }
}
