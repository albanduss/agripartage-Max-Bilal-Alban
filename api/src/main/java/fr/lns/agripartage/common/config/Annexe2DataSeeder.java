package fr.lns.agripartage.common.config;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.features.atelier.repository.InterventionRepository;
import fr.lns.agripartage.features.atelier.model.Piece;
import fr.lns.agripartage.features.atelier.repository.PieceRepository;
import fr.lns.agripartage.model.enums.TypeIntervention;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.bons.repository.BonDeTravailRepository;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.features.materiel.repository.CategorieMaterielRepository;
import fr.lns.agripartage.model.enums.UniteFacturation;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.features.adherents.repository.ExploitationRepository;
import fr.lns.agripartage.model.enums.FormeJuridique;
import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.features.facturation.repository.FactureRepository;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.repository.MaterielRepository;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.features.reservations.repository.ReservationRepository;
import fr.lns.agripartage.model.enums.Poste;
import fr.lns.agripartage.features.bons.model.Salarie;
import fr.lns.agripartage.features.bons.repository.SalarieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Peuple automatiquement la base au premier démarrage (si elle est vide) avec les données réelles de l'Annexe 2.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class Annexe2DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(Annexe2DataSeeder.class);

    private final ExploitationRepository exploitationRepository;
    private final CategorieMaterielRepository categorieRepository;
    private final MaterielRepository materielRepository;
    private final ReservationRepository reservationRepository;
    private final SalarieRepository salarieRepository;
    private final BonDeTravailRepository bonDeTravailRepository;
    private final PieceRepository pieceRepository;
    private final InterventionRepository interventionRepository;
    private final FactureRepository factureRepository;

    public Annexe2DataSeeder(
            ExploitationRepository exploitationRepository,
            CategorieMaterielRepository categorieRepository,
            MaterielRepository materielRepository,
            ReservationRepository reservationRepository,
            SalarieRepository salarieRepository,
            BonDeTravailRepository bonDeTravailRepository,
            PieceRepository pieceRepository,
            InterventionRepository interventionRepository,
            FactureRepository factureRepository
    ) {
        this.exploitationRepository = exploitationRepository;
        this.categorieRepository = categorieRepository;
        this.materielRepository = materielRepository;
        this.reservationRepository = reservationRepository;
        this.salarieRepository = salarieRepository;
        this.bonDeTravailRepository = bonDeTravailRepository;
        this.pieceRepository = pieceRepository;
        this.interventionRepository = interventionRepository;
        this.factureRepository = factureRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (exploitationRepository.count() > 0 || categorieRepository.count() > 0) {
            return;
        }

        log.info("Base vide détectée : chargement initial des données de l'Annexe 2...");

        // 1. Exploitations et agriculteurs associés
        Exploitation gaecTroisChenes = new Exploitation(
                "81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC,
                "Lieu-dit Les Chênes", "87500", "Coussac-Bonneval",
                LocalDate.of(2020, 3, 15), 25
        );
        Agriculteur jeanPeyrat = new Agriculteur("Peyrat", "Jean", "0601020304", "jean.peyrat@cuma.fr", gaecTroisChenes);
        Agriculteur antoinePeyrat = new Agriculteur("Peyrat", "Antoine", "0601020305", "antoine.peyrat@cuma.fr", gaecTroisChenes);
        gaecTroisChenes.definirRepresentant(jeanPeyrat);
        exploitationRepository.save(gaecTroisChenes);

        Exploitation earlMazaud = new Exploitation(
                "82345678900012", "EARL Mazaud", FormeJuridique.EARL,
                "Route du Bourg", "87500", "Saint-Yrieix-la-Perche",
                LocalDate.of(2021, 2, 10), 18
        );
        Agriculteur pierreMazaud = new Agriculteur("Mazaud", "Pierre", "0602030405", "pierre.mazaud@cuma.fr", earlMazaud);
        earlMazaud.definirRepresentant(pierreMazaud);
        exploitationRepository.save(earlMazaud);

        Exploitation fermeLascaux = new Exploitation(
                "83456789000015", "Ferme Lascaux", FormeJuridique.EI,
                "Chemin de Lascaux", "87500", "Saint-Yrieix-la-Perche",
                LocalDate.of(2019, 11, 5), 12
        );
        Agriculteur michelLascaux = new Agriculteur("Lascaux", "Michel", "0603040506", "michel.lascaux@cuma.fr", fermeLascaux);
        fermeLascaux.definirRepresentant(michelLascaux);
        exploitationRepository.save(fermeLascaux);

        Exploitation sceaPuyMoelle = new Exploitation(
                "84567890100018", "SCEA du Puy Moëlle", FormeJuridique.SCEA,
                "Le Puy Moëlle", "87500", "Coussac-Bonneval",
                LocalDate.of(2022, 1, 20), 15
        );
        Agriculteur claireVergne = new Agriculteur("Vergne", "Claire", "0604050607", "claire.vergne@cuma.fr", sceaPuyMoelle);
        sceaPuyMoelle.definirRepresentant(claireVergne);
        exploitationRepository.saveAndFlush(sceaPuyMoelle);

        // 2. Catégories et tarifs AG 2025 & 2026 (Document A)
        CategorieMateriel catMoissonneuse = creerCategorie("Moissonneuse", UniteFacturation.HECTARE, "132.00", "138.00");
        CategorieMateriel catTracteur = creerCategorie("Tracteur 130 ch et plus", UniteFacturation.HEURE, "31.00", "32.00");
        CategorieMateriel catTelescopique = creerCategorie("Télescopique", UniteFacturation.HEURE, "22.00", "23.00");
        creerCategorie("Épandeur à fumier", UniteFacturation.HEURE, "27.00", "28.00");
        creerCategorie("Presse à balles rondes", UniteFacturation.HEURE, "44.00", "45.00");
        CategorieMateriel catCharrue = creerCategorie("Charrue 4 corps", UniteFacturation.HECTARE, "17.50", "18.00");
        creerCategorie("Semoir à céréales", UniteFacturation.HECTARE, "15.00", "15.00");
        CategorieMateriel catBetaillere = creerCategorie("Bétaillère", UniteFacturation.JOUR, "24.00", "25.00");

        // 3. Matériels du parc (Document B)
        Automoteur moi01 = materielRepository.save(new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 10), new BigDecimal("185000.00"),
                catMoissonneuse, jeanPeyrat, 258, new BigDecimal("2323.0"), "GH-123-AB"
        ));
        Automoteur tel02 = materielRepository.save(new Automoteur(
                "TEL-02", "Télescopique Manitou MLT 635", "Manitou", "MLT 635",
                LocalDate.of(2021, 4, 15), new BigDecimal("72000.00"),
                catTelescopique, antoinePeyrat, 130, new BigDecimal("1206.0"), "EF-456-GH"
        ));
        OutilAttele cha01 = materielRepository.save(new OutilAttele(
                "CHA-01", "Charrue Kuhn Multi-Master 4 corps", "Kuhn", "Multi-Master 4",
                LocalDate.of(2021, 9, 1), new BigDecimal("18500.00"),
                catCharrue, michelLascaux, new BigDecimal("1.80"), 110
        ));
        Automoteur tra03 = materielRepository.save(new Automoteur(
                "TRA-03", "Tracteur John Deere 6155R", "John Deere", "6155R",
                LocalDate.of(2023, 3, 20), new BigDecimal("128000.00"),
                catTracteur, michelLascaux, 155, new BigDecimal("1540.0"), "HJ-789-KL"
        ));
        OutilAttele bet01 = materielRepository.save(new OutilAttele(
                "BET-01", "Bétaillère Ifor Williams", "Ifor Williams", "TA510",
                LocalDate.of(2020, 6, 12), new BigDecimal("9800.00"),
                catBetaillere, claireVergne, new BigDecimal("2.20"), 80
        ));

        // 4. Réservations du planning semaine 33 (Document B)
        Reservation r0387 = new Reservation(
                "R-0387", LocalDateTime.of(2026, 8, 1, 9, 0),
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                moi01, jeanPeyrat
        );
        r0387.confirmer();
        reservationRepository.save(r0387);

        // R-0388 chevauche R-0387 sur MOI-01 le 14/08 après-midi : laissée à DEMANDEE conformément aux règles métier
        Reservation r0388 = new Reservation(
                "R-0388", LocalDateTime.of(2026, 8, 2, 10, 0),
                LocalDateTime.of(2026, 8, 14, 14, 0),
                LocalDateTime.of(2026, 8, 15, 20, 0),
                moi01, pierreMazaud
        );
        reservationRepository.save(r0388);

        Reservation r0389 = new Reservation(
                "R-0389", LocalDateTime.of(2026, 8, 3, 8, 30),
                LocalDateTime.of(2026, 8, 12, 8, 0),
                LocalDateTime.of(2026, 8, 12, 18, 0),
                tel02, antoinePeyrat
        );
        r0389.confirmer();
        reservationRepository.save(r0389);

        reservationRepository.save(new Reservation(
                "R-0390", LocalDateTime.of(2026, 8, 5, 14, 0),
                LocalDateTime.of(2026, 8, 17, 8, 0),
                LocalDateTime.of(2026, 8, 18, 18, 0),
                cha01, michelLascaux
        ));
        reservationRepository.save(new Reservation(
                "R-0391", LocalDateTime.of(2026, 8, 5, 14, 5),
                LocalDateTime.of(2026, 8, 17, 8, 0),
                LocalDateTime.of(2026, 8, 18, 18, 0),
                tra03, michelLascaux
        ));

        Reservation r0392 = new Reservation(
                "R-0392", LocalDateTime.of(2026, 8, 4, 11, 0),
                LocalDateTime.of(2026, 8, 16, 8, 0),
                LocalDateTime.of(2026, 8, 16, 18, 0),
                bet01, claireVergne
        );
        r0392.annuler();
        reservationRepository.save(r0392);

        // 5. Salariés de la CUMA
        salarieRepository.save(new Salarie(
                "S01", "Martin", "Lucas", LocalDate.of(2021, 3, 1),
                Poste.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00")
        ));
        Salarie thomasBrousse = salarieRepository.save(new Salarie(
                "S02", "Brousse", "Thomas", LocalDate.of(2019, 4, 1),
                Poste.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00")
        ));
        Salarie kevinFaure = salarieRepository.save(new Salarie(
                "S03", "Faure", "Kévin", LocalDate.of(2020, 2, 1),
                Poste.MECANICIEN_ATELIER, new BigDecimal("29.00")
        ));

        // 6. Bons de travail (Documents C & E)
        BonDeTravail bon0405 = bonDeTravailRepository.save(new BonDeTravail(
                "0405", LocalDate.of(2026, 8, 12), gaecTroisChenes, jeanPeyrat, tel02, r0389,
                new BigDecimal("6.00"), "Coussac-Bonneval", null,
                new BigDecimal("1200.0"), new BigDecimal("1206.0"), null, null
        ));
        BonDeTravail bon0412 = bonDeTravailRepository.save(new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), gaecTroisChenes, jeanPeyrat, moi01, r0387,
                new BigDecimal("18.50"), "Coussac-Bonneval", "Bruit au batteur en fin de journée, courroie abîmée",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), thomasBrousse, new BigDecimal("8.50")
        ));

        // 7. Stock pièces et fiche d'atelier A-2026-087 (Document D)
        Piece courroie = pieceRepository.save(new Piece("84455012", "Courroie d'entraînement du batteur", new BigDecimal("186.40"), 4));
        Piece graisse = pieceRepository.save(new Piece("GR-400", "Cartouche de graisse", new BigDecimal("9.80"), 12));

        Intervention ficheA2026087 = new Intervention(
                "A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_CASSE, new BigDecimal("3.50"),
                "Remplacement de la courroie d'entraînement du batteur, graissage des paliers",
                moi01, kevinFaure, bon0412, new BigDecimal("150.00")
        );
        ficheA2026087.ajouterPiece(courroie, 1);
        ficheA2026087.ajouterPiece(graisse, 2);
        interventionRepository.save(ficheA2026087);

        // 8. Facture 2026-0214 (Document E : 3 104,50 € HT / 3 725,40 € TTC, payée le 28/09/2026)
        Facture facture20260214 = new Facture("2026-0214", gaecTroisChenes, YearMonth.of(2026, 8), LocalDate.of(2026, 9, 5));
        facture20260214.ajouterBon(bon0405);
        facture20260214.ajouterBon(bon0412);
        facture20260214.ajouterFranchise(ficheA2026087);
        facture20260214.marquerPayee(LocalDate.of(2026, 9, 28));
        factureRepository.save(facture20260214);

        log.info("Données de l'Annexe 2 chargées avec succès (facture 2026-0214 : {} € TTC).", facture20260214.totalTTC());
    }

    private CategorieMateriel creerCategorie(String libelle, UniteFacturation unite, String tarif2025, String tarif2026) {
        CategorieMateriel categorie = new CategorieMateriel(libelle, unite);
        categorie.definirTarif(2025, new BigDecimal(tarif2025));
        categorie.definirTarif(2026, new BigDecimal(tarif2026));
        return categorieRepository.save(categorie);
    }
}
