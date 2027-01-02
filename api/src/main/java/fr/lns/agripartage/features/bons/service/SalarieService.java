package fr.lns.agripartage.features.bons.service;

import fr.lns.agripartage.features.bons.dto.CreerSalarieDTO;
import fr.lns.agripartage.features.bons.dto.SalarieDTO;
import fr.lns.agripartage.features.bons.model.Salarie;
import fr.lns.agripartage.features.bons.repository.SalarieRepository;
import fr.lns.agripartage.model.enums.Poste;

import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SalarieService {

    private final SalarieRepository salarieRepository;

    public SalarieService(SalarieRepository salarieRepository) {
        this.salarieRepository = salarieRepository;
    }

    public List<SalarieDTO> lister(Poste poste) {
        List<Salarie> salaries = poste != null
                ? salarieRepository.findByPoste(poste)
                : salarieRepository.findAll();
        return salaries.stream().map(SalarieDTO::fromEntity).toList();
    }

    public SalarieDTO consulter(Long id) {
        return SalarieDTO.fromEntity(trouverSalarie(id));
    }

    @Transactional
    public SalarieDTO creer(CreerSalarieDTO dto) {
        String matricule = dto.matricule().trim().toUpperCase();
        if (salarieRepository.existsByMatricule(matricule)) {
            throw new IllegalStateException("Un salarié avec ce matricule existe déjà : " + matricule);
        }
        Salarie salarie = new Salarie(
                matricule,
                dto.nomSalarie(),
                dto.prenomSalarie(),
                dto.dateEmbauche(),
                dto.poste(),
                dto.tauxHoraire()
        );
        return SalarieDTO.fromEntity(salarieRepository.save(salarie));
    }

    public Salarie trouverSalarie(Long id) {
        return salarieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salarié introuvable : " + id));
    }
}
