package fr.lns.agripartage.features.dashboard;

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
class DashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void calculeIndicateursEtAlertesStockBas() throws Exception {
        long gaecId = postAndGetId("/api/exploitations", """
                {"siret":"85678901200033","raisonSociale":"GAEC Dashboard","formeJuridique":"GAEC",
                 "adresseRue":"Route du Moulin","codePostal":"87500","ville":"Saint-Yrieix",
                 "dateAdhesion":"2023-01-15","nombrePartsSociales":30}
                """);
        long agriculteurId = postAndGetId("/api/exploitations/" + gaecId + "/membres", """
                {"nom":"Lenoir","prenom":"Marc","telephoneMobile":"0633445566","email":"marc.dashboard@cuma.fr"}
                """);
        postAndGetId("/api/salaries", """
                {"matricule":"S90","nomSalarie":"Bernard","prenomSalarie":"Luc","dateEmbauche":"2021-03-01",
                 "poste":"MECANICIEN_ATELIER","tauxHoraire":30.00}
                """);

        long catId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Tracteur Dashboard","uniteFacturation":"HEURE"}
                """);
        mockMvc.perform(post("/api/categories/" + catId + "/tarifs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"anneeTarif":2026,"tarifHt":32.00}
                                """))
                .andExpect(status().isCreated());

        long matDispoId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TRA-80","designation":"Tracteur 140ch","marque":"John Deere","modele":"6140",
                 "dateAchat":"2022-02-01","prixAchat":95000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":140,"compteurHoraire":800.0,"immatriculation":"DSH-080-AA"}
                """.formatted(catId, agriculteurId));

        long matPanneId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TRA-81","designation":"Tracteur 150ch","marque":"Fendt","modele":"515",
                 "dateAchat":"2021-05-01","prixAchat":110000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":150,"compteurHoraire":1200.0,"immatriculation":"DSH-081-BB"}
                """.formatted(catId, agriculteurId));

        mockMvc.perform(put("/api/materiels/" + matPanneId + "/etat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"etat":"EN_PANNE"}
                                """))
                .andExpect(status().isOk());

        long resaConfirmeeId = postAndGetId("/api/reservations", """
                {"numReservation":"R-9001","dateDebut":"2026-08-01T08:00:00","dateFin":"2026-08-01T18:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(matDispoId, agriculteurId));
        mockMvc.perform(put("/api/reservations/" + resaConfirmeeId + "/confirmer"))
                .andExpect(status().isOk());

        postAndGetId("/api/reservations", """
                {"numReservation":"R-9002","dateDebut":"2026-08-05T08:00:00","dateFin":"2026-08-05T18:00:00",
                 "materielId":%d,"demandeurId":%d}
                """.formatted(matDispoId, agriculteurId));

        // 2 bons : un en août (sera facturé), un en septembre (restera non facturé)
        postAndGetId("/api/bons-travail", """
                {"numBon":"BD-0801","dateUtilisation":"2026-08-01","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":10.00,"commune":"Saint-Yrieix","compteurDepart":800.0,"compteurRetour":810.0}
                """.formatted(gaecId, agriculteurId, matDispoId));
        postAndGetId("/api/bons-travail", """
                {"numBon":"BD-0901","dateUtilisation":"2026-09-02","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":5.00,"commune":"Saint-Yrieix","compteurDepart":810.0,"compteurRetour":815.0}
                """.formatted(gaecId, agriculteurId, matDispoId));

        // Facture de 10h x 32€ HT = 320€ HT -> 384€ TTC (statut EMISE -> impayée)
        postAndGetId("/api/factures/generer", """
                {"numFacture":"2026-0881","periodeFacture":"2026-08","dateEmission":"2026-09-05","exploitationId":%d}
                """.formatted(gaecId));

        // Pièces : 1 en stock bas (1), 1 en stock normal (10)
        postAndGetId("/api/pieces", """
                {"referenceFournisseur":"DSH-BAS-01","libellePiece":"Courroie alternateur","prixUnitairePiece":35.00,"quantiteStock":1}
                """);
        postAndGetId("/api/pieces", """
                {"referenceFournisseur":"DSH-OK-01","libellePiece":"Boulon M12","prixUnitairePiece":2.50,"quantiteStock":10}
                """);

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nbExploitations").value(1))
                .andExpect(jsonPath("$.nbAgriculteurs").value(1))
                .andExpect(jsonPath("$.nbSalaries").value(1))
                .andExpect(jsonPath("$.nbMaterielsTotal").value(2))
                .andExpect(jsonPath("$.nbMaterielsDisponibles").value(1))
                .andExpect(jsonPath("$.nbMaterielsEnPanne").value(1))
                .andExpect(jsonPath("$.nbReservationsDemandees").value(1))
                .andExpect(jsonPath("$.nbReservationsConfirmees").value(1))
                .andExpect(jsonPath("$.nbBonsTravailTotal").value(2))
                .andExpect(jsonPath("$.nbBonsNonFactures").value(1))
                .andExpect(jsonPath("$.nbFacturesEmises").value(1))
                .andExpect(jsonPath("$.nbFacturesPayees").value(0))
                .andExpect(jsonPath("$.montantTotalFactureTTC").value(384.00))
                .andExpect(jsonPath("$.montantImpayeTTC").value(384.00))
                .andExpect(jsonPath("$.seuilStockBas").value(2))
                .andExpect(jsonPath("$.piecesStockBas", hasSize(1)))
                .andExpect(jsonPath("$.piecesStockBas[0].referenceFournisseur").value("DSH-BAS-01"));
    }

    @Test
    void rejetteSeuilStockBasNegatif() throws Exception {
        mockMvc.perform(get("/api/dashboard").param("seuilStockBas", "-1"))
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
