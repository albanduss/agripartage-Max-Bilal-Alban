package fr.lns.agripartage.materiel;

import fr.lns.agripartage.agriculteur.Agriculteur;
import fr.lns.agripartage.agriculteur.AgriculteurService;
import fr.lns.agripartage.categorie.CategorieMateriel;
import fr.lns.agripartage.categorie.CategorieMaterielService;
import fr.lns.agripartage.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MaterielService {

    private final MaterielRepository materielRepository;
    private final CategorieMaterielService categorieService;
    private final AgriculteurService agriculteurService;

    public MaterielService(
            MaterielRepository materielRepository,
            CategorieMaterielService categorieService,
            AgriculteurService agriculteurService
    ) {
        this.materielRepository = materielRepository;
        this.categorieService = categorieService;
        this.agriculteurService = agriculteurService;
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
