package fr.lns.agripartage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
@Transactional
class FiltresEtDisponibiliteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void combineFiltresMaterielsReservationsInterventionsEtFactures() throws Exception {
        long gaecId = postAndGetId("/api/exploitations", """
                {"siret":"86789012300044","raisonSociale":"GAEC Filtres","formeJuridique":"GAEC",
                 "adresseRue":"Impasse des Prés","codePostal":"87500","ville":"Saint-Yrieix",
                 "dateAdhesion":"2022-04-01","nombrePartsSociales":22}
                """);
        long agriculteurId = postAndGetId("/api/exploitations/" + gaecId + "/membres", """
                {"nom":"Moreau","prenom":"Julien","telephoneMobile":"0644556677","email":"julien.filtres@cuma.fr"}
                """);
        long mecanoId = postAndGetId("/api/salaries", """
                {"matricule":"S91","nomSalarie":"Petit","prenomSalarie":"Hugo","dateEmbauche":"2020-06-01",
                 "poste":"MECANICIEN_ATELIER","tauxHoraire":29.00}
                """);

        long catTracteurId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Tracteur Filtre","uniteFacturation":"HEURE"}
                """);
        mockMvc.perform(post("/api/categories/" + catTracteurId + "/tarifs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"anneeTarif":2026,"tarifHt":30.00}
                                """))
                .andExpect(status().isCreated());

        long catCharrueId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Charrue Filtre","uniteFacturation":"HECTARE"}
                """);

        long tracteurDispoId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TRA-70","designation":"Tracteur 130ch","marque":"Case","modele":"Maxxum",
                 "dateAchat":"2022-01-01","prixAchat":88000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":130,"compteurHoraire":600.0,"immatriculation":"FLT-070-AA"}
                """.formatted(catTracteurId, agriculteurId));

        long tracteurPanneId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TRA-71","designation":"Tracteur 160ch","marque":"Claas","modele":"Arion",
                 "dateAchat":"2021-01-01","prixAchat":105000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":160,"compteurHoraire":900.0,"immatriculation":"FLT-071-BB"}
                """.formatted(catTracteurId, agriculteurId));
        mockMvc.perform(put("/api/materiels/" + tracteurPanneId + "/etat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"etat":"EN_PANNE"}
                                """))
                .andExpect(status().isOk());

        postAndGetId("/api/materiels/outils-atteles", """
                {"numInventaire":"CHA-70","designation":"Charrue 4 corps","marque":"Kuhn","modele":"Multi",
                 "dateAchat":"2020-01-01","prixAchat":18000.00,"categorieId":%d,"responsableId":%d,
                 "largeurTravail":2.00,"puissanceMinCh":110}
                """.formatted(catCharrueId, agriculteurId));

        // 1. Filtre combiné Matériels : DISPONIBLE + catégorie Tracteur -> 1 seul (TRA-70)
        mockMvc.perform(get("/api/materiels")
                        .param("etat", "DISPONIBLE")
                        .param("categorieId", String.valueOf(catTracteurId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numInventaire").value("TRA-70"));

        // 2. Filtre combiné Réservations : materielId + statut
        long resaConfId = postAndGetId("/api/reservations", """
                {"numReservation":"R-7001","dateDebut":"2026-08-10T08:00:00","dateFin":"2026-08-10T18:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(tracteurDispoId, agriculteurId));
        mockMvc.perform(put("/api/reservations/" + resaConfId + "/confirmer"))
                .andExpect(status().isOk());

        postAndGetId("/api/reservations", """
                {"numReservation":"R-7002","dateDebut":"2026-08-12T08:00:00","dateFin":"2026-08-12T18:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(tracteurDispoId, agriculteurId));

        mockMvc.perform(get("/api/reservations")
                        .param("materielId", String.valueOf(tracteurDispoId))
                        .param("statut", "CONFIRMEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numReservation").value("R-7001"));

        mockMvc.perform(get("/api/reservations")
                        .param("exploitationId", String.valueOf(gaecId))
                        .param("statut", "DEMANDEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numReservation").value("R-7002"));

        // 3. Filtre combiné Interventions : materielId + type
        postAndGetId("/api/interventions", """
                {"numIntervention":"A-2026-701","dateIntervention":"2026-07-01","typeIntervention":"ENTRETIEN_PREVENTIF",
                 "dureeHeures":2.00,"description":"Vidange","materielId":%d,"mecanicienId":%d}
                """.formatted(tracteurDispoId, mecanoId));
        postAndGetId("/api/interventions", """
                {"numIntervention":"A-2026-702","dateIntervention":"2026-07-10","typeIntervention":"REPARATION_PANNE",
                 "dureeHeures":4.00,"description":"Capteur","materielId":%d,"mecanicienId":%d}
                """.formatted(tracteurDispoId, mecanoId));

        mockMvc.perform(get("/api/interventions")
                        .param("materielId", String.valueOf(tracteurDispoId))
                        .param("type", "ENTRETIEN_PREVENTIF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numIntervention").value("A-2026-701"));

        // 4. Filtre combiné Factures : exploitationId + statut
        postAndGetId("/api/bons-travail", """
                {"numBon":"BF-7001","dateUtilisation":"2026-08-10","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":5.00,"commune":"Saint-Yrieix","compteurDepart":600.0,"compteurRetour":605.0}
                """.formatted(gaecId, agriculteurId, tracteurDispoId));
        long factureId = postAndGetId("/api/factures/generer", """
                {"numFacture":"2026-0701","periodeFacture":"2026-08","dateEmission":"2026-09-05","exploitationId":%d}
                """.formatted(gaecId));

        mockMvc.perform(get("/api/factures")
                        .param("exploitationId", String.valueOf(gaecId))
                        .param("statut", "EMISE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/factures")
                        .param("exploitationId", String.valueOf(gaecId))
                        .param("statut", "PAYEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(put("/api/factures/" + factureId + "/payer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"datePaiement":"2026-09-15"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/factures")
                        .param("exploitationId", String.valueOf(gaecId))
                        .param("statut", "PAYEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void listeMaterielsDisponiblesSurUnCreneauEtRejetteDatesInvalides() throws Exception {
        long gaecId = postAndGetId("/api/exploitations", """
                {"siret":"87890123400055","raisonSociale":"GAEC Dispo","formeJuridique":"GAEC",
                 "adresseRue":"Les Châtaigniers","codePostal":"87500","ville":"Saint-Yrieix",
                 "dateAdhesion":"2022-01-01","nombrePartsSociales":15}
                """);
        long agriculteurId = postAndGetId("/api/exploitations/" + gaecId + "/membres", """
                {"nom":"Roux","prenom":"Antoine","telephoneMobile":"0655443322","email":"antoine.dispo@cuma.fr"}
                """);
        long catId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Moissonneuse Dispo","uniteFacturation":"HECTARE"}
                """);

        long matOccupeId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"MOI-80","designation":"Moissonneuse A","marque":"New Holland","modele":"CX5",
                 "dateAchat":"2022-01-01","prixAchat":180000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":250,"compteurHoraire":1000.0,"immatriculation":"DSP-080-AA"}
                """.formatted(catId, agriculteurId));

        postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"MOI-81","designation":"Moissonneuse B","marque":"Claas","modele":"Tucano",
                 "dateAchat":"2022-01-01","prixAchat":190000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":260,"compteurHoraire":900.0,"immatriculation":"DSP-081-BB"}
                """.formatted(catId, agriculteurId));

        long resaId = postAndGetId("/api/reservations", """
                {"numReservation":"R-8001","dateDebut":"2026-08-14T08:00:00","dateFin":"2026-08-14T20:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(matOccupeId, agriculteurId));
        mockMvc.perform(put("/api/reservations/" + resaId + "/confirmer"))
                .andExpect(status().isOk());

        // Créneau qui chevauche MOI-80 -> seule MOI-81 est disponible
        mockMvc.perform(get("/api/materiels/disponibles")
                        .param("debut", "2026-08-14T14:00:00")
                        .param("fin", "2026-08-15T12:00:00")
                        .param("categorieId", String.valueOf(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numInventaire").value("MOI-81"));

        // Créneau libre le lendemain -> les 2 moissonneuses sont disponibles
        mockMvc.perform(get("/api/materiels/disponibles")
                        .param("debut", "2026-08-15T08:00:00")
                        .param("fin", "2026-08-15T18:00:00")
                        .param("categorieId", String.valueOf(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Date de fin antérieure ou égale au début -> 400
        mockMvc.perform(get("/api/materiels/disponibles")
                        .param("debut", "2026-08-15T18:00:00")
                        .param("fin", "2026-08-15T08:00:00"))
                .andExpect(status().isBadRequest());
    }

    private long postAndGetId(String url, String body) throws Exception {
        MvcResult result = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
        int status = result.getResponse().getStatus();
        String responseBody = result.getResponse().getContentAsString();
        if (status != 201) {
            throw new AssertionError("Expected 201 for " + url + " but got " + status + " with body: " + responseBody);
        }
        JsonNode json = objectMapper.readTree(responseBody);
        return json.get("id").asLong();
    }
}
