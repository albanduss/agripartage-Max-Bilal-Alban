# Contrôle sur les données réelles — Anomalies relevées (Annexe 2)

L'examen des documents existants (Annexe 2) met en évidence plusieurs anomalies et points de vigilance, ainsi que la manière dont le modèle ou le code métier les traite.

---

## Anomalie 1 — Chevauchement de deux réservations confirmées sur `MOI-01` (Document B)
* **Constat :** Sur le planning de la semaine 33, la moissonneuse `MOI-01` possède deux réservations au statut `Confirmée` qui se recouvrent :
  * `GAEC des Trois Chênes` : du `13/08 07:00` au `14/08 20:00`
  * `EARL Mazaud` : du `14/08 14:00` au `15/08 20:00`
  Il y a un conflit direct de **6 heures** le `14/08` entre `14:00` et `20:00`.
* **Prise en charge :** **Le modèle seul ne l'empêche pas** (une clé étrangère ou contrainte d'unicité SQL ne vérifie pas les intervalles de dates). Une **méthode métier codée** (`Reservation.chevauche(Reservation)` appelée dans `Reservation.confirmer(...)`) doit lever une `IllegalStateException` et refuser la confirmation.

## Anomalie 2 — Créneau sans horaires sur `BET-01` (Document B)
* **Constat :** La réservation annulée de la bétaillère `BET-01` (`SCEA du Puy Moëlle`) indique uniquement `16/08` en début et `16/08` en fin, sans aucune heure de début ni de fin. Si ces dates sont converties à `00:00`, `debut` et `fin` deviennent égaux (`durée = 0`).
* **Prise en charge :** Le modèle impose des attributs obligatoires de type `LocalDateTime`, et une **règle métier dans le constructeur** de `Reservation` (`!fin.isAfter(debut)`) lève une `IllegalArgumentException` pour empêcher toute réservation de durée nulle ou négative.

## Anomalie 3 — Conflit horaire entre le bon `0412` (`MOI-01`) et le planning (Documents B et C)
* **Constat :** Le bon de travail `0412` (`14/08/2026`, `MOI-01`, `GAEC des Trois Chênes`, rattaché à `R-0387`) enregistre `8,5 h` de moisson (`2 314,5 h` → `2 323,0 h`) avec `8,5 h` de chauffeur. Or le planning montre que l'`EARL Mazaud` était censée prendre la même moissonneuse dès `14:00` le `14/08` : il est quasi impossible d'effectuer 8,5 h de travail et de changer d'exploitation avant 14h00 sans chevauchement réel sur le terrain.
* **Prise en charge :** En bloquant le chevauchement dès la confirmation (Anomalie 1) et en contrôlant éventuellement dans la couche applicative que la date du bon est cohérente avec la réservation liée, cette situation est évitée à la source.

## Anomalie 4 — Absence du tarif chauffeur dans le classeur AG et absence d'historique de taux horaire salarié (Documents A et E)
* **Constat :** Sur la facture `2026-0214` (Document E), la prestation du chauffeur `T. Brousse` est facturée `31,00 €/h` (`8,5 h × 31,00 € = 263,50 €`), mais ce tarif ne figure nulle part dans l'onglet « Tarifs AG » (Document A). De plus, contrairement aux tarifs de catégories, le taux horaire d'un salarié n'est pas historisé par année dans les documents.
* **Prise en charge :** Le modèle sépare explicitement `Salarie.tauxHoraire` des `TarifAnnuel` des catégories. Toutefois, si le taux horaire d'un salarié est augmenté d'une année sur l'autre, **le modèle de base (taux unique sur `Salarie`) ne suffit pas** pour recalculer une facture passée : il faudra soit figer le `tauxHoraireApplique` sur `BonDeTravail`, soit historiser le taux du salarié par année (évolution recommandée pour la couche service/historisation).

## Anomalie 5 — Contrôle de compatibilité tracteur / outil attelé non garanti par le planning (Document B)
* **Constat :** `Ferme Lascaux` demande simultanément la charrue 4 corps `CHA-01` et le tracteur `TRA-03` (`17/08 08:00` → `18/08 18:00`). Sur le papier, rien ne vérifie automatiquement que la puissance du tracteur choisi est au moins égale à `puissanceMinCh` de l'outil attelé, ni que le matériel réservé n'est pas en révision ou en panne.
* **Prise en charge :** Le contrôle d'état du matériel (`etat == EtatMateriel.DISPONIBLE`) est codé dans `Reservation.confirmer(...)`. La vérification de compatibilité de puissance entre un `Automoteur` et un `OutilAttele` nécessite une **règle métier supplémentaire** au niveau du service de réservation si les deux réservations sont couplées.
