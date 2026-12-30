package fr.lns.agripartage.facture;

import fr.lns.agripartage.atelier.Intervention;
import fr.lns.agripartage.atelier.InterventionRepository;
import fr.lns.agripartage.atelier.InterventionService;
import fr.lns.agripartage.atelier.TypeIntervention;
import fr.lns.agripartage.bondetravail.BonDeTravail;
import fr.lns.agripartage.bondetravail.BonDeTravailRepository;
import fr.lns.agripartage.bondetravail.BonDeTravailService;
import fr.lns.agripartage.exploitation.Exploitation;
import fr.lns.agripartage.exploitation.ExploitationService;
import fr.lns.agripartage.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FactureService {

    private final FactureRepository factureRepository;
    private final ExploitationService exploitationService;
    private final BonDeTravailService bonDeTravailService;
    private final InterventionService interventionService;
    private final BonDeTravailRepository bonDeTravailRepository;
    private final InterventionRepository interventionRepository;

    public FactureService(
            FactureRepository factureRepository,
            ExploitationService exploitationService,
            BonDeTravailService bonDeTravailService,
            InterventionService interventionService,
            BonDeTravailRepository bonDeTravailRepository,
            InterventionRepository interventionRepository
    ) {
        this.factureRepository = factureRepository;
        this.exploitationService = exploitationService;
        this.bonDeTravailService = bonDeTravailService;
        this.interventionService = interventionService;
        this.bonDeTravailRepository = bonDeTravailRepository;
        this.interventionRepository = interventionRepository;
    }

    public List<FactureDTO> lister(Long exploitationId, StatutFacture statut) {
        List<Facture> factures;
        if (exploitationId != null) {
            factures = factureRepository.findByExploitationIdOrderByDateEmissionDesc(exploitationId);
        } else if (statut != null) {
            factures = factureRepository.findByStatut(statut);
        } else {
            factures = factureRepository.findAll();
        }
        return factures.stream()
                .filter(f -> statut == null || f.getStatut() == statut)
                .map(FactureDTO::fromEntity)
                .toList();
    }

    public FactureDTO consulter(Long id) {
        return FactureDTO.fromEntity(trouverFacture(id));
    }

    @Transactional
    public FactureDTO creer(CreerFactureDTO dto) {
        verifierNumeroDisponible(dto.numFacture());
        Exploitation exploitation = exploitationService.trouverExploitation(dto.exploitationId());
        Facture facture = factureRepository.save(
                new Facture(dto.numFacture(), dto.periodeFacture(), dto.dateEmission(), exploitation));

        if (dto.bonDeTravailIds() != null) {
            for (Long bonId : dto.bonDeTravailIds()) {
                BonDeTravail bon = bonDeTravailService.trouverBon(bonId);
                facture.ajouterBon(bon);
            }
        }
        if (dto.interventionFranchiseIds() != null) {
            for (Long interventionId : dto.interventionFranchiseIds()) {
                Intervention intervention = interventionService.trouverIntervention(interventionId);
                facture.ajouterFranchise(intervention);
            }
        }
        return FactureDTO.fromEntity(factureRepository.saveAndFlush(facture));
    }

    @Transactional
    public FactureDTO genererMensuelle(GenererFactureMensuelleDTO dto) {
        verifierNumeroDisponible(dto.numFacture());
        Exploitation exploitation = exploitationService.trouverExploitation(dto.exploitationId());
        Facture facture = factureRepository.save(
                new Facture(dto.numFacture(), dto.periodeFacture(), dto.dateEmission(), exploitation));

        YearMonth periode = facture.getPeriodeYearMonth();
        LocalDate debut = periode.atDay(1);
        LocalDate fin = periode.atEndOfMonth();

        List<BonDeTravail> bonsNonFactures = bonDeTravailRepository
                .findByExploitationIdAndFactureIsNullAndDateUtilisationBetween(exploitation.getId(), debut, fin);
        for (BonDeTravail bon : bonsNonFactures) {
            facture.ajouterBon(bon);
        }

        List<Intervention> cassesNonFacturees = interventionRepository
                .findByTypeInterventionAndFactureIsNullAndBonOrigineExploitationId(
                        TypeIntervention.REPARATION_CASSE, exploitation.getId());
        for (Intervention casse : cassesNonFacturees) {
            if (casse.getMontantFranchise() != null && casse.getMontantFranchise().compareTo(BigDecimal.ZERO) > 0) {
                LocalDate dateRef = casse.getBonOrigine().getDateUtilisation();
                if (dateRef.getYear() == periode.getYear() && dateRef.getMonthValue() == periode.getMonthValue()) {
                    facture.ajouterFranchise(casse);
                }
            }
        }

        if (facture.getBons().isEmpty() && facture.getFranchises().isEmpty()) {
            throw new IllegalStateException("Aucun bon de travail ni franchise à facturer pour cette période.");
        }

        return FactureDTO.fromEntity(factureRepository.saveAndFlush(facture));
    }

    @Transactional
    public FactureDTO marquerPayee(Long id, PayerFactureDTO dto) {
        Facture facture = trouverFacture(id);
        facture.marquerPayee(dto.datePaiement());
        return FactureDTO.fromEntity(factureRepository.save(facture));
    }

    @Transactional
    public FactureDTO marquerEnRetard(Long id) {
        Facture facture = trouverFacture(id);
        facture.marquerEnRetard();
        return FactureDTO.fromEntity(factureRepository.save(facture));
    }

    public Facture trouverFacture(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facture introuvable : " + id));
    }

    private void verifierNumeroDisponible(String numFacture) {
        if (factureRepository.existsByNumFacture(numFacture)) {
            throw new IllegalStateException("Une facture avec ce numéro existe déjà : " + numFacture);
        }
    }
}
