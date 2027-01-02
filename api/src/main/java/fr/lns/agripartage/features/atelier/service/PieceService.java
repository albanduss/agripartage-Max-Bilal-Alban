package fr.lns.agripartage.features.atelier.service;

import fr.lns.agripartage.features.atelier.dto.CreerPieceDTO;
import fr.lns.agripartage.features.atelier.dto.PieceDTO;
import fr.lns.agripartage.features.atelier.model.Piece;
import fr.lns.agripartage.features.atelier.repository.PieceRepository;

import fr.lns.agripartage.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PieceService {

    private final PieceRepository pieceRepository;

    public PieceService(PieceRepository pieceRepository) {
        this.pieceRepository = pieceRepository;
    }

    public List<PieceDTO> lister() {
        return pieceRepository.findAll().stream().map(PieceDTO::fromEntity).toList();
    }

    public PieceDTO consulter(Long id) {
        return PieceDTO.fromEntity(trouverPiece(id));
    }

    @Transactional
    public PieceDTO creer(CreerPieceDTO dto) {
        String ref = dto.referenceFournisseur().trim().toUpperCase();
        if (pieceRepository.existsByReferenceFournisseur(ref)) {
            throw new IllegalStateException("Une pièce avec cette référence existe déjà : " + ref);
        }
        Piece piece = new Piece(ref, dto.libellePiece(), dto.prixUnitairePiece(), dto.quantiteStock());
        return PieceDTO.fromEntity(pieceRepository.save(piece));
    }

    @Transactional
    public PieceDTO reapprovisionner(Long id, int quantite) {
        Piece piece = trouverPiece(id);
        piece.reapprovisionner(quantite);
        return PieceDTO.fromEntity(pieceRepository.save(piece));
    }

    public Piece trouverPiece(Long id) {
        return pieceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pièce introuvable : " + id));
    }
}
