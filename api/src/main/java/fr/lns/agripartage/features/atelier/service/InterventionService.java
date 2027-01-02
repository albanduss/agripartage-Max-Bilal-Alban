package fr.lns.agripartage.features.atelier.service;

import fr.lns.agripartage.features.atelier.dto.AjouterPieceInterventionDTO;
import fr.lns.agripartage.features.atelier.dto.CreerInterventionDTO;
import fr.lns.agripartage.features.atelier.dto.InterventionDTO;
import fr.lns.agripartage.features.atelier.model.Intervention;
import fr.lns.agripartage.features.atelier.model.Piece;
import fr.lns.agripartage.features.atelier.repository.InterventionRepository;
import fr.lns.agripartage.model.enums.TypeIntervention;

import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.bons.service.BonDeTravailService;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.materiel.service.MaterielService;
import fr.lns.agripartage.features.bons.model.Salarie;
import fr.lns.agripartage.features.bons.service.SalarieService;
import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InterventionService {

    private final InterventionRepository interventionRepository;
    private final MaterielService materielService;
    private final SalarieService salarieService;
    private final BonDeTravailService bonDeTravailService;
    private final PieceService pieceService;

    public InterventionService(
            InterventionRepository interventionRepository,
            MaterielService materielService,
            SalarieService salarieService,
            BonDeTravailService bonDeTravailService,
            PieceService pieceService
    ) {
        this.interventionRepository = interventionRepository;
        this.materielService = materielService;
        this.salarieService = salarieService;
        this.bonDeTravailService = bonDeTravailService;
        this.pieceService = pieceService;
    }

    public List<InterventionDTO> lister(Long materielId, TypeIntervention type) {
        List<Intervention> interventions;
        if (materielId != null) {
            interventions = interventionRepository.findByMaterielIdOrderByDateInterventionDesc(materielId);
        } else if (type != null) {
            interventions = interventionRepository.findByTypeIntervention(type);
        } else {
            interventions = interventionRepository.findAll();
        }
        return interventions.stream()
                .filter(i -> type == null || i.getTypeIntervention() == type)
                .map(InterventionDTO::fromEntity)
                .toList();
    }

    public InterventionDTO consulter(Long id) {
        return InterventionDTO.fromEntity(trouverIntervention(id));
    }

    @Transactional
    public InterventionDTO creer(CreerInterventionDTO dto) {
        String num = dto.numIntervention().trim().toUpperCase();
        if (interventionRepository.existsByNumIntervention(num)) {
            throw new IllegalStateException("Une intervention avec cette référence existe déjà : " + num);
        }
        Materiel materiel = materielService.trouverMateriel(dto.materielId());
        Salarie mecanicien = salarieService.trouverSalarie(dto.mecanicienId());
        BonDeTravail bonOrigine = dto.bonOrigineId() != null
                ? bonDeTravailService.trouverBon(dto.bonOrigineId())
                : null;

        Intervention intervention = new Intervention(
                num,
                dto.dateIntervention(),
                dto.typeIntervention(),
                dto.dureeHeures(),
                dto.description(),
                materiel,
                mecanicien,
                bonOrigine,
                dto.montantFranchise()
        );
        return InterventionDTO.fromEntity(interventionRepository.save(intervention));
    }

    @Transactional
    public InterventionDTO ajouterPiece(Long interventionId, AjouterPieceInterventionDTO dto) {
        Intervention intervention = trouverIntervention(interventionId);
        Piece piece = pieceService.trouverPiece(dto.pieceId());
        intervention.ajouterPiece(piece, dto.quantiteUtilisee());
        return InterventionDTO.fromEntity(interventionRepository.saveAndFlush(intervention));
    }

    public Intervention trouverIntervention(Long id) {
        return interventionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Intervention introuvable : " + id));
    }
}
