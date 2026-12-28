# Note de justification des choix de modélisation

Le modèle UML compte **11 concepts métier principaux** (`Exploitation`, `Agriculteur`, `CategorieMateriel`, `TarifAnnuel`, `Materiel` — spécialisé en `Automoteur` et `OutilAttele`, `Reservation`, `BonDeTravail`, `Salarie`, `Intervention`, `Piece` — reliée par la classe d'association `LignePiece`, et `Facture`), complétés par **6 énumérations**.

## 1. Les deux familles de matériel et leurs caractéristiques propres
Une classe abstraite `Materiel` factorise tous les attributs communs (`numeroInventaire`, `designation`, `marque`, `modele`, `dateAchat`, `prixAchat`, `etat`) ainsi que les liens vers `CategorieMateriel`, le responsable et les interventions. Deux sous-classes héritent de `Materiel` :
* `Automoteur` porte `puissanceCh`, `compteurHoraire` et `immatriculation` (optionnelle).
* `OutilAttele` porte `largeurTravailM` et `puissanceMinCh`.

En persistance JPA, la stratégie `InheritanceType.JOINED` évite d'avoir des colonnes nulles dans une table unique tout en permettant des requêtes polymorphes sur `Materiel`.

## 2. Le représentant de chaque exploitation et le responsable de chaque matériel
Un `Agriculteur` appartient obligatoirement à une et une seule `Exploitation` (association `1` ↔ `1..*`, rôle `membres`). Deux rôles distincts sont modélisés par des associations dédiées :
* **Représentant :** association `0..1` (`representant`) portée par `Exploitation` vers `Agriculteur`. Une règle métier garantit que le représentant désigné fait bien partie des `membres` de cette exploitation.
* **Responsable de matériel :** association `0..*` → `1` (`responsable`) de `Materiel` vers `Agriculteur`, permettant à un même adhérent bénévole de suivre plusieurs matériels.

## 3. Le bon de travail sans réservation et la réservation à plusieurs bons
L'association entre `BonDeTravail` et `Reservation` a une multiplicité **`0..*` côté bon** et **`0..1` côté réservation** :
* La borne `0` côté `Reservation` autorise la saisie d'un bon de dépannage le jour même sans réservation préalable.
* La borne `*` côté `BonDeTravail` permet à une réservation longue (ex. trois jours d'ensilage) de donner lieu à plusieurs bons journaliers rattachés à la même réservation.

## 4. La quantité de pièces utilisée par intervention
Une même `Piece` peut servir dans plusieurs interventions et une `Intervention` consomme plusieurs pièces. Comme cette relation porte une donnée propre (`quantiteUtilisee`), elle est modélisée par une classe d'association **`LignePiece`** (`Intervention` `1` *-- `0..*` `LignePiece` `0..*` --> `1` `Piece`), ce qui permet de calculer précisément `coutPieces()` et `coutEntretien(annee)`.

## 5. Le lien entre une casse, le bon de travail concerné et la facture
L'entité `Intervention` possède une association optionnelle `bonOrigine` (`0..1`) vers `BonDeTravail`, renseignée lors d'une `REPARATION_CASSE` afin d'identifier l'utilisation responsable. L'attribut `franchise` stocke le montant forfaitaire imputable à l'adhérent, et la `Facture` mensuelle de l'exploitation référence les interventions concernées (`franchises` `0..*`) pour les inclure dans `totalHT()`.

## 6. Le recalcul d'une facture avec les tarifs de l'année concernée
Les prix ne sont pas stockés directement sur `CategorieMateriel` : ils sont historisés dans `TarifAnnuel` (couple unique `(categorie, annee)`). Lors du calcul de `BonDeTravail.montantHT()`, la méthode interroge `categorie.getTarifPourAnnee(bon.date.getYear())`. Ainsi, le recalcul d'une facture d'une année passée utilise automatiquement les tarifs votés pour cette année-là, même après une hausse votée en AG les années suivantes.
