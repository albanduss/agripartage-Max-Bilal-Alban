package fr.lns.agripartage.features.materiel.controller;

import fr.lns.agripartage.features.materiel.dto.ChangerEtatMaterielDTO;
import fr.lns.agripartage.features.materiel.dto.CreerAutomoteurDTO;
import fr.lns.agripartage.features.materiel.dto.CreerOutilAtteleDTO;
import fr.lns.agripartage.features.materiel.dto.MaterielDTO;
import fr.lns.agripartage.features.materiel.service.MaterielService;
import fr.lns.agripartage.model.enums.EtatMateriel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "Matériels", description = "Gestion du parc matériel (automoteurs et outils attelés - section 1.3)")
@RestController
@RequestMapping("/api/materiels")
public class MaterielController {

    private final MaterielService materielService;

    public MaterielController(MaterielService materielService) {
        this.materielService = materielService;
    }

    @Operation(summary = "Lister les matériels (filtres optionnels par état ou catégorie)")
    @GetMapping
    public List<MaterielDTO> lister(
            @RequestParam(required = false) EtatMateriel etat,
            @RequestParam(required = false) Long categorieId
    ) {
        return materielService.lister(etat, categorieId);
    }

    @Operation(summary = "Lister les matériels disponibles (sans chevauchement confirmé) sur un créneau donné")
    @GetMapping("/disponibles")
    public List<MaterielDTO> listerDisponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin,
            @RequestParam(required = false) Long categorieId
    ) {
        return materielService.listerDisponibles(debut, fin, categorieId);
    }

    @Operation(summary = "Consulter un matériel par son identifiant")
    @GetMapping("/{id}")
    public MaterielDTO consulter(@PathVariable Long id) {
        return materielService.consulter(id);
    }

    @Operation(summary = "Ajouter un matériel automoteur au parc")
    @PostMapping("/automoteurs")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterielDTO creerAutomoteur(@Valid @RequestBody CreerAutomoteurDTO dto) {
        return materielService.creerAutomoteur(dto);
    }

    @Operation(summary = "Ajouter un outil attelé au parc")
    @PostMapping("/outils-atteles")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterielDTO creerOutilAttele(@Valid @RequestBody CreerOutilAtteleDTO dto) {
        return materielService.creerOutilAttele(dto);
    }

    @Operation(summary = "Modifier l'état d'un matériel")
    @PutMapping("/{id}/etat")
    public MaterielDTO changerEtat(@PathVariable Long id, @Valid @RequestBody ChangerEtatMaterielDTO dto) {
        return materielService.changerEtat(id, dto);
    }

    @Operation(summary = "Calculer le coût annuel des pièces d'entretien d'un matériel")
    @GetMapping("/{id}/cout-entretien")
    public Map<String, Object> coutEntretien(@PathVariable Long id, @RequestParam int annee) {
        BigDecimal cout = materielService.coutEntretien(id, annee);
        return Map.of("materielId", id, "annee", annee, "coutPieces", cout);
    }
}
