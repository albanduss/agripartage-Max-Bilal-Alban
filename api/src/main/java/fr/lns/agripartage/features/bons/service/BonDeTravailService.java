package fr.lns.agripartage.features.bons.service;

import fr.lns.agripartage.features.bons.dto.BonDeTravailDTO;
import fr.lns.agripartage.features.bons.dto.CreerBonDeTravailDTO;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.bons.repository.BonDeTravailRepository;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.adherents.service.AgriculteurService;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.features.adherents.service.ExploitationService;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.materiel.service.MaterielService;
import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.features.reservations.service.ReservationService;
import fr.lns.agripartage.features.bons.model.Salarie;
import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BonDeTravailService {

    private final BonDeTravailRepository bonDeTravailRepository;
    private final ExploitationService exploitationService;
    private final AgriculteurService agriculteurService;
    private final MaterielService materielService;
    private final ReservationService reservationService;
    private final SalarieService salarieService;

    public BonDeTravailService(
            BonDeTravailRepository bonDeTravailRepository,
            ExploitationService exploitationService,
            AgriculteurService agriculteurService,
            MaterielService materielService,
            ReservationService reservationService,
            SalarieService salarieService
    ) {
        this.bonDeTravailRepository = bonDeTravailRepository;
        this.exploitationService = exploitationService;
        this.agriculteurService = agriculteurService;
        this.materielService = materielService;
        this.reservationService = reservationService;
        this.salarieService = salarieService;
    }

    public List<BonDeTravailDTO> lister(Long exploitationId, Long materielId) {
        return lister(exploitationId, materielId, null, null);
    }

    public List<BonDeTravailDTO> lister(Long exploitationId, Long materielId, Boolean nonFactures, String periode) {
        YearMonth mois = parserPeriode(periode);
        boolean seulementNonFactures = Boolean.TRUE.equals(nonFactures);

        List<BonDeTravail> bons;
        if (exploitationId != null && seulementNonFactures) {
            bons = bonDeTravailRepository.findByExploitationIdAndFactureIsNullOrderByDateUtilisationDesc(exploitationId);
        } else if (exploitationId != null) {
            bons = bonDeTravailRepository.findByExploitationIdOrderByDateUtilisationDesc(exploitationId);
        } else if (materielId != null) {
            bons = bonDeTravailRepository.findByMaterielIdOrderByDateUtilisationDesc(materielId);
        } else if (seulementNonFactures) {
            bons = bonDeTravailRepository.findByFactureIsNullOrderByDateUtilisationDesc();
        } else {
            bons = bonDeTravailRepository.findAll();
        }

        return bons.stream()
                .filter(b -> materielId == null || b.getMateriel().getId().equals(materielId))
                .filter(b -> !seulementNonFactures || b.getFacture() == null)
                .filter(b -> mois == null || YearMonth.from(b.getDateUtilisation()).equals(mois))
                .map(BonDeTravailDTO::fromEntity)
                .toList();
    }

    private YearMonth parserPeriode(String periode) {
        if (periode == null || periode.isBlank()) {
            return null;
        }
        try {
            return YearMonth.parse(periode.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Format de période invalide (attendu AAAA-MM) : " + periode);
        }
    }

    public BonDeTravailDTO consulter(Long id) {
        return BonDeTravailDTO.fromEntity(trouverBon(id));
    }

    @Transactional
    public BonDeTravailDTO creer(CreerBonDeTravailDTO dto) {
        String num = dto.numBon().trim().toUpperCase();
        if (bonDeTravailRepository.existsByNumBon(num)) {
            throw new IllegalStateException("Un bon de travail avec ce numéro existe déjà : " + num);
        }
        Exploitation exploitation = exploitationService.trouverExploitation(dto.exploitationId());
        Agriculteur auteur = agriculteurService.trouverAgriculteur(dto.auteurId());
        Materiel materiel = materielService.trouverMateriel(dto.materielId());
        Reservation reservation = dto.reservationId() != null
                ? reservationService.trouverReservation(dto.reservationId())
                : null;
        Salarie chauffeur = dto.chauffeurId() != null
                ? salarieService.trouverSalarie(dto.chauffeurId())
                : null;

        BonDeTravail bon = new BonDeTravail(
                num,
                dto.dateUtilisation(),
                exploitation,
                auteur,
                materiel,
                reservation,
                dto.quantiteRealisee(),
                dto.commune(),
                dto.observations(),
                dto.compteurDepart(),
                dto.compteurRetour(),
                chauffeur,
                dto.heuresChauffeur()
        );

        if (materiel instanceof Automoteur auto && dto.compteurRetour().compareTo(auto.getCompteurHoraire()) > 0) {
            auto.mettreAJourCompteur(dto.compteurRetour());
        }

        return BonDeTravailDTO.fromEntity(bonDeTravailRepository.save(bon));
    }

    public BonDeTravail trouverBon(Long id) {
        return bonDeTravailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bon de travail introuvable : " + id));
    }
}
