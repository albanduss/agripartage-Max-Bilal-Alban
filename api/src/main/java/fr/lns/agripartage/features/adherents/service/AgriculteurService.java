package fr.lns.agripartage.features.adherents.service;

import fr.lns.agripartage.features.adherents.dto.AgriculteurDTO;
import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.adherents.repository.AgriculteurRepository;

import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AgriculteurService {

    private final AgriculteurRepository agriculteurRepository;

    public AgriculteurService(AgriculteurRepository agriculteurRepository) {
        this.agriculteurRepository = agriculteurRepository;
    }

    public List<AgriculteurDTO> lister(Long exploitationId) {
        List<Agriculteur> agriculteurs = exploitationId != null
                ? agriculteurRepository.findByExploitationId(exploitationId)
                : agriculteurRepository.findAll();
        return agriculteurs.stream().map(AgriculteurDTO::fromEntity).toList();
    }

    public AgriculteurDTO consulter(Long id) {
        return AgriculteurDTO.fromEntity(trouverAgriculteur(id));
    }

    public Agriculteur trouverAgriculteur(Long id) {
        return agriculteurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agriculteur introuvable : " + id));
    }
}
