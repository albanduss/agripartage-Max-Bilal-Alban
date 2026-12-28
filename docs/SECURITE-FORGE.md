# Sécurisation de la forge logicielle — AgriPartage

Ce document récapitule les mesures de sécurité appliquées sur le dépôt `albanduss/agripartage-Max-Bilal-Alban` conformément à la politique de Limousin Numérique Services (LNS).

---

## 1. Comptes et accès (Section 2.1)
| Mesure | Emplacement / Configuration | Risque couvert | Preuve |
| :--- | :--- | :--- | :--- |
| Authentification à deux facteurs (2FA) | Paramètres de compte GitHub de chaque membre (`@albanduss`, `@MNOCQUET`, `@Kaddouhibilal`) | Compromission de compte par vol de mot de passe | `[À compléter : capture d'écran 2FA]` |
| Accès collaborateurs & moindre privilège | *Settings → Collaborators* : trinôme en `Write` / `Admin`, enseignant invité en `Read` | Limitation de la surface d'impact (l'enseignant peut relire/commenter les PR sans modifier le code) | `[À compléter : capture d'écran Collaborators]` |
| Masquage d'e-mail (`noreply`) | `git config user.email "<id>+<user>@users.noreply.github.com"` | Fuite d'adresse e-mail personnelle dans l'historique Git | Config Git locale |

---

## 2. Protection de la branche `main` (Section 2.2)
| Mesure | Emplacement / Configuration | Risque couvert | Preuve |
| :--- | :--- | :--- | :--- |
| Aucun push direct / PR obligatoire | *Settings → Rules → Rulesets* (`main` — à maintenir sur **Active**) | Modifications non relues ou cassantes directement sur `main` | `[À compléter : capture push direct refusé sur main]` |
| Approbation par un tiers + annulation sur nouveau commit | Règle PR sur `main` (`Require a pull request before merging`, 1 approbation) | Auto-validation d'un code non vérifié par le trinôme | Configuration Ruleset |
| CI obligatoire avant fusion & blocage force push | Règle `Require status checks to pass` (`build-and-test`) + blocage `force-push` et suppression | Fusion de code cassant la compilation/tests ou réécriture d'historique | Configuration Ruleset |
| Propriété du code (`CODEOWNERS`) | [`.github/CODEOWNERS`](../.github/CODEOWNERS) (`/src/main/java/fr/lns/agripartage/`) | Modification non supervisée de la couche modèle et métier | Fichier versionné |

---

## 3. Sécurité des dépendances et des secrets (Section 2.3)
| Mesure | Emplacement / Configuration | Risque couvert | Preuve |
| :--- | :--- | :--- | :--- |
| Alertes et mises à jour Dependabot | *Settings → Code security* + [`.github/dependabot.yml`](../.github/dependabot.yml) (`maven` et `github-actions`, hebdomadaire) | Vulnérabilités connues (CVE) dans les dépendances | PR Dependabot automatiques (`#16`–`#20`) |
| Secret scanning & Push protection | *Settings → Code security → Secret scanning & Push protection* | Fuite accidentelle de clés API, tokens ou mots de passe dans l'historique | `[À compléter : capture faux secret bloqué au push]` |
| Analyse statique CodeQL | *Settings → Code security → CodeQL analysis* (Java) | Failles de sécurité dans le code source (injections, etc.) | `[À compléter : capture CodeQL activé]` |
| Signalement privé & politique de sécurité | *Settings → Code security → Private vulnerability reporting* + [`SECURITY.md`](../SECURITY.md) | Divulgation publique incontrôlée d'une faille | Fichier [`SECURITY.md`](../SECURITY.md) |

---

## 4. Hygiène du dépôt & Intégration continue (Sections 2.4 & 2.5)
* **Exclusion des fichiers locaux et sensibles :** [`.gitignore`](../.gitignore) exclut `target/`, `.idea/`, `*.iml`, `.env`, `.env.*` et `application-local.*`.
* **Variables d'environnement documentées sans secret :** [`.env.example`](../.env.example) recense `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` et `APP_CORS_ORIGINS` sans aucune valeur réelle ; les tests et le mode par défaut utilisent H2 en mémoire.
* **CI moindre privilège :** [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) exécute `mvn -B verify` avec `permissions: contents: read`.
* **Suivi par issues et branches :** Issues `#1` à `#11` découpées par features sur GitHub Projects, branches `feature/...` dédiées.
