package fr.lns.agripartage.reservation;

import fr.lns.agripartage.agriculteur.Agriculteur;
import fr.lns.agripartage.agriculteur.AgriculteurService;
import fr.lns.agripartage.materiel.Materiel;
import fr.lns.agripartage.materiel.MaterielService;
import fr.lns.agripartage.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final MaterielService materielService;
    private final AgriculteurService agriculteurService;

    public ReservationService(
            ReservationRepository reservationRepository,
            MaterielService materielService,
            AgriculteurService agriculteurService
    ) {
        this.reservationRepository = reservationRepository;
        this.materielService = materielService;
        this.agriculteurService = agriculteurService;
    }

    public List<ReservationDTO> lister(Long materielId, Long exploitationId, StatutReservation statut) {
        List<Reservation> reservations;
        if (materielId != null) {
            reservations = reservationRepository.findByMaterielIdOrderByDateDebutAsc(materielId);
        } else if (exploitationId != null) {
            reservations = reservationRepository.findByExploitationIdOrderByDateDebutDesc(exploitationId);
        } else if (statut != null) {
            reservations = reservationRepository.findByStatutReservation(statut);
        } else {
            reservations = reservationRepository.findAll();
        }
        return reservations.stream()
                .filter(r -> exploitationId == null || r.getExploitation().getId().equals(exploitationId))
                .filter(r -> statut == null || r.getStatutReservation() == statut)
                .map(ReservationDTO::fromEntity)
                .toList();
    }

    public ReservationDTO consulter(Long id) {
        return ReservationDTO.fromEntity(trouverReservation(id));
    }

    @Transactional
    public ReservationDTO demander(CreerReservationDTO dto) {
        String num = dto.numReservation().trim().toUpperCase();
        if (reservationRepository.existsByNumReservation(num)) {
            throw new IllegalStateException("Une réservation avec cette référence existe déjà : " + num);
        }
        Materiel materiel = materielService.trouverMateriel(dto.materielId());
        Agriculteur demandeur = agriculteurService.trouverAgriculteur(dto.demandeurId());
        Reservation reservation = new Reservation(
                num,
                LocalDateTime.now(),
                dto.dateDebut(),
                dto.dateFin(),
                materiel,
                demandeur
        );
        return ReservationDTO.fromEntity(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDTO confirmer(Long id) {
        Reservation reservation = trouverReservation(id);
        List<Reservation> confirmees = reservationRepository.findByMaterielIdAndStatutReservation(
                reservation.getMateriel().getId(), StatutReservation.CONFIRMEE);
        reservation.confirmer(confirmees);
        return ReservationDTO.fromEntity(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDTO annuler(Long id) {
        Reservation reservation = trouverReservation(id);
        reservation.annuler();
        return ReservationDTO.fromEntity(reservationRepository.save(reservation));
    }

    public Reservation trouverReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable : " + id));
    }
}
