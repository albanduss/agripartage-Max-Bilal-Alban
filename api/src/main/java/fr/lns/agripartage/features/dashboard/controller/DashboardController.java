package fr.lns.agripartage.features.dashboard.controller;

import fr.lns.agripartage.features.dashboard.dto.DashboardDTO;
import fr.lns.agripartage.features.dashboard.service.DashboardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tableau de bord", description = "Indicateurs clés d'activité, parc matériel, stocks et facturation de la CUMA")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "Consulter la synthèse globale de la CUMA (indicateurs et alertes stock bas)")
    @GetMapping
    public DashboardDTO getSynthese(@RequestParam(defaultValue = "2") int seuilStockBas) {
        return dashboardService.getSynthese(seuilStockBas);
    }
}
