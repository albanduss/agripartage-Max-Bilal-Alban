package fr.lns.agripartage.features.reservations.repository;

import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.model.enums.StatutReservation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByNumReservation(String numReservation);

    boolean existsByNumReservation(String numReservation);

    List<Reservation> findByMaterielIdOrderByDateDebutAsc(Long materielId);

    List<Reservation> findByMaterielIdAndStatutReservation(Long materielId, StatutReservation statutReservation);

    List<Reservation> findByExploitationIdOrderByDateDebutDesc(Long exploitationId);

    List<Reservation> findByStatutReservation(StatutReservation statutReservation);
}
