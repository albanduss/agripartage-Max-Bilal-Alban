# agripartage-Max-Bilal-Alban
PROJET "AgriPartage — CUMA du Haut-Limousin"
# AgriPartage — CUMA du Haut-Limousin

Application de gestion des réservations, des bons de travail, de l'atelier et de la facturation pour la **CUMA du Haut-Limousin** (Saint-Yrieix-la-Perche), développée par **Limousin Numérique Services (LNS)**.

Ce dépôt correspond au **Lot 1** du projet (BTS SIO 2e année — option SLAM, Lycée Suzanne Valadon, 2026-2027) : analyse des données, mise en place d'une forge logicielle sécurisée et développement de la couche modèle en Java/JPA.
 
---

## 📋 Présentation du projet

La CUMA du Haut-Limousin regroupe 47 exploitations adhérentes, une soixantaine de matériels agricoles et 3 salariés. Jusqu'à présent gérée sur support papier et tableur, l'activité souffrait de doubles réservations et d'erreurs de facturation.

Le module **AgriPartage (Couche Modèle)** répond aux besoins métiers suivants :
* **Gestion des adhérents et utilisateurs :** exploitations agricoles (GAEC, EARL, SCEA, individuelles), parts sociales, associés et désignation du représentant légal (destinataire des factures).
* **Parc matériel et entretien :** distinction entre automoteurs et outils attelés, suivi des états, affectation d'un adhérent responsable, interventions d'atelier et gestion du stock de pièces détachées.
* **Réservations sans conflit :** workflow de demande/confirmation/annulation empêchant tout chevauchement de créneaux confirmés sur un même matériel.
* **Suivi d'activité (Bons de travail) :** saisie des usages réels (heures, hectares, jours), compteurs horaires pour les automoteurs et prestation optionnelle d'un chauffeur salarié.
* **Facturation historique fiable :** regroupement mensuel par exploitation, calcul basé sur les tarifs votés en AG pour l'année concernée (garantissant la reproductibilité des factures passées) et imputation des franchises en cas de casse.

---

## 🛠️ Prérequis et stack technique

* **Langage :** Java 21 (JDK 21)
* **Build & Dépendances :** Apache Maven 3.9+
* **Framework :** Spring Boot 3.4 (`spring-boot-starter-data-jpa`, `spring-boot-starter-web`, `spring-boot-starter-validation`)
* **Documentation API :** Springdoc OpenAPI / Swagger UI (`/swagger-ui.html`)
* **Base de données (tests et défaut) :** H2 Database (en mémoire)
* **Tests :** JUnit 5, `@DataJpaTest`, MockMvc

---

## 🏗️ Architecture par features (alignée sur le Dictionnaire des données)

Le projet est organisé **par rubrique du dictionnaire des données** (`package-by-feature`) sous `fr.lns.agripartage` : chaque package regroupe ses entités JPA, énumérations, repositories, DTOs (`record`), services et contrôleurs REST :

* `1.1 exploitation/` : `Exploitation`, `FormeJuridique` (`EI`, `GAEC`, `EARL`, `SCEA`)
* `1.2 agriculteur/` : `Agriculteur`
* `1.3 materiel/` : `Materiel` (`abstract`), `Automoteur`, `OutilAttele`, `EtatMateriel`
* `1.4 categorie/` : `CategorieMateriel`, `TarifAnnuel`, `UniteFacturation`
* `1.5 reservation/` : `Reservation`, `StatutReservation`
* `1.6 bondetravail/` : `BonDeTravail`
* `1.7 salarie/` : `Salarie`, `Poste`
* `1.8 atelier/` : `Intervention`, `TypeIntervention`, `Piece`, `LignePiece`
* `1.9 facture/` : `Facture`, `StatutFacture`
* `shared/` : `OpenApiConfig`, `GlobalExceptionHandler`, `ResourceNotFoundException`, `ApiErrorResponse`

### Justification du passage en architecture `package-by-feature` et couche API

