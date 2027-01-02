package fr.lns.agripartage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void exposeDocumentationOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", containsString("AgriPartage")));
    }

    @Test
    void autoriseRequetePreflightCorsPourFrontWeb() throws Exception {
        mockMvc.perform(options("/api/exploitations")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void rejetteRequeteInvalideAvec400EtRessourceInconnueAvec404() throws Exception {
        String siretInvalide = """
                {
                  "siret": "123",
                  "raisonSociale": "GAEC Invalide",
                  "formeJuridique": "GAEC",
                  "adresseRue": "Rue A",
                  "codePostal": "87000",
                  "ville": "Limoges",
                  "dateAdhesion": "2024-01-10",
                  "nombrePartsSociales": 10
                }
                """;
        mockMvc.perform(post("/api/exploitations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(siretInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.siret").exists());

        mockMvc.perform(get("/api/exploitations/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void executeWorkflowCompletDeReservationBonAtelierEtFacturation() throws Exception {
        long gaecId = postAndGetId("/api/exploitations", """
                {"siret":"81234567800099","raisonSociale":"GAEC Test API","formeJuridique":"GAEC",
                 "adresseRue":"Les Chênes","codePostal":"87500","ville":"Coussac-Bonneval",
                 "dateAdhesion":"2020-01-15","nombrePartsSociales":25}
                """);
        long jeanId = postAndGetId("/api/exploitations/" + gaecId + "/membres", """
                {"nom":"Peyrat","prenom":"Jean","telephoneMobile":"0601020304","email":"jean.api@cuma.fr"}
                """);
        mockMvc.perform(put("/api/exploitations/" + gaecId + "/representant/" + jeanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.representantId").value(jeanId));

        long earlId = postAndGetId("/api/exploitations", """
                {"siret":"82345678900099","raisonSociale":"EARL API","formeJuridique":"EARL",
                 "adresseRue":"Le Bourg","codePostal":"87500","ville":"Saint-Yrieix",
                 "dateAdhesion":"2021-02-01","nombrePartsSociales":15}
                """);
        long pierreId = postAndGetId("/api/exploitations/" + earlId + "/membres", """
                {"nom":"Mazaud","prenom":"Pierre","telephoneMobile":"0605060708","email":"pierre.api@cuma.fr"}
                """);

        long catMoiId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Moissonneuse API","uniteFacturation":"HECTARE"}
                """);
        mockMvc.perform(post("/api/categories/" + catMoiId + "/tarifs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"anneeTarif":2026,"tarifHt":138.00}
                                """))
                .andExpect(status().isCreated());

        long catTelId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Télescopique API","uniteFacturation":"HEURE"}
                """);
        mockMvc.perform(post("/api/categories/" + catTelId + "/tarifs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"anneeTarif":2026,"tarifHt":23.00}
                                """))
                .andExpect(status().isCreated());

        long moiId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"MOI-01","designation":"Moissonneuse CX5.80","marque":"New Holland","modele":"CX5.80",
                 "dateAchat":"2022-05-01","prixAchat":185000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":258,"compteurHoraire":2314.5,"immatriculation":"API-123-AA"}
                """.formatted(catMoiId, jeanId));

        long telId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TEL-02","designation":"Télescopique MLT 635","marque":"Manitou","modele":"MLT 635",
                 "dateAchat":"2021-04-01","prixAchat":72000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":130,"compteurHoraire":1200.0,"immatriculation":"API-456-BB"}
                """.formatted(catTelId, jeanId));

        long resa1Id = postAndGetId("/api/reservations", """
                {"numReservation":"R-0387","dateDebut":"2026-08-13T07:00:00","dateFin":"2026-08-14T20:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(moiId, jeanId));
        long resa2Id = postAndGetId("/api/reservations", """
                {"numReservation":"R-0388","dateDebut":"2026-08-14T14:00:00","dateFin":"2026-08-15T20:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(moiId, pierreId));

        mockMvc.perform(put("/api/reservations/" + resa1Id + "/confirmer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutReservation").value("CONFIRMEE"));
        mockMvc.perform(put("/api/reservations/" + resa2Id + "/confirmer"))
                .andExpect(status().isConflict());

        long chauffeurId = postAndGetId("/api/salaries", """
                {"matricule":"S02","nomSalarie":"Brousse","prenomSalarie":"Thomas","dateEmbauche":"2019-04-01",
                 "poste":"CHAUFFEUR_MECANICIEN","tauxHoraire":31.00}
                """);
        long mecanoId = postAndGetId("/api/salaries", """
                {"matricule":"S03","nomSalarie":"Faure","prenomSalarie":"Kévin","dateEmbauche":"2020-02-01",
                 "poste":"MECANICIEN_ATELIER","tauxHoraire":29.00}
                """);

        postAndGetId("/api/bons-travail", """
                {"numBon":"0405","dateUtilisation":"2026-08-12","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":6.00,"commune":"Coussac-Bonneval","compteurDepart":1200.0,"compteurRetour":1206.0}
                """.formatted(gaecId, jeanId, telId));

        long bon0412Id = postAndGetId("/api/bons-travail", """
                {"numBon":"0412","dateUtilisation":"2026-08-14","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "reservationId":%d,"quantiteRealisee":18.50,"commune":"Coussac-Bonneval",
                 "observations":"Bruit au batteur","compteurDepart":2314.5,"compteurRetour":2323.0,
                 "chauffeurId":%d,"heuresChauffeur":8.50}
                """.formatted(gaecId, jeanId, moiId, resa1Id, chauffeurId));

        long pieceId = postAndGetId("/api/pieces", """
                {"referenceFournisseur":"84455012","libellePiece":"Courroie batteur","prixUnitairePiece":186.40,"quantiteStock":4}
                """);
        long intervId = postAndGetId("/api/interventions", """
                {"numIntervention":"A-2026-087","dateIntervention":"2026-08-16","typeIntervention":"REPARATION_CASSE","dureeHeures":3.50,
                 "description":"Remplacement courroie","materielId":%d,"mecanicienId":%d,
                 "bonOrigineId":%d,"montantFranchise":150.00}
                """.formatted(moiId, mecanoId, bon0412Id));

        mockMvc.perform(post("/api/interventions/" + intervId + "/pieces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pieceId":%d,"quantiteUtilisee":1}
                                """.formatted(pieceId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.coutPieces").value(186.40));

        long factureId = postAndGetId("/api/factures/generer", """
                {"numFacture":"2026-0214","periodeFacture":"2026-08","dateEmission":"2026-09-05","exploitationId":%d}
                """.formatted(gaecId));

        mockMvc.perform(get("/api/factures/" + factureId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHT").value(3104.50))
                .andExpect(jsonPath("$.totalTTC").value(3725.40));

        mockMvc.perform(put("/api/factures/" + factureId + "/payer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"datePaiement":"2026-09-28"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PAYEE"));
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
