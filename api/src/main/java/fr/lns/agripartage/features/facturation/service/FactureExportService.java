package fr.lns.agripartage.features.facturation.service;

import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.features.facturation.repository.FactureRepository;
import fr.lns.agripartage.model.enums.StatutFacture;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FactureExportService {

    private static final String HEADER = "num_facture;periode;date_emission;date_echeance;statut;date_paiement;siret;exploitation;total_ht;tva;total_ttc";

    private final FactureRepository factureRepository;

    public FactureExportService(FactureRepository factureRepository) {
        this.factureRepository = factureRepository;
    }

    public String exporterCsv(Long exploitationId, StatutFacture statut, String periode) {
        String periodeNormalisee = validerPeriode(periode);

        List<Facture> factures = factureRepository.findAll().stream()
                .filter(f -> exploitationId == null || f.getExploitation().getId().equals(exploitationId))
                .filter(f -> statut == null || f.getStatut() == statut)
                .filter(f -> periodeNormalisee == null || f.getPeriodeFacture().equals(periodeNormalisee))
                .sorted(Comparator.comparing(Facture::getDateEmission).reversed()
                        .thenComparing(Facture::getNumFacture))
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append('\n');
        for (Facture f : factures) {
            sb.append(echapperCsv(f.getNumFacture())).append(';')
                    .append(echapperCsv(f.getPeriodeFacture())).append(';')
                    .append(f.getDateEmission()).append(';')
                    .append(f.getDateEcheance()).append(';')
                    .append(f.getStatut()).append(';')
                    .append(f.getDatePaiement() != null ? f.getDatePaiement() : "").append(';')
                    .append(echapperCsv(f.getExploitation().getSiret())).append(';')
                    .append(echapperCsv(f.getExploitation().getRaisonSociale())).append(';')
                    .append(f.totalHT().toPlainString()).append(';')
                    .append(f.montantTVA().toPlainString()).append(';')
                    .append(f.totalTTC().toPlainString()).append('\n');
        }
        return sb.toString();
    }

    private String validerPeriode(String periode) {
        if (periode == null || periode.isBlank()) {
            return null;
        }
        try {
            return YearMonth.parse(periode.trim()).toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Format de période invalide (attendu AAAA-MM) : " + periode);
        }
    }

    public static String echapperCsv(String valeur) {
        if (valeur == null) {
            return "";
        }
        String nettoye = valeur;
        if (!nettoye.isEmpty()) {
            char premier = nettoye.charAt(0);
            if (premier == '=' || premier == '+' || premier == '-' || premier == '@') {
                nettoye = "'" + nettoye;
            }
        }
        if (nettoye.contains(";") || nettoye.contains("\"") || nettoye.contains("\n") || nettoye.contains("\r")) {
            return "\"" + nettoye.replace("\"", "\"\"") + "\"";
        }
        return nettoye;
    }
}
