package fr.lns.agripartage;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.bons.repository.BonDeTravailRepository;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.features.materiel.repository.CategorieMaterielRepository;
import fr.lns.agripartage.model.enums.UniteFacturation;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.features.adherents.repository.ExploitationRepository;
import fr.lns.agripartage.model.enums.FormeJuridique;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.repository.MaterielRepository;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.features.reservations.repository.ReservationRepository;
import fr.lns.agripartage.model.enums.Poste;
import fr.lns.agripartage.features.bons.model.Salarie;
import fr.lns.agripartage.features.bons.repository.SalarieRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PersistanceModeleTest {

    @Autowired private ExploitationRepository exploitationRepository;
    @Autowired private CategorieMaterielRepository categorieRepository;
    @Autowired private MaterielRepository materielRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private SalarieRepository salarieRepository;
    @Autowired private BonDeTravailRepository bonDeTravailRepository;

    @Test
    void doitEnregistrerEtRelireExploitationMaterielsReservationEtBonDepuisH2() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC, "Les Chênes", "87500", "Coussac", LocalDate.of(2020, 1, 1), 20);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr");
        gaec.ajouterMembre(jean);
        gaec.definirRepresentant(jean);
        exploitationRepository.saveAndFlush(gaec);

        CategorieMateriel catAuto = new CategorieMateriel("Moissonneuse", UniteFacturation.HECTARE);
        catAuto.definirTarif(2026, new BigDecimal("138.00"));
        categorieRepository.saveAndFlush(catAuto);

        CategorieMateriel catOutil = new CategorieMateriel("Charrue 4 corps", UniteFacturation.HECTARE);
        catOutil.definirTarif(2026, new BigDecimal("18.00"));
        categorieRepository.saveAndFlush(catOutil);

        Automoteur moi01 = new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 1), new BigDecimal("185000.00"),
                catAuto, jean, 258, new BigDecimal("2314.5"), "GH-123-AB"
        );
        OutilAttele cha01 = new OutilAttele(
                "CHA-01", "Charrue Kuhn", "Kuhn", "Multi-Master",
                LocalDate.of(2021, 9, 1), new BigDecimal("18500.00"),
                catOutil, jean, new BigDecimal("1.80"), 110
        );
        materielRepository.saveAndFlush(moi01);
        materielRepository.saveAndFlush(cha01);

        Reservation reservation = new Reservation(
                "R-0387", LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                moi01, jean
        );
        reservation.confirmer();
        reservationRepository.saveAndFlush(reservation);

        Salarie thomas = new Salarie("S02", "Brousse", "Thomas", LocalDate.of(2019, 4, 1), Poste.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00"));
        salarieRepository.saveAndFlush(thomas);

        BonDeTravail bon = new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), gaec, jean, moi01, reservation,
                new BigDecimal("18.50"), "Coussac-Bonneval", "RAS",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), thomas, new BigDecimal("8.50")
        );
        bonDeTravailRepository.saveAndFlush(bon);

        assertThat(exploitationRepository.findBySiret("81234567800019")).isPresent();
        assertThat(materielRepository.findAll()).hasSize(2);
        assertThat(reservationRepository.findByMaterielIdOrderByDateDebutAsc(moi01.getId())).hasSize(1);
        BonDeTravail bonRelu = bonDeTravailRepository.findByExploitationIdOrderByDateUtilisationDesc(gaec.getId()).getFirst();
        assertThat(bonRelu.montantHT()).isEqualByComparingTo("2816.50");
    }
}
