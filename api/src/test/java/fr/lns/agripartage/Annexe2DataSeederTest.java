package fr.lns.agripartage;

import fr.lns.agripartage.features.atelier.repository.InterventionRepository;
import fr.lns.agripartage.features.atelier.repository.PieceRepository;
import fr.lns.agripartage.features.bons.repository.BonDeTravailRepository;
import fr.lns.agripartage.features.materiel.repository.CategorieMaterielRepository;
import fr.lns.agripartage.features.adherents.repository.ExploitationRepository;
import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.features.facturation.repository.FactureRepository;
import fr.lns.agripartage.model.enums.StatutFacture;
import fr.lns.agripartage.features.materiel.repository.MaterielRepository;
import fr.lns.agripartage.features.reservations.repository.ReservationRepository;
import fr.lns.agripartage.features.bons.repository.SalarieRepository;
import fr.lns.agripartage.common.config.Annexe2DataSeeder;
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
