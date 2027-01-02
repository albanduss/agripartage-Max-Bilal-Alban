package fr.lns.agripartage.features.adherents.controller;

import fr.lns.agripartage.features.adherents.dto.AgriculteurDTO;
import fr.lns.agripartage.features.adherents.service.AgriculteurService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Agriculteurs", description = "Consultation des agriculteurs rattachés aux exploitations (section 1.2)")
@RestController
@RequestMapping("/api/agriculteurs")
public class AgriculteurController {

    private final AgriculteurService agriculteurService;

    public AgriculteurController(AgriculteurService agriculteurService) {
        this.agriculteurService = agriculteurService;
    }

    @Operation(summary = "Lister les agriculteurs (filtre optionnel par exploitation)")
    @GetMapping
    public List<AgriculteurDTO> lister(@RequestParam(required = false) Long exploitationId) {
        return agriculteurService.lister(exploitationId);
    }

    @Operation(summary = "Consulter un agriculteur par son identifiant")
    @GetMapping("/{id}")
    public AgriculteurDTO consulter(@PathVariable Long id) {
        return agriculteurService.consulter(id);
    }
}
