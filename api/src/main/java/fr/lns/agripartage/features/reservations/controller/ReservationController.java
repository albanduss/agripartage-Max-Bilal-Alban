package fr.lns.agripartage.features.reservations.controller;

import fr.lns.agripartage.features.reservations.dto.CreerReservationDTO;
import fr.lns.agripartage.features.reservations.dto.ReservationDTO;
import fr.lns.agripartage.features.reservations.service.ReservationService;
import fr.lns.agripartage.model.enums.StatutReservation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Réservations", description = "Demandes, confirmations sans chevauchement et annulations (section 1.5)")
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Lister les réservations (filtres optionnels par matériel, exploitation ou statut)")
    @GetMapping
    public List<ReservationDTO> lister(
            @RequestParam(required = false) Long materielId,
            @RequestParam(required = false) Long exploitationId,
            @RequestParam(required = false) StatutReservation statut
    ) {
        return reservationService.lister(materielId, exploitationId, statut);
    }

    @Operation(summary = "Consulter une réservation par son identifiant")
    @GetMapping("/{id}")
    public ReservationDTO consulter(@PathVariable Long id) {
        return reservationService.consulter(id);
    }

    @Operation(summary = "Créer une demande de réservation")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDTO demander(@Valid @RequestBody CreerReservationDTO dto) {
        return reservationService.demander(dto);
    }

    @Operation(summary = "Confirmer une réservation (refuse si chevauchement ou matériel indisponible)")
    @PutMapping("/{id}/confirmer")
    public ReservationDTO confirmer(@PathVariable Long id) {
        return reservationService.confirmer(id);
    }

    @Operation(summary = "Annuler une réservation")
    @PutMapping("/{id}/annuler")
    public ReservationDTO annuler(@PathVariable Long id) {
        return reservationService.annuler(id);
    }
}
