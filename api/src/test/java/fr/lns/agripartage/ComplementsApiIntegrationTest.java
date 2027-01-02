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
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ComplementsApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listeMembresExploitationEtRetourne404SiExploitationInconnue() throws Exception {
        long exploitationId = postAndGetId("/api/exploitations", """
                {"siret":"83456789000011","raisonSociale":"GAEC Membres Test","formeJuridique":"GAEC",
                 "adresseRue":"Route de Limoges","codePostal":"87500","ville":"Saint-Yrieix",
                 "dateAdhesion":"2023-03-01","nombrePartsSociales":20}
                """);

        postAndGetId("/api/exploitations/" + exploitationId + "/membres", """
                {"nom":"Durand","prenom":"Luc","telephoneMobile":"0611223344","email":"luc.membres@cuma.fr"}
                """);
        postAndGetId("/api/exploitations/" + exploitationId + "/membres", """
                {"nom":"Durand","prenom":"Claire","telephoneMobile":"0655667788","email":"claire.membres@cuma.fr"}
                """);

        mockMvc.perform(get("/api/exploitations/" + exploitationId + "/membres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].exploitationId").value(exploitationId));

        mockMvc.perform(get("/api/exploitations/999999/membres"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reapprovisionnePieceEtRejetteQuantiteInvalide() throws Exception {
        long pieceId = postAndGetId("/api/pieces", """
                {"referenceFournisseur":"FIL-9001","libellePiece":"Filtre hydraulique","prixUnitairePiece":42.50,"quantiteStock":3}
                """);

        mockMvc.perform(put("/api/pieces/" + pieceId + "/reapprovisionner")
                        .param("quantite", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantiteStock").value(8));

        mockMvc.perform(put("/api/pieces/" + pieceId + "/reapprovisionner")
                        .param("quantite", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/pieces/999999/reapprovisionner")
                        .param("quantite", "2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtreBonsNonFacturesParExploitationEtPeriode() throws Exception {
        long gaecId = postAndGetId("/api/exploitations", """
                {"siret":"84567890100022","raisonSociale":"GAEC Bons Filtre","formeJuridique":"GAEC",
                 "adresseRue":"Chemin Vert","codePostal":"87500","ville":"Coussac-Bonneval",
                 "dateAdhesion":"2022-01-10","nombrePartsSociales":18}
                """);
        long agriculteurId = postAndGetId("/api/exploitations/" + gaecId + "/membres", """
                {"nom":"Martin","prenom":"Paul","telephoneMobile":"0622334455","email":"paul.bons@cuma.fr"}
                """);

        long catId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Télescopique Filtre","uniteFacturation":"HEURE"}
                """);
        mockMvc.perform(post("/api/categories/" + catId + "/tarifs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"anneeTarif":2026,"tarifHt":25.00}
                                """))
                .andExpect(status().isCreated());

        long matId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TEL-99","designation":"Télescopique Test","marque":"Manitou","modele":"MLT",
                 "dateAchat":"2022-06-01","prixAchat":65000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":120,"compteurHoraire":500.0,"immatriculation":"TST-999-AA"}
                """.formatted(catId, agriculteurId));

        postAndGetId("/api/bons-travail", """
                {"numBon":"BF-0801","dateUtilisation":"2026-08-10","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":4.00,"commune":"Saint-Yrieix","compteurDepart":500.0,"compteurRetour":504.0}
                """.formatted(gaecId, agriculteurId, matId));

        postAndGetId("/api/bons-travail", """
                {"numBon":"BF-0901","dateUtilisation":"2026-09-03","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":3.00,"commune":"Saint-Yrieix","compteurDepart":504.0,"compteurRetour":507.0}
                """.formatted(gaecId, agriculteurId, matId));

        // Avant facturation : 2 bons non facturés au total pour le GAEC, dont 1 en août 2026
        mockMvc.perform(get("/api/bons-travail")
                        .param("nonFactures", "true")
                        .param("exploitationId", String.valueOf(gaecId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/bons-travail")
                        .param("nonFactures", "true")
                        .param("exploitationId", String.valueOf(gaecId))
                        .param("periode", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numBon").value("BF-0801"));

        // Facturation du mois d'août 2026
        postAndGetId("/api/factures/generer", """
                {"numFacture":"2026-0991","periodeFacture":"2026-08","dateEmission":"2026-09-05","exploitationId":%d}
                """.formatted(gaecId));

        // Après facturation d'août : seul le bon de septembre reste non facturé
        mockMvc.perform(get("/api/bons-travail")
                        .param("nonFactures", "true")
                        .param("exploitationId", String.valueOf(gaecId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numBon").value("BF-0901"));

        mockMvc.perform(get("/api/bons-travail")
                        .param("nonFactures", "true")
                        .param("exploitationId", String.valueOf(gaecId))
                        .param("periode", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Période mal formée -> 400 Bad Request
        mockMvc.perform(get("/api/bons-travail")
                        .param("periode", "2026-99"))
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
