package fr.lns.agripartage.features.bons.model;

import fr.lns.agripartage.model.enums.Poste;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "salaries")
public class Salarie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String matricule;

    @Column(nullable = false, length = 50)
    private String nomSalarie;

    @Column(nullable = false, length = 50)
    private String prenomSalarie;

    @Column(nullable = false)
    private LocalDate dateEmbauche;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Poste poste;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal tauxHoraire;

    protected Salarie() {
    }

    public Salarie(
            String matricule,
            String nomSalarie,
            String prenomSalarie,
            LocalDate dateEmbauche,
            Poste poste,
            BigDecimal tauxHoraire
    ) {
        if (matricule == null || matricule.isBlank()) {
            throw new IllegalArgumentException("Le matricule est obligatoire.");
        }
        if (nomSalarie == null || nomSalarie.isBlank()) {
            throw new IllegalArgumentException("Le nom du salarié est obligatoire.");
        }
        if (prenomSalarie == null || prenomSalarie.isBlank()) {
            throw new IllegalArgumentException("Le prénom du salarié est obligatoire.");
        }
        if (dateEmbauche == null) {
            throw new IllegalArgumentException("La date d'embauche est obligatoire.");
        }
        if (poste == null) {
            throw new IllegalArgumentException("Le poste est obligatoire.");
        }
        if (tauxHoraire == null || tauxHoraire.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le taux horaire doit être strictement positif.");
        }
        this.matricule = matricule.trim().toUpperCase();
        this.nomSalarie = nomSalarie.trim();
        this.prenomSalarie = prenomSalarie.trim();
        this.dateEmbauche = dateEmbauche;
        this.poste = poste;
        this.tauxHoraire = tauxHoraire;
    }

    public Long getId() {
        return id;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNomSalarie() {
        return nomSalarie;
    }

    public String getPrenomSalarie() {
        return prenomSalarie;
    }

    public LocalDate getDateEmbauche() {
        return dateEmbauche;
    }

    public Poste getPoste() {
        return poste;
    }

    public BigDecimal getTauxHoraire() {
        return tauxHoraire;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Salarie that)) return false;
        return Objects.equals(matricule, that.matricule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricule);
    }
}
