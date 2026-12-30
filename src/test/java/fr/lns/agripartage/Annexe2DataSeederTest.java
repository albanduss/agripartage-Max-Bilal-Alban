package fr.lns.agripartage;

import fr.lns.agripartage.atelier.InterventionRepository;
import fr.lns.agripartage.atelier.PieceRepository;
import fr.lns.agripartage.bondetravail.BonDeTravailRepository;
import fr.lns.agripartage.categorie.CategorieMaterielRepository;
import fr.lns.agripartage.exploitation.ExploitationRepository;
import fr.lns.agripartage.facture.Facture;
import fr.lns.agripartage.facture.FactureRepository;
import fr.lns.agripartage.facture.StatutFacture;
import fr.lns.agripartage.materiel.MaterielRepository;
import fr.lns.agripartage.reservation.ReservationRepository;
import fr.lns.agripartage.salarie.SalarieRepository;
import fr.lns.agripartage.shared.config.Annexe2DataSeeder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:agripartage-seeder-test;DB_CLOSE_DELAY=-1"
})
class Annexe2DataSeederTest {

    @Autowired private Annexe2DataSeeder seeder;
    @Autowired private ExploitationRepository exploitationRepository;
    @Autowired private CategorieMaterielRepository categorieRepository;
    @Autowired private MaterielRepository materielRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private SalarieRepository salarieRepository;
    @Autowired private BonDeTravailRepository bonDeTravailRepository;
    @Autowired private PieceRepository pieceRepository;
    @Autowired private InterventionRepository interventionRepository;
    @Autowired private FactureRepository factureRepository;

    @Test
    @Transactional
    void peupleLesDonneesAnnexe2AuDemarrageEtResteIdempotent() {
        assertThat(exploitationRepository.count()).isEqualTo(4);
        assertThat(categorieRepository.count()).isEqualTo(8);
        assertThat(materielRepository.count()).isEqualTo(5);
        assertThat(reservationRepository.count()).isEqualTo(6);
        assertThat(salarieRepository.count()).isEqualTo(3);
        assertThat(bonDeTravailRepository.count()).isEqualTo(2);
        assertThat(pieceRepository.count()).isEqualTo(2);
        assertThat(interventionRepository.count()).isEqualTo(1);
        assertThat(factureRepository.count()).isEqualTo(1);

        Facture facture = factureRepository.findByNumFacture("2026-0214").orElseThrow();
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.PAYEE);
        assertThat(facture.totalHT()).isEqualByComparingTo("3104.50");
        assertThat(facture.totalTTC()).isEqualByComparingTo("3725.40");

        // Un second appel ne doit ni dupliquer ni lever d'erreur
        seeder.run(null);
        assertThat(exploitationRepository.count()).isEqualTo(4);
        assertThat(factureRepository.count()).isEqualTo(1);
    }
}
