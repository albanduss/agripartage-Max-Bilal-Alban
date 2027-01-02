package fr.lns.agripartage.features.bons;

import fr.lns.agripartage.features.bons.model.BonDeTravail;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.model.enums.UniteFacturation;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.model.enums.FormeJuridique;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.model.enums.Poste;
import fr.lns.agripartage.features.bons.model.Salarie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class BonDeTravailTest {

    private Exploitation gaec;
    private Agriculteur jean;
    private Automoteur moi01;
    private OutilAttele cha01;
    private Salarie thomas;

    @BeforeEach
    void setUp() {
        gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC, "Les Chênes", "87500", "Coussac", LocalDate.of(2020, 1, 1), 20);
        jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);

        CategorieMateriel catMoi = new CategorieMateriel("Moissonneuse", UniteFacturation.HECTARE);
        catMoi.definirTarif(2025, new BigDecimal("132.00"));
        catMoi.definirTarif(2026, new BigDecimal("138.00"));
        moi01 = new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 1), new BigDecimal("185000.00"),
                catMoi, jean, 258, new BigDecimal("2314.5"), "GH-123-AB"
        );

        CategorieMateriel catCha = new CategorieMateriel("Charrue 4 corps", UniteFacturation.HECTARE);
        catCha.definirTarif(2026, new BigDecimal("18.00"));
        cha01 = new OutilAttele(
                "CHA-01", "Charrue Kuhn", "Kuhn", "Multi-Master",
                LocalDate.of(2021, 9, 1), new BigDecimal("18500.00"),
                catCha, jean, new BigDecimal("1.80"), 110
        );

        thomas = new Salarie(
                "S02", "Brousse", "Thomas",
                LocalDate.of(2019, 4, 1), Poste.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00")
        );
    }

    @Test
    void calculeMontantHTAvecTarifDeLAnneeDuBonEtChauffeurOptionnel() {
        BonDeTravail bon2026 = new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), gaec, jean, moi01, null,
                new BigDecimal("18.50"), "Coussac-Bonneval", "Bruit au batteur",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"),
                thomas, new BigDecimal("8.50")
        );
        assertThat(bon2026.montantHT()).isEqualByComparingTo("2816.50");

        BonDeTravail bon2025 = new BonDeTravail(
                "0301", LocalDate.of(2025, 8, 14), gaec, jean, moi01, null,
                new BigDecimal("10.00"), "Coussac-Bonneval", null,
                new BigDecimal("2100.0"), new BigDecimal("2105.0"),
                null, null
        );
        assertThat(bon2025.montantHT()).isEqualByComparingTo("1320.00");
    }

    @Test
    void refuseQuantiteNonPositiveOuCompteurRetourInferieurAuDepart() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new BonDeTravail(
                        "B-ERR-1", LocalDate.of(2026, 8, 14), gaec, jean, cha01, null,
                        BigDecimal.ZERO, "Coussac", null, null, null, null, null
                ));

        assertThatIllegalArgumentException().isThrownBy(() ->
                new BonDeTravail(
                        "B-ERR-2", LocalDate.of(2026, 8, 14), gaec, jean, moi01, null,
                        new BigDecimal("5.0"), "Coussac", null,
                        new BigDecimal("2320.0"), new BigDecimal("2310.0"), null, null
                ));
    }

    @Test
    void refuseAnnulationReservationAyantDonneLieuAUnBon() {
        Reservation r = new Reservation(
                "R-0387", LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                moi01, jean
        );
        r.confirmer();

        new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), gaec, jean, moi01, r,
                new BigDecimal("18.50"), "Coussac-Bonneval", null,
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), null, null
        );

        assertThatIllegalStateException().isThrownBy(r::annuler);
    }
}
