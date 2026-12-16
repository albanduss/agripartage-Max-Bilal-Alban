# Dictionnaire des données — AgriPartage (CUMA du Haut-Limousin)

Ce dictionnaire recense l'ensemble des données élémentaires issues de l'entretien (Annexe 1) et des documents existants (Annexe 2). Les données calculées et les synonymes ont été éliminés et sont signalés en fin de document.

---

## 1. Données élémentaires par classe métier

### Exploitation (Adhérent)
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `siret` | Numéro SIRET de l'exploitation | Chaîne | 14 chiffres | Obligatoire, Unique |
| `raisonSociale` | Nom officiel et forme juridique (GAEC, EARL, SCEA...) | Chaîne | max 150 car. | Obligatoire |
| `adresse` | Adresse postale du siège de l'exploitation | Chaîne | max 255 car. | Obligatoire |
| `dateAdhesion` | Date d'entrée à la CUMA | Date | `AAAA-MM-JJ` | Obligatoire |
| `partsSociales` | Nombre de parts sociales souscrites | Entier | > 0 | Obligatoire |

### Agriculteur (Associé / Membre)
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `nom` | Nom de famille de l'agriculteur | Chaîne | max 80 car. | Obligatoire |
| `prenom` | Prénom de l'agriculteur | Chaîne | max 80 car. | Obligatoire |
| `telephone` | Numéro de téléphone portable | Chaîne | 10 à 20 car. | Obligatoire |
| `email` | Adresse courriel de contact | Chaîne | max 150 car. | Obligatoire, Unique |

### CategorieMateriel
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `libelle` | Nom de la catégorie (Moissonneuse, Télescopique...) | Chaîne | max 100 car. | Obligatoire, Unique |
| `uniteFacturation` | Unité de mesure utilisée pour facturer | Énumération | Texte | Obligatoire (`HEURE`, `HECTARE`, `JOUR`) |

### TarifAnnuel
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `annee` | Année d'application du tarif voté en AG | Entier | 4 chiffres | Obligatoire, Unique par catégorie |
| `tarifHT` | Prix unitaire hors taxes appliqué pour l'année | Décimal | `(10,2)` € | Obligatoire, > 0 |

### Materiel (Classe abstraite) + Automoteur + OutilAttele
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `numeroInventaire` | Code interne du matériel (ex. `MOI-01`) | Chaîne | max 20 car. | Obligatoire, Unique |
| `designation` | Description commerciale du matériel | Chaîne | max 150 car. | Obligatoire |
| `marque` | Constructeur du matériel | Chaîne | max 80 car. | Obligatoire |
| `modele` | Référence du modèle constructeur | Chaîne | max 80 car. | Obligatoire |
| `dateAchat` | Date d'acquisition par la CUMA | Date | `AAAA-MM-JJ` | Obligatoire |
| `prixAchat` | Prix d'achat initial HT | Décimal | `(12,2)` € | Obligatoire, ≥ 0 |
| `etat` | Disponibilité opérationnelle du matériel | Énumération | Texte | Obligatoire (`DISPONIBLE`, `EN_PANNE`, `EN_REVISION`, `REFORME`) |
| `puissanceCh` *(Automoteur)* | Puissance moteur en chevaux | Entier | > 0 | Obligatoire pour `Automoteur` |
| `compteurHoraire` *(Automoteur)* | Relevé actuel du compteur d'heures | Décimal | `(10,1)` h | Obligatoire pour `Automoteur`, ≥ 0 |
| `immatriculation` *(Automoteur)* | Numéro de plaque d'immatriculation | Chaîne | max 20 car. | Optionnelle, Unique si renseignée |
| `largeurTravailM` *(OutilAttele)* | Largeur de travail en mètres | Décimal | `(5,2)` m | Obligatoire pour `OutilAttele`, > 0 |
| `puissanceMinCh` *(OutilAttele)* | Puissance minimale requise du tracteur | Entier | > 0 | Obligatoire pour `OutilAttele` |

### Reservation
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `numeroReservation` | Référence métier de la réservation (ex. `R-0387`) | Chaîne | max 20 car. | Optionnelle, Unique si renseignée |
| `debut` | Date et heure de début souhaitées | DateHeure | `AAAA-MM-JJ HH:MM` | Obligatoire |
| `fin` | Date et heure de fin souhaitées | DateHeure | `AAAA-MM-JJ HH:MM` | Obligatoire, `fin > debut` |
| `dateDemande` | Horodatage d'enregistrement de la demande | DateHeure | `AAAA-MM-JJ HH:MM` | Obligatoire |
| `statut` | État d'avancement de la réservation | Énumération | Texte | Obligatoire (`DEMANDEE`, `CONFIRMEE`, `ANNULEE`) |

### Salarie
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `matricule` | Identifiant interne du salarié (ex. `S02`) | Chaîne | max 20 car. | Obligatoire, Unique |
| `nom` | Nom de famille du salarié | Chaîne | max 80 car. | Obligatoire |
| `prenom` | Prénom du salarié | Chaîne | max 80 car. | Obligatoire |
| `dateEmbauche` | Date d'embauche à la CUMA | Date | `AAAA-MM-JJ` | Obligatoire |
| `poste` | Fonction exercée au sein de la CUMA | Énumération | Texte | Obligatoire (`CHAUFFEUR_MECANICIEN`, `MECANICIEN_ATELIER`) |
| `tauxHoraire` | Tarif horaire HT refacturé en cas de conduite | Décimal | `(8,2)` € | Obligatoire, > 0 |

