export interface PieceDTO {
  id: number;
  referenceFournisseur: string;
  libellePiece: string;
  prixUnitairePiece: number;
  quantiteStock: number;
}

export interface DashboardDTO {
  nbExploitations: number;
  nbAgriculteurs: number;
  nbSalaries: number;
  nbMaterielsTotal: number;
  nbMaterielsDisponibles: number;
  nbMaterielsEnPanne: number;
  nbMaterielsEnRevision: number;
  nbMaterielsReformes: number;
  nbReservationsDemandees: number;
  nbReservationsConfirmees: number;
  nbBonsTravailTotal: number;
  nbBonsNonFactures: number;
  nbFacturesEmises: number;
  nbFacturesPayees: number;
  nbFacturesEnRetard: number;
  montantTotalFactureTTC: number;
  montantImpayeTTC: number;
  seuilStockBas: number;
  piecesStockBas: PieceDTO[];
}
