package fr.lns.agripartage.features.reservations;

import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.model.enums.StatutReservation;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.model.enums.UniteFacturation;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.model.enums.FormeJuridique;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.model.enums.EtatMateriel;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class ReservationTest {

    private Exploitation gaecTroisChenes;
    private Agriculteur jeanPeyrat;
    private Exploitation earlMazaud;
    private Agriculteur pierreMazaud;
    private Automoteur moi01;
    private OutilAttele cha01;

    @BeforeEach
    void setUp() {
        gaecTroisChenes = new Exploitation("81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC, "Les Chênes", "87500", "Coussac", LocalDate.of(2020, 1, 1), 20);
        jeanPeyrat = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaecTroisChenes);

        earlMazaud = new Exploitation("82345678900012", "EARL Mazaud", FormeJuridique.EARL, "Route du Bourg", "87500", "Saint-Yrieix", LocalDate.of(2021, 1, 1), 15);
        pierreMazaud = new Agriculteur("Mazaud", "Pierre", "0600000002", "p.mazaud@cuma.fr", earlMazaud);

        CategorieMateriel catMoi = new CategorieMateriel("Moissonneuse", UniteFacturation.HECTARE);
        moi01 = new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 1), new BigDecimal("185000.00"),
                catMoi, jeanPeyrat, 258, new BigDecimal("2300.0"), "GH-123-AB"
        );

        CategorieMateriel catCha = new CategorieMateriel("Charrue 4 corps", UniteFacturation.HECTARE);
        cha01 = new OutilAttele(
                "CHA-01", "Charrue Kuhn", "Kuhn", "Multi-Master",
                LocalDate.of(2021, 9, 1), new BigDecimal("18500.00"),
                catCha, jeanPeyrat, new BigDecimal("1.80"), 110
        );
    }

    @Test
    void constructeurRefuseFinAnterieureOuEgaleAuDebut() {
        LocalDateTime debut = LocalDateTime.of(2026, 8, 16, 8, 0);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Reservation("R-01", LocalDateTime.now(), debut, debut, moi01, jeanPeyrat));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Reservation("R-02", LocalDateTime.now(), debut, debut.minusHours(2), moi01, jeanPeyrat));
    }

    @Test
    void chevaucheVraiSiMemeMaterielEtPeriodesRecouvrantesSinonFaux() {
        Reservation r1 = new Reservation(
                "R-01", LocalDateTime.now(),
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                moi01, jeanPeyrat
        );
        Reservation r2MemeMateriel = new Reservation(
                "R-02", LocalDateTime.now(),
                LocalDateTime.of(2026, 8, 14, 14, 0),
                LocalDateTime.of(2026, 8, 15, 20, 0),
                moi01, pierreMazaud
        );
        Reservation r3AutreMateriel = new Reservation(
                "R-03", LocalDateTime.now(),
                LocalDateTime.of(2026, 8, 13, 8, 0),
                LocalDateTime.of(2026, 8, 14, 18, 0),
                cha01, pierreMazaud
        );
        Reservation r4Contigue = new Reservation(
                "R-04", LocalDateTime.now(),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                LocalDateTime.of(2026, 8, 15, 12, 0),
                moi01, pierreMazaud
        );

        assertThat(r1.chevauche(r2MemeMateriel)).isTrue();
        assertThat(r1.chevauche(r3AutreMateriel)).isFalse();
        assertThat(r1.chevauche(r4Contigue)).isFalse();
    }

    @Test
    void reproduitChevauchementDocumentBMoissonneuseMoi01EtRefuseSecondeConfirmation() {
        Reservation rGaec = new Reservation(
                "R-0387", LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                moi01, jeanPeyrat
        );
        Reservation rMazaud = new Reservation(
                "R-0388", LocalDateTime.of(2026, 8, 2, 10, 0),
                LocalDateTime.of(2026, 8, 14, 14, 0),
                LocalDateTime.of(2026, 8, 15, 20, 0),
                moi01, pierreMazaud
        );

        rGaec.confirmer();
        assertThat(rGaec.getStatutReservation()).isEqualTo(StatutReservation.CONFIRMEE);

        assertThatIllegalStateException().isThrownBy(rMazaud::confirmer);
        assertThat(rMazaud.getStatutReservation()).isEqualTo(StatutReservation.DEMANDEE);
    }

    @Test
    void confirmerRefuseSiMaterielIndisponible() {
        moi01.changerEtat(EtatMateriel.EN_PANNE);
        Reservation r = new Reservation(
                "R-010", LocalDateTime.now(),
                LocalDateTime.of(2026, 8, 20, 8, 0),
                LocalDateTime.of(2026, 8, 20, 18, 0),
                moi01, jeanPeyrat
        );

        assertThatIllegalStateException().isThrownBy(r::confirmer);
    }

    @Test
    void annulerPasseEnAnnuleeEtRefuseSiDejaAnnulee() {
        Reservation r = new Reservation(
                "R-011", LocalDateTime.now(),
                LocalDateTime.of(2026, 8, 16, 8, 0),
                LocalDateTime.of(2026, 8, 16, 18, 0),
                cha01, jeanPeyrat
        );
        r.annuler();
        assertThat(r.getStatutReservation()).isEqualTo(StatutReservation.ANNULEE);
        assertThatIllegalStateException().isThrownBy(r::annuler);
    }
}
