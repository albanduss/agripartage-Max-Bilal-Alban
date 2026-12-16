package fr.lns.agripartage.agriculteur;

import fr.lns.agripartage.exploitation.Exploitation;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "agriculteurs")
public class Agriculteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(nullable = false, length = 15)
    private String telephoneMobile;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exploitation_id", nullable = false)
    private Exploitation exploitation;

    protected Agriculteur() {
    }

    public Agriculteur(String nom, String prenom, String telephoneMobile, String email) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }
        if (telephoneMobile == null || telephoneMobile.isBlank()) {
            throw new IllegalArgumentException("Le téléphone mobile est obligatoire.");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("L'adresse email est invalide.");
        }
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.telephoneMobile = telephoneMobile.trim();
        this.email = email.trim().toLowerCase();
    }

    public Agriculteur(String nom, String prenom, String telephoneMobile, String email, Exploitation exploitation) {
        this(nom, prenom, telephoneMobile, email);
        if (exploitation == null) {
            throw new IllegalArgumentException("L'exploitation est obligatoire.");
        }
        exploitation.ajouterMembre(this);
    }

    public void setExploitationInternal(Exploitation exploitation) {
        this.exploitation = exploitation;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getTelephoneMobile() {
        return telephoneMobile;
    }

    public String getEmail() {
        return email;
    }

    public Exploitation getExploitation() {
        return exploitation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agriculteur that)) return false;
        return Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
