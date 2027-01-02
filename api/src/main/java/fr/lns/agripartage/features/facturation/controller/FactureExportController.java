package fr.lns.agripartage.features.facturation.controller;

import fr.lns.agripartage.features.facturation.service.FactureExportService;
import fr.lns.agripartage.model.enums.StatutFacture;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@Tag(name = "Facturation", description = "Émission, génération mensuelle et suivi de paiement des factures (section 1.9)")
@RestController
@RequestMapping("/api/factures")
public class FactureExportController {

    private static final MediaType TEXT_CSV_UTF8 = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final FactureExportService factureExportService;

    public FactureExportController(FactureExportService factureExportService) {
        this.factureExportService = factureExportService;
    }

    @Operation(summary = "Exporter les factures au format CSV comptable (filtres optionnels par exploitation, statut ou période AAAA-MM)")
    @GetMapping(value = "/export-csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> exporterCsv(
            @RequestParam(required = false) Long exploitationId,
            @RequestParam(required = false) StatutFacture statut,
            @RequestParam(required = false) String periode
    ) {
        String csv = factureExportService.exporterCsv(exploitationId, statut, periode);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(TEXT_CSV_UTF8);
        headers.setContentDisposition(ContentDisposition.attachment().filename("factures-cuma.csv").build());
        return ResponseEntity.ok()
                .headers(headers)
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
