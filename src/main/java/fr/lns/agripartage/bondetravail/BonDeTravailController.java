package fr.lns.agripartage.bondetravail;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Bons de travail", description = "Saisie et consultation des bons d'utilisation réelle (section 1.6)")
@RestController
@RequestMapping("/api/bons-travail")
public class BonDeTravailController {

    private final BonDeTravailService bonDeTravailService;

    public BonDeTravailController(BonDeTravailService bonDeTravailService) {
        this.bonDeTravailService = bonDeTravailService;
    }

    @Operation(summary = "Lister les bons de travail (filtres optionnels par exploitation ou matériel)")
    @GetMapping
    public List<BonDeTravailDTO> lister(
            @RequestParam(required = false) Long exploitationId,
            @RequestParam(required = false) Long materielId
    ) {
        return bonDeTravailService.lister(exploitationId, materielId);
    }

    @Operation(summary = "Consulter un bon de travail par son identifiant")
    @GetMapping("/{id}")
    public BonDeTravailDTO consulter(@PathVariable Long id) {
        return bonDeTravailService.consulter(id);
    }

    @Operation(summary = "Enregistrer un bon de travail (avec ou sans réservation/chauffeur)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BonDeTravailDTO creer(@Valid @RequestBody CreerBonDeTravailDTO dto) {
        return bonDeTravailService.creer(dto);
    }
}
