package fr.lns.agripartage.features.materiel.service;

import fr.lns.agripartage.features.materiel.dto.CategorieMaterielDTO;
import fr.lns.agripartage.features.materiel.dto.CreerCategorieMaterielDTO;
import fr.lns.agripartage.features.materiel.dto.CreerTarifAnnuelDTO;
import fr.lns.agripartage.features.materiel.dto.TarifAnnuelDTO;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.features.materiel.model.TarifAnnuel;
import fr.lns.agripartage.features.materiel.repository.CategorieMaterielRepository;

import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategorieMaterielService {

    private final CategorieMaterielRepository categorieRepository;

    public CategorieMaterielService(CategorieMaterielRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    public List<CategorieMaterielDTO> lister() {
        return categorieRepository.findAll().stream()
                .map(CategorieMaterielDTO::fromEntity)
                .toList();
    }

    public CategorieMaterielDTO consulter(Long id) {
        return CategorieMaterielDTO.fromEntity(trouverCategorie(id));
    }

    @Transactional
    public CategorieMaterielDTO creer(CreerCategorieMaterielDTO dto) {
        if (categorieRepository.existsByLibelleCategorieIgnoreCase(dto.libelleCategorie().trim())) {
            throw new IllegalStateException("Une catégorie avec ce libellé existe déjà : " + dto.libelleCategorie());
        }
        CategorieMateriel categorie = new CategorieMateriel(dto.libelleCategorie(), dto.uniteFacturation());
        return CategorieMaterielDTO.fromEntity(categorieRepository.save(categorie));
    }

    @Transactional
    public TarifAnnuelDTO ajouterTarif(Long categorieId, CreerTarifAnnuelDTO dto) {
        CategorieMateriel categorie = trouverCategorie(categorieId);
        TarifAnnuel tarif = categorie.definirTarif(dto.anneeTarif(), dto.tarifHt());
        categorieRepository.saveAndFlush(categorie);
        return TarifAnnuelDTO.fromEntity(tarif);
    }

    public CategorieMateriel trouverCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + id));
    }
}
