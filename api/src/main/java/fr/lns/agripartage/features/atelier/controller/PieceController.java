package fr.lns.agripartage.features.atelier.controller;

import fr.lns.agripartage.features.atelier.dto.CreerPieceDTO;
import fr.lns.agripartage.features.atelier.dto.PieceDTO;
import fr.lns.agripartage.features.atelier.service.PieceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Pièces détachées", description = "Gestion du stock de pièces détachées (section 1.8)")
@RestController
@RequestMapping("/api/pieces")
public class PieceController {

    private final PieceService pieceService;

    public PieceController(PieceService pieceService) {
        this.pieceService = pieceService;
    }

    @Operation(summary = "Lister toutes les pièces détachées")
    @GetMapping
    public List<PieceDTO> lister() {
        return pieceService.lister();
    }

    @Operation(summary = "Consulter une pièce par son identifiant")
    @GetMapping("/{id}")
    public PieceDTO consulter(@PathVariable Long id) {
        return pieceService.consulter(id);
    }

    @Operation(summary = "Créer une nouvelle référence de pièce détachée")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PieceDTO creer(@Valid @RequestBody CreerPieceDTO dto) {
        return pieceService.creer(dto);
    }

    @Operation(summary = "Réapprovisionner le stock d'une pièce")
    @PutMapping("/{id}/reapprovisionner")
    public PieceDTO reapprovisionner(@PathVariable Long id, @RequestParam @Positive int quantite) {
        return pieceService.reapprovisionner(id, quantite);
    }
}