### BonDeTravail
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `numeroBon` | Numéro du bon sur le carnet/système (ex. `0412`) | Chaîne | max 20 car. | Obligatoire, Unique |
| `date` | Date effective de réalisation du travail | Date | `AAAA-MM-JJ` | Obligatoire |
| `quantite` | Quantité réelle réalisée (heures, ha ou jours) | Décimal | `(10,2)` | Obligatoire, > 0 |
| `commune` | Commune où le travail a été effectué | Chaîne | max 100 car. | Obligatoire |
| `observations` | Remarques éventuelles (bruit, anomalie...) | Texte | max 500 car. | Optionnelle |
| `compteurDepart` | Compteur horaire relevé au départ | Décimal | `(10,1)` h | Obligatoire si `Automoteur`, ≥ 0 |
| `compteurRetour` | Compteur horaire relevé au retour | Décimal | `(10,1)` h | Obligatoire si `Automoteur`, ≥ `compteurDepart` |
| `heuresChauffeur` | Nombre d'heures travaillées par le chauffeur salarié | Décimal | `(6,2)` h | Optionnelle, > 0 si chauffeur présent |

### Intervention (Fiche d'atelier)
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `numeroFiche` | Numéro de fiche d'atelier (ex. `A-2026-087`) | Chaîne | max 20 car. | Obligatoire, Unique |
| `date` | Date de l'intervention | Date | `AAAA-MM-JJ` | Obligatoire |
| `type` | Nature de l'intervention atelier | Énumération | Texte | Obligatoire (`ENTRETIEN_PREVENTIF`, `REPARATION_PANNE`, `REPARATION_CASSE`) |
| `dureeHeures` | Temps passé par le mécanicien | Décimal | `(6,2)` h | Obligatoire, > 0 |
| `description` | Détail des opérations effectuées | Texte | max 500 car. | Obligatoire |
| `franchise` | Montant HT de la franchise imputée en cas de casse | Décimal | `(10,2)` € | Optionnelle, ≥ 0 |

### Piece & LignePiece
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `referenceFournisseur` | Référence catalogue de la pièce (ex. `84455012`) | Chaîne | max 50 car. | Obligatoire, Unique |
| `libelle` | Désignation de la pièce (courroie, filtre...) | Chaîne | max 150 car. | Obligatoire |
| `prixUnitaire` | Prix unitaire HT de la pièce | Décimal | `(10,2)` € | Obligatoire, ≥ 0 |
| `quantiteStock` | Stock disponible à l'atelier | Entier | ≥ 0 | Obligatoire |
| `quantiteUtilisee` *(LignePiece)* | Nombre d'unités consommées dans l'intervention | Entier | > 0 | Obligatoire |

### Facture
| Nom | Signification | Type | Taille / Format | Contraintes |
| :--- | :--- | :--- | :--- | :--- |
| `numero` | Numéro unique chronologique de facture | Chaîne | `AAAA-NNNN` (9 car.) | Obligatoire, Unique |
| `annee` | Année civile de la période facturée | Entier | 4 chiffres | Obligatoire |
| `mois` | Mois de la période facturée | Entier | 1 à 12 | Obligatoire |
| `dateEmission` | Date d'édition de la facture | Date | `AAAA-MM-JJ` | Obligatoire |
| `dateEcheance` | Date limite de paiement (par défaut +30 jours) | Date | `AAAA-MM-JJ` | Obligatoire, ≥ `dateEmission` |
| `statut` | État de règlement de la facture | Énumération | Texte | Obligatoire (`EMISE`, `PAYEE`, `EN_RETARD`) |
| `datePaiement` | Date effective d'encaissement | Date | `AAAA-MM-JJ` | Optionnelle (renseignée si `PAYEE`) |

---

## 2. Données calculées éliminées (non stockées)
* **`montantHT` (ligne de bon)** : calculé par `quantite × tarifHT(année du bon) + heuresChauffeur × tauxHoraire`.
* **`totalHT` (facture)** : somme des `montantHT()` des bons rattachés et des `franchise` des interventions associées.
* **`montantTVA` (facture)** : calculé à `20 %` de `totalHT()`.
* **`totalTTC` (facture)** : calculé par `totalHT() × 1,20` arrondi au centime.
* **`coutPieces` (intervention)** : somme des `quantiteUtilisee × prixUnitaire` sur les `LignePiece`.
* **`coutEntretien` (matériel / année)** : somme des `coutPieces()` des interventions du matériel pour une année donnée.
* **`dureeCompteur` (bon)** : différence `compteurRetour - compteurDepart`.

## 3. Synonymes éliminés
* **« Adhérent » / « Exploitation adhérente » / « Destinataire »** → unifiés sous **`Exploitation`**.
* **« Associé » / « Membre » / « Rempli par » / « Demandeur »** → unifiés sous **`Agriculteur`** (distinction par rôle d'association).
* **« Type de matériel » (dans le classeur des tarifs) / « Catégorie »** → unifiés sous **`CategorieMateriel`**.
* **« Bon » / « Bon de travail »** → unifiés sous **`BonDeTravail`**.
* **« Fiche d'atelier » / « Intervention »** → unifiés sous **`Intervention`**.
* **« Tarif AG » / « Prix unitaire HT (matériel) »** → unifiés sous **`TarifAnnuel.tarifHT`**.
