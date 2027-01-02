package fr.lns.agripartage.features.facturation.controller;

import fr.lns.agripartage.features.facturation.dto.CreerFactureDTO;
import fr.lns.agripartage.features.facturation.dto.FactureDTO;
import fr.lns.agripartage.features.facturation.dto.GenererFactureMensuelleDTO;
import fr.lns.agripartage.features.facturation.dto.PayerFactureDTO;
import fr.lns.agripartage.features.facturation.service.FactureService;
import fr.lns.agripartage.model.enums.StatutFacture;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Facturation", description = "Émission, génération mensuelle et suivi de paiement des factures (section 1.9)")
@RestController
@RequestMapping("/api/factures")
public class FactureController {

    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    @Operation(summary = "Lister les factures (filtres optionnels par exploitation ou statut)")
    @GetMapping
    public List<FactureDTO> lister(
            @RequestParam(required = false) Long exploitationId,
            @RequestParam(required = false) StatutFacture statut
    ) {
        return factureService.lister(exploitationId, statut);
    }

    @Operation(summary = "Consulter une facture par son identifiant")
    @GetMapping("/{id}")
    public FactureDTO consulter(@PathVariable Long id) {
        return factureService.consulter(id);
    }

    @Operation(summary = "Créer une facture avec des bons de travail et franchises sélectionnés")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FactureDTO creer(@Valid @RequestBody CreerFactureDTO dto) {
        return factureService.creer(dto);
    }

    @Operation(summary = "Générer automatiquement la facture mensuelle d'une exploitation")
    @PostMapping("/generer")
    @ResponseStatus(HttpStatus.CREATED)
    public FactureDTO genererMensuelle(@Valid @RequestBody GenererFactureMensuelleDTO dto) {
        return factureService.genererMensuelle(dto);
    }

    @Operation(summary = "Enregistrer le paiement d'une facture")
    @PutMapping("/{id}/payer")
    public FactureDTO marquerPayee(@PathVariable Long id, @Valid @RequestBody PayerFactureDTO dto) {
        return factureService.marquerPayee(id, dto);
    }

    @Operation(summary = "Passer une facture au statut EN_RETARD")
    @PutMapping("/{id}/retard")
    public FactureDTO marquerEnRetard(@PathVariable Long id) {
        return factureService.marquerEnRetard(id);
    }
}
