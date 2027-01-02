package fr.lns.agripartage.features.materiel.service;

import fr.lns.agripartage.features.materiel.dto.ChangerEtatMaterielDTO;
import fr.lns.agripartage.features.materiel.dto.CreerAutomoteurDTO;
import fr.lns.agripartage.features.materiel.dto.CreerOutilAtteleDTO;
import fr.lns.agripartage.features.materiel.dto.MaterielDTO;
import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import fr.lns.agripartage.features.materiel.repository.MaterielRepository;
import fr.lns.agripartage.model.enums.EtatMateriel;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.adherents.service.AgriculteurService;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.features.reservations.repository.ReservationRepository;
import fr.lns.agripartage.model.enums.StatutReservation;
import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MaterielService {

    private final MaterielRepository materielRepository;
    private final CategorieMaterielService categorieService;
    private final AgriculteurService agriculteurService;
    private final ReservationRepository reservationRepository;

    public MaterielService(
            MaterielRepository materielRepository,
            CategorieMaterielService categorieService,
            AgriculteurService agriculteurService,
            ReservationRepository reservationRepository
    ) {
        this.materielRepository = materielRepository;
        this.categorieService = categorieService;
        this.agriculteurService = agriculteurService;
        this.reservationRepository = reservationRepository;
    }

    public List<MaterielDTO> lister(EtatMateriel etat, Long categorieId) {
        List<Materiel> materiels;
        if (etat != null) {
            materiels = materielRepository.findByEtat(etat);
        } else if (categorieId != null) {
            materiels = materielRepository.findByCategorieId(categorieId);
        } else {
            materiels = materielRepository.findAll();
        }
        return materiels.stream()
                .filter(m -> categorieId == null || m.getCategorie().getId().equals(categorieId))
                .map(MaterielDTO::fromEntity)
                .toList();
    }

    public List<MaterielDTO> listerDisponibles(LocalDateTime debut, LocalDateTime fin, Long categorieId) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new IllegalArgumentException("La date de fin doit être strictement postérieure à la date de début.");
        }
        Set<Long> materielsOccupes = reservationRepository.findByStatutReservation(StatutReservation.CONFIRMEE).stream()
                .filter(r -> debut.isBefore(r.getDateFin()) && r.getDateDebut().isBefore(fin))
                .map(r -> r.getMateriel().getId())
                .collect(Collectors.toSet());

        return materielRepository.findByEtat(EtatMateriel.DISPONIBLE).stream()
                .filter(m -> categorieId == null || m.getCategorie().getId().equals(categorieId))
                .filter(m -> !materielsOccupes.contains(m.getId()))
                .map(MaterielDTO::fromEntity)
                .toList();
    }

    public MaterielDTO consulter(Long id) {
        return MaterielDTO.fromEntity(trouverMateriel(id));
    }

    @Transactional
    public MaterielDTO creerAutomoteur(CreerAutomoteurDTO dto) {
        verifierNumInventaireDisponible(dto.numInventaire());
        CategorieMateriel categorie = categorieService.trouverCategorie(dto.categorieId());
        Agriculteur responsable = agriculteurService.trouverAgriculteur(dto.responsableId());
        Automoteur automoteur = new Automoteur(
                dto.numInventaire(),
                dto.designation(),
                dto.marque(),
                dto.modele(),
                dto.dateAchat(),
                dto.prixAchat(),
                categorie,
                responsable,
                dto.puissanceCh(),
                dto.compteurHoraire(),
                dto.immatriculation()
        );
        return MaterielDTO.fromEntity(materielRepository.save(automoteur));
    }

    @Transactional
    public MaterielDTO creerOutilAttele(CreerOutilAtteleDTO dto) {
        verifierNumInventaireDisponible(dto.numInventaire());
        CategorieMateriel categorie = categorieService.trouverCategorie(dto.categorieId());
        Agriculteur responsable = agriculteurService.trouverAgriculteur(dto.responsableId());
        OutilAttele outil = new OutilAttele(
                dto.numInventaire(),
                dto.designation(),
                dto.marque(),
                dto.modele(),
                dto.dateAchat(),
                dto.prixAchat(),
                categorie,
                responsable,
                dto.largeurTravail(),
                dto.puissanceMinCh()
        );
        return MaterielDTO.fromEntity(materielRepository.save(outil));
    }

    @Transactional
    public MaterielDTO changerEtat(Long id, ChangerEtatMaterielDTO dto) {
        Materiel materiel = trouverMateriel(id);
        materiel.changerEtat(dto.etat());
        return MaterielDTO.fromEntity(materielRepository.save(materiel));
    }

    public BigDecimal coutEntretien(Long id, int annee) {
        return trouverMateriel(id).coutEntretien(annee);
    }

    public Materiel trouverMateriel(Long id) {
        return materielRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel introuvable : " + id));
    }

    private void verifierNumInventaireDisponible(String numInventaire) {
        if (materielRepository.existsByNumInventaire(numInventaire.trim().toUpperCase())) {
            throw new IllegalStateException("Un matériel avec ce numéro d'inventaire existe déjà : " + numInventaire);
        }
    }
}
