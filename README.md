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
* **Framework :** Spring Boot 3.x (`spring-boot-starter-data-jpa`)
* **Base de données (tests) :** H2 Database (en mémoire)
* **Tests :** JUnit 5

---

## 🚀 Compilation et exécution des tests

Cloner le dépôt puis exécuter la commande Maven standard à la racine du projet :

```bash
# Cloner le dépôt
git clone [https://github.com/](https://github.com/)<organisation-ou-compte>/agripartage-<nom1>-<nom2>.git
cd agripartage-<nom1>-<nom2>
 
# Compiler le projet et exécuter l'ensemble des tests (unitaires et @DataJpaTest)
mvn -B verify