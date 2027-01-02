package fr.lns.agripartage.features.materiel.controller;

import fr.lns.agripartage.features.materiel.dto.CategorieMaterielDTO;
import fr.lns.agripartage.features.materiel.dto.CreerCategorieMaterielDTO;
import fr.lns.agripartage.features.materiel.dto.CreerTarifAnnuelDTO;
import fr.lns.agripartage.features.materiel.dto.TarifAnnuelDTO;
import fr.lns.agripartage.features.materiel.service.CategorieMaterielService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Catégories et Tarifs", description = "Gestion des catégories et des tarifs annuels (section 1.4)")
@RestController
@RequestMapping("/api/categories")
public class CategorieMaterielController {

    private final CategorieMaterielService categorieService;

    public CategorieMaterielController(CategorieMaterielService categorieService) {
        this.categorieService = categorieService;
    }

    @Operation(summary = "Lister toutes les catégories et leurs tarifs annuels")
    @GetMapping
    public List<CategorieMaterielDTO> lister() {
        return categorieService.lister();
    }

    @Operation(summary = "Consulter une catégorie par son identifiant")
    @GetMapping("/{id}")
    public CategorieMaterielDTO consulter(@PathVariable Long id) {
        return categorieService.consulter(id);
    }

    @Operation(summary = "Créer une nouvelle catégorie de matériel")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieMaterielDTO creer(@Valid @RequestBody CreerCategorieMaterielDTO dto) {
        return categorieService.creer(dto);
    }

    @Operation(summary = "Enregistrer le tarif annuel voté en AG")
    @PostMapping("/{id}/tarifs")
    @ResponseStatus(HttpStatus.CREATED)
    public TarifAnnuelDTO ajouterTarif(@PathVariable Long id, @Valid @RequestBody CreerTarifAnnuelDTO dto) {
        return categorieService.ajouterTarif(id, dto);
    }
}
