package fr.lns.agripartage.features.atelier.controller;

import fr.lns.agripartage.features.atelier.dto.AjouterPieceInterventionDTO;
import fr.lns.agripartage.features.atelier.dto.CreerInterventionDTO;
import fr.lns.agripartage.features.atelier.dto.InterventionDTO;
import fr.lns.agripartage.features.atelier.service.InterventionService;
import fr.lns.agripartage.model.enums.TypeIntervention;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Interventions d'atelier", description = "Suivi des entretiens et réparations (section 1.8)")
@RestController
@RequestMapping("/api/interventions")
public class InterventionController {

    private final InterventionService interventionService;

    public InterventionController(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @Operation(summary = "Lister les interventions (filtres optionnels par matériel ou type)")
    @GetMapping
    public List<InterventionDTO> lister(
            @RequestParam(required = false) Long materielId,
            @RequestParam(required = false) TypeIntervention type
    ) {
        return interventionService.lister(materielId, type);
    }

    @Operation(summary = "Consulter une intervention par son identifiant")
    @GetMapping("/{id}")
    public InterventionDTO consulter(@PathVariable Long id) {
        return interventionService.consulter(id);
    }

    @Operation(summary = "Créer une nouvelle fiche d'intervention d'atelier")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterventionDTO creer(@Valid @RequestBody CreerInterventionDTO dto) {
        return interventionService.creer(dto);
    }

    @Operation(summary = "Ajouter une pièce utilisée lors d'une intervention (décrémente le stock)")
    @PostMapping("/{id}/pieces")
    @ResponseStatus(HttpStatus.CREATED)
    public InterventionDTO ajouterPiece(@PathVariable Long id, @Valid @RequestBody AjouterPieceInterventionDTO dto) {
        return interventionService.ajouterPiece(id, dto);
    }
}
