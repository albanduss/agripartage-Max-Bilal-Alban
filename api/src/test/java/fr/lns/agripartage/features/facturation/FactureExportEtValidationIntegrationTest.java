package fr.lns.agripartage.features.facturation;

import fr.lns.agripartage.features.facturation.service.FactureExportService;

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

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
@Transactional
class FactureExportEtValidationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void exporteFacturesAuFormatCsvAvecFiltresEtProtectionFormules() throws Exception {
        long gaecId = postAndGetId("/api/exploitations", """
                {"siret":"88901234500066","raisonSociale":"GAEC Export CSV","formeJuridique":"GAEC",
                 "adresseRue":"Route de Nexon","codePostal":"87500","ville":"Saint-Yrieix",
                 "dateAdhesion":"2022-01-01","nombrePartsSociales":20}
                """);
        long agriculteurId = postAndGetId("/api/exploitations/" + gaecId + "/membres", """
                {"nom":"Gauthier","prenom":"Sophie","telephoneMobile":"0666778899","email":"sophie.csv@cuma.fr"}
                """);
        long catId = postAndGetId("/api/categories", """
                {"libelleCategorie":"Télescopique CSV","uniteFacturation":"HEURE"}
                """);
        mockMvc.perform(post("/api/categories/" + catId + "/tarifs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"anneeTarif":2026,"tarifHt":25.00}
                                """))
                .andExpect(status().isCreated());

        long matId = postAndGetId("/api/materiels/automoteurs", """
                {"numInventaire":"TEL-60","designation":"Télescopique CSV","marque":"Manitou","modele":"MLT",
                 "dateAchat":"2022-01-01","prixAchat":70000.00,"categorieId":%d,"responsableId":%d,
                 "puissanceCh":120,"compteurHoraire":400.0,"immatriculation":"CSV-060-AA"}
                """.formatted(catId, agriculteurId));

        postAndGetId("/api/bons-travail", """
                {"numBon":"CSV-0801","dateUtilisation":"2026-08-15","exploitationId":%d,"auteurId":%d,"materielId":%d,
                 "quantiteRealisee":4.00,"commune":"Saint-Yrieix","compteurDepart":400.0,"compteurRetour":404.0}
                """.formatted(gaecId, agriculteurId, matId));

        postAndGetId("/api/factures/generer", """
                {"numFacture":"2026-0601","periodeFacture":"2026-08","dateEmission":"2026-09-05","exploitationId":%d}
                """.formatted(gaecId));

        mockMvc.perform(get("/api/factures/export-csv")
                        .param("periode", "2026-08")
                        .param("statut", "EMISE"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("factures-cuma.csv")))
                .andExpect(content().contentType("text/csv;charset=UTF-8"))
                .andExpect(content().string(containsString("num_facture;periode;date_emission;date_echeance;statut;date_paiement;siret;exploitation;total_ht;tva;total_ttc")))
                .andExpect(content().string(containsString("2026-0601;2026-08;2026-09-05;2026-10-05;EMISE;;88901234500066;GAEC Export CSV;100.00;20.00;120.00")));

        // Période invalide -> 400 structuré
        mockMvc.perform(get("/api/factures/export-csv").param("periode", "2026-13"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Protection anti-injection de formules CSV
        assertEquals("'=CMD()", FactureExportService.echapperCsv("=CMD()"));
        assertEquals("\"GAEC; \"\"Test\"\"\"", FactureExportService.echapperCsv("GAEC; \"Test\""));
    }

    @Test
    void normaliseErreurs400SurParametresInvalidesOuManquants() throws Exception {
        // Enum invalide -> 400 avec ApiErrorResponse
        mockMvc.perform(get("/api/materiels").param("etat", "ETAT_INCONNU"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Paramètre invalide"))
                .andExpect(jsonPath("$.message", containsString("etat")));

        // Paramètre obligatoire manquant -> 400 avec ApiErrorResponse
        mockMvc.perform(get("/api/materiels/1/cout-entretien"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Paramètre manquant"))
                .andExpect(jsonPath("$.message", containsString("annee")));

        // Validation @Positive sur @RequestParam -> 400 avec ApiErrorResponse
        mockMvc.perform(put("/api/pieces/1/reapprovisionner").param("quantite", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Erreur de validation"));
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
