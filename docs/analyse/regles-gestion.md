# Règles de gestion — AgriPartage

Ces règles sont déduites de l'entretien avec la CUMA (Annexe 1) et des documents existants (Annexe 2). Chaque règle est vérifiable sur le modèle conceptuel ou par une méthode métier dédiée.

---

## Adhérents et personnes
* **RG1 :** Les adhérents de la CUMA sont exclusivement des exploitations agricoles identifiées de manière unique par leur numéro SIRET à 14 chiffres et titulaires d'au moins une part sociale.
* **RG2 :** Une exploitation regroupe un ou plusieurs agriculteurs associés, tandis qu'un agriculteur n'appartient qu'à une seule exploitation.
* **RG3 :** Chaque exploitation désigne un et un seul représentant parmi ses membres associés, lequel est destinataire des factures.

## Parc matériel et tarifs
* **RG4 :** Chaque matériel appartient à une seule catégorie et possède un état parmi `DISPONIBLE`, `EN_PANNE`, `EN_REVISION` ou `REFORME`.
* **RG5 :** Chaque matériel est placé sous la responsabilité d'un agriculteur bénévole unique ; un même agriculteur peut être responsable de plusieurs matériels.
* **RG6 :** Tout matériel est soit un automoteur (doté d'une puissance en chevaux, d'un compteur horaire et éventuellement d'une immatriculation), soit un outil attelé (doté d'une largeur de travail en mètres et d'une puissance minimale requise).
* **RG7 :** Le tarif HT et l'unité de facturation (`HEURE`, `HECTARE` ou `JOUR`) dépendent de la catégorie du matériel et non du matériel individuel.
* **RG8 :** Chaque catégorie dispose d'un tarif HT voté pour chaque année civile, afin de conserver l'historique des prix.

## Réservations
* **RG9 :** Une réservation porte sur un matériel unique et un agriculteur demandeur, avec une date/heure de fin strictement postérieure à la date/heure de début, et conserve la date/heure de la demande.
* **RG10 :** Une réservation suit le cycle de statuts `DEMANDEE` → `CONFIRMEE` ou `ANNULEE`.
* **RG11 :** Deux réservations confirmées portant sur un même matériel ne peuvent en aucun cas avoir des périodes qui se chevauchent.
* **RG12 :** Une réservation ne peut être confirmée que si le matériel est à l'état `DISPONIBLE`.
* **RG13 :** Une réservation déjà annulée ou ayant déjà donné lieu à au moins un bon de travail ne peut pas être annulée.

## Bons de travail et salariés
* **RG14 :** Un bon de travail correspond à une utilisation réelle d'un matériel par une exploitation (saisie par un agriculteur) pour une quantité strictement positive.
* **RG15 :** Un bon de travail est rattaché à zéro ou une réservation, et une même réservation peut donner lieu à plusieurs bons de travail (un par jour pour une réservation pluriannuelle).
* **RG16 :** Pour un matériel automoteur, un bon de travail enregistre obligatoirement un compteur de départ et un compteur de retour supérieur ou égal au compteur de départ.
* **RG17 :** Un bon de travail peut impliquer au plus un chauffeur salarié de la CUMA ; dans ce cas, le nombre d'heures du chauffeur est facturé en supplément au taux horaire du salarié.

## Atelier, interventions et pièces
* **RG18 :** Une intervention d'atelier concerne un seul matériel et est réalisée par un seul salarié (mécanicien).
* **RG19 :** Une intervention de type `REPARATION_CASSE` peut être rattachée au bon de travail à l'origine de la casse et porter une franchise imputable à l'exploitation utilisatrice.
* **RG20 :** Une intervention consomme zéro, une ou plusieurs pièces détachées du stock, en mémorisant la quantité utilisée pour chaque pièce afin de calculer le coût annuel d'entretien du matériel.

## Facturation
* **RG21 :** Une facture possède un numéro unique au format `AAAA-NNNN`, une date d'émission, une date d'échéance à 30 jours et un statut (`EMISE`, `PAYEE` ou `EN_RETARD`).
* **RG22 :** Une facture mensuelle regroupe les bons de travail d'une même exploitation sur un même mois et une même année ; un bon de travail ne peut être facturé qu'une seule fois.
* **RG23 :** Le montant HT d'un bon de travail est calculé avec le tarif de la catégorie correspondant à **l'année du bon**, garantissant l'exactitude d'un recalcul ultérieur.
* **RG24 :** Le total HT d'une facture additionne les montants HT de ses bons et les franchises de casse imputées sur la période ; le total TTC applique une TVA de 20 % arrondie au centime.
