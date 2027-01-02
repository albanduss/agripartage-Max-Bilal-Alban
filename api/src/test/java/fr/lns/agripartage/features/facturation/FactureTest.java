package fr.lns.agripartage.features.facturation;

import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.model.enums.StatutFacture;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.model.enums.TypeIntervention;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.model.enums.UniteFacturation;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.model.enums.FormeJuridique;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.model.enums.Poste;
import fr.lns.agripartage.features.bons.model.Salarie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.*;

class FactureTest {

    private Exploitation gaecTroisChenes;
    private Agriculteur jeanPeyrat;
    private Exploitation autreExploitation;
    private Agriculteur autreAgriculteur;
    private Automoteur tel02;
    private Automoteur moi01;
    private Salarie thomasBrousse;
    private Salarie kevinFaure;

    @BeforeEach
    void setUp() {
        gaecTroisChenes = new Exploitation("81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC, "Les Chênes", "87500", "Coussac-Bonneval", LocalDate.of(2020, 1, 1), 25);
        jeanPeyrat = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaecTroisChenes);
        gaecTroisChenes.definirRepresentant(jeanPeyrat);

        autreExploitation = new Exploitation("82345678900012", "EARL Mazaud", FormeJuridique.EARL, "Le Bourg", "87500", "Saint-Yrieix", LocalDate.of(2021, 1, 1), 10);
        autreAgriculteur = new Agriculteur("Mazaud", "Pierre", "0600000002", "p.mazaud@cuma.fr", autreExploitation);

        CategorieMateriel catTel = new CategorieMateriel("Télescopique", UniteFacturation.HEURE);
        catTel.definirTarif(2025, new BigDecimal("22.00"));
        catTel.definirTarif(2026, new BigDecimal("23.00"));
        tel02 = new Automoteur(
                "TEL-02", "Télescopique Manitou MLT 635", "Manitou", "MLT 635",
                LocalDate.of(2021, 4, 1), new BigDecimal("72000.00"),
                catTel, jeanPeyrat, 130, new BigDecimal("1200.0"), "EF-456-GH"
        );

        CategorieMateriel catMoi = new CategorieMateriel("Moissonneuse", UniteFacturation.HECTARE);
        catMoi.definirTarif(2025, new BigDecimal("132.00"));
        catMoi.definirTarif(2026, new BigDecimal("138.00"));
        moi01 = new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 1), new BigDecimal("185000.00"),
                catMoi, jeanPeyrat, 258, new BigDecimal("2314.5"), "GH-123-AB"
        );

        thomasBrousse = new Salarie("S02", "Brousse", "Thomas", LocalDate.of(2019, 4, 1), Poste.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00"));
        kevinFaure = new Salarie("S03", "Faure", "Kévin", LocalDate.of(2020, 2, 1), Poste.MECANICIEN_ATELIER, new BigDecimal("29.00"));
    }

    @Test
    void doitReconstituerFacture2026_0214_AvecTotalTTCExactDe3725Euros40() {
        BonDeTravail bon0405 = new BonDeTravail(
                "0405", LocalDate.of(2026, 8, 12), gaecTroisChenes, jeanPeyrat, tel02, null,
                new BigDecimal("6.00"), "Coussac-Bonneval", null,
                new BigDecimal("1200.0"), new BigDecimal("1206.0"), null, null
        );

        BonDeTravail bon0412 = new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), gaecTroisChenes, jeanPeyrat, moi01, null,
                new BigDecimal("18.50"), "Coussac-Bonneval", "Bruit au batteur en fin de journée, courroie abîmée",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), thomasBrousse, new BigDecimal("8.50")
        );

        Intervention ficheCasse = new Intervention(
                "A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_CASSE, new BigDecimal("3.50"),
                "Remplacement de la courroie d'entraînement du batteur, graissage des paliers",
                moi01, kevinFaure, bon0412, new BigDecimal("150.00")
        );

        Facture facture = new Facture("2026-0214", gaecTroisChenes, YearMonth.of(2026, 8), LocalDate.of(2026, 9, 5));
        facture.ajouterBon(bon0405);
        facture.ajouterBon(bon0412);
        facture.ajouterFranchise(ficheCasse);

        assertThat(facture.getDateEcheance()).isEqualTo(LocalDate.of(2026, 10, 5));
        assertThat(facture.totalHT()).isEqualByComparingTo("3104.50");
        assertThat(facture.montantTVA()).isEqualByComparingTo("620.90");
        assertThat(facture.totalTTC()).isEqualByComparingTo("3725.40");

        facture.marquerPayee(LocalDate.of(2026, 9, 28));
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.PAYEE);
    }

    @Test
    void refuseNumeroInvalideEtBonDejaFactureAutreExploitationOuAutreMois() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Facture("2026-12", "2026-08", LocalDate.of(2026, 9, 5), gaecTroisChenes));

        BonDeTravail bonAout = new BonDeTravail(
                "0405", LocalDate.of(2026, 8, 12), gaecTroisChenes, jeanPeyrat, tel02, null,
                new BigDecimal("6.00"), "Coussac", null,
                new BigDecimal("1200.0"), new BigDecimal("1206.0"), null, null
        );
        BonDeTravail bonSeptembre = new BonDeTravail(
                "0450", LocalDate.of(2026, 9, 1), gaecTroisChenes, jeanPeyrat, tel02, null,
                new BigDecimal("2.00"), "Coussac", null,
                new BigDecimal("1206.0"), new BigDecimal("1208.0"), null, null
        );
        BonDeTravail bonAutreExploit = new BonDeTravail(
                "0451", LocalDate.of(2026, 8, 15), autreExploitation, autreAgriculteur, tel02, null,
                new BigDecimal("3.00"), "Saint-Yrieix", null,
                new BigDecimal("1208.0"), new BigDecimal("1211.0"), null, null
        );

        Facture facture1 = new Facture("2026-0214", "2026-08", LocalDate.of(2026, 9, 5), gaecTroisChenes);
        facture1.ajouterBon(bonAout);

        assertThatIllegalArgumentException().isThrownBy(() -> facture1.ajouterBon(bonSeptembre));
        assertThatIllegalArgumentException().isThrownBy(() -> facture1.ajouterBon(bonAutreExploit));

        Facture facture2 = new Facture("2026-0215", "2026-08", LocalDate.of(2026, 9, 5), gaecTroisChenes);
        assertThatIllegalStateException().isThrownBy(() -> facture2.ajouterBon(bonAout));
    }

    @Test
    void recalculeHistoriqueAvecTarifsDeLAnneePassee() {
        BonDeTravail bon2025 = new BonDeTravail(
                "0201", LocalDate.of(2025, 8, 12), gaecTroisChenes, jeanPeyrat, tel02, null,
                new BigDecimal("10.00"), "Coussac", null,
                new BigDecimal("1000.0"), new BigDecimal("1010.0"), null, null
        );
        Facture facture2025 = new Facture("2025-0199", "2025-08", LocalDate.of(2025, 9, 5), gaecTroisChenes);
        facture2025.ajouterBon(bon2025);

        assertThat(facture2025.totalHT()).isEqualByComparingTo("220.00");
        assertThat(facture2025.totalTTC()).isEqualByComparingTo("264.00");
    }
}
