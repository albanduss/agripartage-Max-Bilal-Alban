package fr.lns.agripartage.features.facturation.model;

import fr.lns.agripartage.model.enums.StatutFacture;

import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.model.enums.TypeIntervention;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "factures")
public class Facture {

    private static final BigDecimal TAUX_TVA = new BigDecimal("0.20");
    private static final BigDecimal COEFF_TTC = new BigDecimal("1.20");
    private static final String FORMAT_NUMERO_REGEX = "\\d{4}-\\d{4}";
    private static final String FORMAT_PERIODE_REGEX = "\\d{4}-(0[1-9]|1[0-2])";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 9)
    private String numFacture;

    @Column(nullable = false)
    private LocalDate dateEmission;

    @Column(nullable = false, length = 7)
    private String periodeFacture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatutFacture statut;

    private LocalDate datePaiement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exploitation_id", nullable = false)
    private Exploitation exploitation;

    @OneToMany(mappedBy = "facture")
    private List<BonDeTravail> bons = new ArrayList<>();

    @OneToMany(mappedBy = "facture")
    private List<Intervention> franchises = new ArrayList<>();

    protected Facture() {
    }

    public Facture(String numFacture, Exploitation exploitation, YearMonth periode, LocalDate dateEmission) {
        this(numFacture, periode != null ? periode.toString() : null, dateEmission, exploitation);
    }

    public Facture(String numFacture, String periodeFacture, LocalDate dateEmission, Exploitation exploitation) {
        if (numFacture == null || !numFacture.matches(FORMAT_NUMERO_REGEX)) {
            throw new IllegalArgumentException("Le numéro de facture doit respecter le format AAAA-NNNN.");
        }
        if (periodeFacture == null || !periodeFacture.matches(FORMAT_PERIODE_REGEX)) {
            throw new IllegalArgumentException("La période de facturation doit respecter le format AAAA-MM.");
        }
        if (dateEmission == null) {
            throw new IllegalArgumentException("La date d'émission est obligatoire.");
        }
        if (exploitation == null) {
            throw new IllegalArgumentException("L'exploitation destinataire est obligatoire.");
        }
        this.numFacture = numFacture;
        this.periodeFacture = periodeFacture;
        this.dateEmission = dateEmission;
        this.statut = StatutFacture.EMISE;
        this.exploitation = exploitation;
    }

    public YearMonth getPeriodeYearMonth() {
        return YearMonth.parse(periodeFacture);
    }

    public LocalDate getDateEcheance() {
        return dateEmission.plusDays(30);
    }

    public void ajouterBon(BonDeTravail bon) {
        if (bon == null) {
            throw new IllegalArgumentException("Le bon de travail est obligatoire.");
        }
        if (bon.getFacture() != null && !bon.getFacture().equals(this)) {
            throw new IllegalStateException("Ce bon de travail est déjà facturé sur la facture " + bon.getFacture().getNumFacture() + ".");
        }
        if (!this.exploitation.equals(bon.getExploitation())) {
            throw new IllegalArgumentException("Ce bon appartient à une autre exploitation.");
        }
        YearMonth periode = getPeriodeYearMonth();
        if (bon.getDateUtilisation().getYear() != periode.getYear()
                || bon.getDateUtilisation().getMonthValue() != periode.getMonthValue()) {
            throw new IllegalArgumentException("Ce bon appartient à un autre mois que la facture.");
        }
        if (!bons.contains(bon)) {
            bons.add(bon);
            bon.setFactureInternal(this);
        }
    }

    public void ajouterFranchise(Intervention intervention) {
        if (intervention == null) {
            throw new IllegalArgumentException("L'intervention est obligatoire.");
        }
        if (intervention.getTypeIntervention() != TypeIntervention.REPARATION_CASSE) {
            throw new IllegalArgumentException("Seule une réparation après casse peut générer une franchise.");
        }
        if (intervention.getMontantFranchise() == null || intervention.getMontantFranchise().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cette intervention ne comporte aucune franchise à facturer.");
        }
        if (intervention.getFacture() != null && !intervention.getFacture().equals(this)) {
            throw new IllegalStateException("Cette franchise est déjà facturée.");
        }
        BonDeTravail bonOrigine = intervention.getBonOrigine();
        if (bonOrigine == null || !this.exploitation.equals(bonOrigine.getExploitation())) {
            throw new IllegalArgumentException("Cette casse concerne une autre exploitation.");
        }
        YearMonth periode = getPeriodeYearMonth();
        boolean memeMoisBon = bonOrigine.getDateUtilisation().getYear() == periode.getYear()
                && bonOrigine.getDateUtilisation().getMonthValue() == periode.getMonthValue();
        boolean memeMoisIntervention = intervention.getDateIntervention().getYear() == periode.getYear()
                && intervention.getDateIntervention().getMonthValue() == periode.getMonthValue();
        if (!memeMoisBon && !memeMoisIntervention) {
            throw new IllegalArgumentException("Cette franchise correspond à un autre mois.");
        }
        if (!franchises.contains(intervention)) {
            franchises.add(intervention);
            intervention.setFactureInternal(this);
        }
    }

    public BigDecimal totalHT() {
        BigDecimal sommeBons = bons.stream()
                .map(BonDeTravail::montantHT)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sommeFranchises = franchises.stream()
                .map(Intervention::getMontantFranchise)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sommeBons.add(sommeFranchises).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal montantTVA() {
        return totalHT().multiply(TAUX_TVA).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal totalTTC() {
        return totalHT().multiply(COEFF_TTC).setScale(2, RoundingMode.HALF_UP);
    }

    public void marquerPayee(LocalDate datePaiement) {
        if (this.statut == StatutFacture.PAYEE) {
            throw new IllegalStateException("Cette facture est déjà payée.");
        }
        if (datePaiement == null || datePaiement.isBefore(this.dateEmission)) {
            throw new IllegalArgumentException("La date de paiement doit être postérieure ou égale à l'émission.");
        }
        this.datePaiement = datePaiement;
        this.statut = StatutFacture.PAYEE;
    }

    public void marquerEnRetard() {
        if (this.statut == StatutFacture.PAYEE) {
            throw new IllegalStateException("Une facture payée ne peut pas passer en retard.");
        }
        this.statut = StatutFacture.EN_RETARD;
    }

    public Long getId() {
        return id;
    }

    public String getNumFacture() {
        return numFacture;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public String getPeriodeFacture() {
        return periodeFacture;
    }

    public StatutFacture getStatut() {
        return statut;
    }

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public Exploitation getExploitation() {
        return exploitation;
    }

    public List<BonDeTravail> getBons() {
        return Collections.unmodifiableList(bons);
    }

    public List<Intervention> getFranchises() {
        return Collections.unmodifiableList(franchises);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Facture that)) return false;
        return Objects.equals(numFacture, that.numFacture);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numFacture);
    }
}
