package fr.lns.agripartage.features.dashboard.service;

import fr.lns.agripartage.features.dashboard.dto.DashboardDTO;

import fr.lns.agripartage.features.adherents.repository.AgriculteurRepository;
import fr.lns.agripartage.features.atelier.model.Piece;
import fr.lns.agripartage.features.atelier.dto.PieceDTO;
import fr.lns.agripartage.features.atelier.repository.PieceRepository;
import fr.lns.agripartage.features.bons.model.BonDeTravail;
import fr.lns.agripartage.features.bons.repository.BonDeTravailRepository;
import fr.lns.agripartage.features.adherents.repository.ExploitationRepository;
import fr.lns.agripartage.features.facturation.model.Facture;
import fr.lns.agripartage.features.facturation.repository.FactureRepository;
import fr.lns.agripartage.model.enums.StatutFacture;
import fr.lns.agripartage.model.enums.EtatMateriel;
import fr.lns.agripartage.features.materiel.model.Materiel;
import fr.lns.agripartage.features.materiel.repository.MaterielRepository;
import fr.lns.agripartage.features.reservations.model.Reservation;
import fr.lns.agripartage.features.reservations.repository.ReservationRepository;
import fr.lns.agripartage.model.enums.StatutReservation;
import fr.lns.agripartage.features.bons.repository.SalarieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ExploitationRepository exploitationRepository;
    private final AgriculteurRepository agriculteurRepository;
    private final SalarieRepository salarieRepository;
    private final MaterielRepository materielRepository;
    private final ReservationRepository reservationRepository;
    private final BonDeTravailRepository bonDeTravailRepository;
    private final PieceRepository pieceRepository;
    private final FactureRepository factureRepository;

    public DashboardService(
            ExploitationRepository exploitationRepository,
            AgriculteurRepository agriculteurRepository,
            SalarieRepository salarieRepository,
            MaterielRepository materielRepository,
            ReservationRepository reservationRepository,
            BonDeTravailRepository bonDeTravailRepository,
            PieceRepository pieceRepository,
            FactureRepository factureRepository
    ) {
        this.exploitationRepository = exploitationRepository;
        this.agriculteurRepository = agriculteurRepository;
        this.salarieRepository = salarieRepository;
        this.materielRepository = materielRepository;
        this.reservationRepository = reservationRepository;
        this.bonDeTravailRepository = bonDeTravailRepository;
        this.pieceRepository = pieceRepository;
        this.factureRepository = factureRepository;
    }

    public DashboardDTO getSynthese(int seuilStockBas) {
        if (seuilStockBas < 0) {
            throw new IllegalArgumentException("Le seuil de stock bas doit être supérieur ou égal à zéro.");
        }

        long nbExploitations = exploitationRepository.count();
        long nbAgriculteurs = agriculteurRepository.count();
        long nbSalaries = salarieRepository.count();

        List<Materiel> materiels = materielRepository.findAll();
        long nbMaterielsDisponibles = materiels.stream().filter(m -> m.getEtat() == EtatMateriel.DISPONIBLE).count();
        long nbMaterielsEnPanne = materiels.stream().filter(m -> m.getEtat() == EtatMateriel.EN_PANNE).count();
        long nbMaterielsEnRevision = materiels.stream().filter(m -> m.getEtat() == EtatMateriel.EN_REVISION).count();
        long nbMaterielsReformes = materiels.stream().filter(m -> m.getEtat() == EtatMateriel.REFORME).count();

        List<Reservation> reservations = reservationRepository.findAll();
        long nbReservationsDemandees = reservations.stream()
                .filter(r -> r.getStatutReservation() == StatutReservation.DEMANDEE)
                .count();
        long nbReservationsConfirmees = reservations.stream()
                .filter(r -> r.getStatutReservation() == StatutReservation.CONFIRMEE)
                .count();

        List<BonDeTravail> bons = bonDeTravailRepository.findAll();
        long nbBonsNonFactures = bons.stream().filter(b -> b.getFacture() == null).count();

        List<Facture> factures = factureRepository.findAll();
        long nbFacturesEmises = factures.stream().filter(f -> f.getStatut() == StatutFacture.EMISE).count();
        long nbFacturesPayees = factures.stream().filter(f -> f.getStatut() == StatutFacture.PAYEE).count();
        long nbFacturesEnRetard = factures.stream().filter(f -> f.getStatut() == StatutFacture.EN_RETARD).count();

        BigDecimal montantTotalFactureTTC = factures.stream()
                .map(Facture::totalTTC)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal montantImpayeTTC = factures.stream()
                .filter(f -> f.getStatut() != StatutFacture.PAYEE)
                .map(Facture::totalTTC)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<PieceDTO> piecesStockBas = pieceRepository.findAll().stream()
                .filter(p -> p.getQuantiteStock() <= seuilStockBas)
                .sorted(Comparator.comparingInt(Piece::getQuantiteStock).thenComparing(Piece::getLibellePiece))
                .map(PieceDTO::fromEntity)
                .toList();

        return new DashboardDTO(
                nbExploitations,
                nbAgriculteurs,
                nbSalaries,
                materiels.size(),
                nbMaterielsDisponibles,
                nbMaterielsEnPanne,
                nbMaterielsEnRevision,
                nbMaterielsReformes,
                nbReservationsDemandees,
                nbReservationsConfirmees,
                bons.size(),
                nbBonsNonFactures,
                nbFacturesEmises,
                nbFacturesPayees,
                nbFacturesEnRetard,
                montantTotalFactureTTC,
                montantImpayeTTC,
                seuilStockBas,
                piecesStockBas
        );
    }
}
