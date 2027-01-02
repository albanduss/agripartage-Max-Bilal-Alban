package fr.lns.agripartage.features.atelier;

import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.features.atelier.model.Piece;
import fr.lns.agripartage.model.enums.TypeIntervention;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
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

import static org.assertj.core.api.Assertions.*;

class InterventionTest {

    private Automoteur moi01;
    private Salarie kevin;
    private BonDeTravail bon0412;

    @BeforeEach
    void setUp() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC, "Les Chênes", "87500", "Coussac", LocalDate.of(2020, 1, 1), 20);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);
        CategorieMateriel catMoi = new CategorieMateriel("Moissonneuse", UniteFacturation.HECTARE);
        catMoi.definirTarif(2026, new BigDecimal("138.00"));

        moi01 = new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 1), new BigDecimal("185000.00"),
                catMoi, jean, 258, new BigDecimal("2314.5"), "GH-123-AB"
        );
        kevin = new Salarie("S03", "Faure", "Kévin", LocalDate.of(2020, 2, 1), Poste.MECANICIEN_ATELIER, new BigDecimal("29.00"));
        bon0412 = new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), gaec, jean, moi01, null,
                new BigDecimal("18.50"), "Coussac-Bonneval", "Courroie abîmée",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), null, null
        );
    }

    @Test
    void calculeCoutPiecesFicheA2026087EtCoutEntretienAnnuelMateriel() {
        Piece courroie = new Piece("84455012", "Courroie d'entraînement batteur", new BigDecimal("186.40"), 3);
        Piece graisse = new Piece("GR-400", "Cartouche de graisse", new BigDecimal("9.80"), 10);

        Intervention fiche = new Intervention(
                "A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_CASSE, new BigDecimal("3.50"),
                "Remplacement courroie batteur, graissage paliers",
                moi01, kevin, bon0412, new BigDecimal("150.00")
        );
        fiche.ajouterPiece(courroie, 1);
        fiche.ajouterPiece(graisse, 2);

        assertThat(fiche.coutPieces()).isEqualByComparingTo("206.00");
        assertThat(courroie.getQuantiteStock()).isEqualTo(2);
        assertThat(graisse.getQuantiteStock()).isEqualTo(8);

        Intervention prev2025 = new Intervention(
                "A-2025-012", LocalDate.of(2025, 6, 10),
                TypeIntervention.ENTRETIEN_PREVENTIF, new BigDecimal("2.00"),
                "Vidange annuelle", moi01, kevin, null, null
        );
        prev2025.ajouterPiece(graisse, 1);

        assertThat(moi01.coutEntretien(2026)).isEqualByComparingTo("206.00");
        assertThat(moi01.coutEntretien(2025)).isEqualByComparingTo("9.80");
    }

    @Test
    void refuseCasseSansBonOuStockInsuffisant() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Intervention(
                        "A-ERR-1", LocalDate.of(2026, 8, 16),
                        TypeIntervention.REPARATION_CASSE, new BigDecimal("2.00"),
                        "Casse sans bon", moi01, kevin, null, new BigDecimal("150.00")
                ));

        Piece courroie = new Piece("84455012", "Courroie", new BigDecimal("186.40"), 1);
        Intervention fiche = new Intervention(
                "A-2026-088", LocalDate.of(2026, 8, 17),
                TypeIntervention.REPARATION_PANNE, new BigDecimal("1.50"),
                "Panne simple", moi01, kevin, null, null
        );

        assertThatIllegalStateException().isThrownBy(() -> fiche.ajouterPiece(courroie, 2));
    }
}
