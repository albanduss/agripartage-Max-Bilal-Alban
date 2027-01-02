package fr.lns.agripartage.features.bons.controller;

import fr.lns.agripartage.features.bons.dto.CreerSalarieDTO;
import fr.lns.agripartage.features.bons.dto.SalarieDTO;
import fr.lns.agripartage.features.bons.service.SalarieService;
import fr.lns.agripartage.model.enums.Poste;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Salariés", description = "Gestion des salariés de la CUMA (section 1.7)")
@RestController
@RequestMapping("/api/salaries")
public class SalarieController {

    private final SalarieService salarieService;

    public SalarieController(SalarieService salarieService) {
        this.salarieService = salarieService;
    }

    @Operation(summary = "Lister les salariés (filtre optionnel par poste)")
    @GetMapping
    public List<SalarieDTO> lister(@RequestParam(required = false) Poste poste) {
        return salarieService.lister(poste);
    }

    @Operation(summary = "Consulter un salarié par son identifiant")
    @GetMapping("/{id}")
    public SalarieDTO consulter(@PathVariable Long id) {
        return salarieService.consulter(id);
    }

    @Operation(summary = "Enregistrer un nouveau salarié")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalarieDTO creer(@Valid @RequestBody CreerSalarieDTO dto) {
        return salarieService.creer(dto);
    }
}