Le cahier des charges initial (Lot 1) ciblait uniquement la couche modèle (`fr.lns.agripartage.model`). L'équipe a choisi de structurer directement le dépôt en **architecture par features** (alignée sur le dictionnaire des données `1.1` à `1.9`) en y intégrant les couches *Repository*, *Service*, *Controller REST*, *OpenAPI* et *CORS* (`CorsConfig`), afin d'enchaîner immédiatement sur le développement de l'interface web tout en conservant l'intégralité des règles métier et tests exigés.

### Documentation d'analyse et de sécurité
* **Analyse des données :** [`docs/analyse/`](docs/analyse/) (dictionnaire des données, règles de gestion, diagramme UML Mermaid `.mmd`/`.png`, note de justification, anomalies Annexe 2).
* **Sécurisation de la forge :** [`docs/SECURITE-FORGE.md`](docs/SECURITE-FORGE.md).

### Justification de la stratégie d'héritage JPA (`Materiel`)

La classe abstraite `Materiel` utilise `@Inheritance(strategy = InheritanceType.JOINED)` pour ses deux spécialisations `Automoteur` et `OutilAttele` :
* **Normalisation sans colonnes nulles :** chaque spécialisation porte ses attributs obligatoires propres (`puissanceCh`, `compteurHoraire`, `immatriculation` pour `Automoteur` ; `largeurTravail`, `puissanceMinCh` pour `OutilAttele`).
* **Relations polymorphes propres :** `Reservation`, `BonDeTravail` et `Intervention` référencent directement `materiels.id` via une clé étrangère unique.

---

## 🌿 Branches Kanban GitHub (`#2` à `#11`)

* `feature/2-init-maven-ci-securite` : Maven, CI GitHub Actions (`mvn -B verify`), `.env.example`, Swagger, `GlobalExceptionHandler`
* `feature/3-enums-modele` : les 7 énumérations placées dans leurs packages du dictionnaire
* `feature/4-exploitation-agriculteur` : packages `exploitation/` (1.1) et `agriculteur/` (1.2)
* `feature/5-categories-tarifs` : package `categorie/` (1.4 : `CategorieMateriel`, `TarifAnnuel`)
* `feature/6-heritage-materiel` : package `materiel/` (1.3 : `Materiel`, `Automoteur`, `OutilAttele`)
* `feature/7-classe-reservation` : package `reservation/` (1.5 : `Reservation`, détection de chevauchement)
* `feature/8-salarie-bon-de-travail` : packages `salarie/` (1.7) et `bondetravail/` (1.6)
* `feature/9-atelier-interventions-pieces` : package `atelier/` (1.8 : `Intervention`, `Piece`, `LignePiece`, `coutEntretien`)
* `feature/10-classe-facture` : package `facture/` (1.9 : `Facture`, TVA 20 %, échéance calculée à 30 jours)
* `feature/11-tests-unitaires-et-jpa` : tests unitaires par feature, facture `2026-0214`, chevauchement `MOI-01`, `@DataJpaTest` et tests MockMvc

---

## 🚀 Compilation, base PostgreSQL et exécution

Par défaut (sans `.env`), l'application démarre avec H2 en mémoire pour les tests. Pour utiliser **PostgreSQL** via Docker Compose avec le jeu de données initial de l'Annexe 2 :

```bash
# 1. Cloner le dépôt
git clone https://github.com/albanduss/agripartage-Max-Bilal-Alban.git
cd agripartage-Max-Bilal-Alban

# 2. Copier .env.example vers .env et renseigner DB_PASSWORD (ex. agripartage_dev en local)
cp .env.example .env

# 3. Démarrer PostgreSQL et pgAdmin 4 (interface web PostgreSQL sur http://localhost:5050)
docker compose up -d

# 4. Compiler le projet et exécuter l'ensemble des tests (H2 en mémoire)
mvn -B verify

# 5. Lancer l'API (crée les tables et peuple automatiquement l'Annexe 2 au 1er démarrage)
# Puis ouvrir Swagger UI : http://localhost:8080/swagger-ui.html
mvn spring-boot:run
```

### 🌐 Interface Web React (`frontend/`)

Prérequis : **Node.js 22 LTS** (ou supérieur).

```bash
cd frontend
npm install   # à faire une seule fois
npm run dev   # ouvre http://localhost:5173
```