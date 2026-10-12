# Contexte du projet « Coup de pouce »

Ce document résume les décisions prises avant le début du développement.
Il sert de référence pour toute personne qui rejoint le projet.

## 1. Le projet

Application web (PWA) de réservation de cours particuliers **gratuits**, donnés
par des profs **bénévoles**, pour les familles de la ville.

- Porté par une association locale.
- L'affiliation (nom, logo, couleurs, textes) est dans la **configuration de
  l'instance**, jamais dans le code : l'appli doit pouvoir servir à une autre
  structure avec un thème neutre.
- Côté parents : **vouvoiement**, aucune inscription, aucun compte.

## 2. Stratégie en deux temps

1. **V1 rapide** : WordPress + Easy Appointments, pour répondre tout de suite au
   besoin de l'association.
2. **Appli sur mesure** : remplace la V1 ensuite (voir la stack ci-dessous).

## 3. Parcours élève

```
Accueil → Niveau (classe) → Matière → Prof* → Date/heure → Lieu* → Coordonnées → Confirmation
```
\* étape sautée s'il n'y a qu'un seul choix possible.

- **Date/heure** : calendrier fait maison (jours disponibles puis créneaux).
- **Coordonnées** : prénom de l'élève, email du parent (téléphone : à décider),
  avec le **récapitulatif du rendez-vous affiché en haut**, avant de valider.
- **Confirmation** : écran dédié et email contenant un fichier `.ics` et un
  bouton « Annuler ».
- **Annulation en deux temps** : le lien ouvre un récap (GET), l'annulation
  se fait par un bouton (POST), pour que les antivirus d'emails qui « cliquent »
  sur les liens n'annulent rien par erreur.
- Rendez-vous **confirmé directement** (pas de double opt-in), protégé par des
  mesures anti-abus (limitation de débit, Turnstile, plafonds).

## 4. Bénévoles et admins

- Pas d'inscription publique. Un bénévole est **créé par un admin** après sa
  rencontre avec la personne chargée des admissions.
- Connexion par **lien magique** envoyé par email (sans mot de passe).
- Le lien n'est envoyé qu'aux comptes actifs. La réponse affichée est
  **identique** dans tous les cas, pour ne pas révéler quels emails existent.
- Le bénévole gère ses créneaux, matières, classes et lieux. L'admin gère les
  bénévoles, les matières et les lieux.

## 5. RGPD

- Données minimales : prénom de l'élève, email du parent (et éventuellement son
  téléphone).
- Purge automatique des rendez-vous passés (tâche planifiée).
- L'**association est responsable du traitement**.

## 6. Stack technique

### Back-end
- Java 25, Spring Boot 4
- Spring Data JPA, PostgreSQL, Flyway (migrations)
- Spring Security avec `oneTimeTokenLogin` (lien magique)
- Spring Mail + Thymeleaf (emails), `@Scheduled` (purge automatique)
- Bucket4j (limitation de débit), Cloudflare Turnstile (anti-bot)
- springdoc-openapi (Swagger), erreurs au format `ProblemDetail`

### Front-end
- Angular (composants standalone, signals)
- Tailwind CSS + daisyUI : thème de l'association et thème neutre
- Client d'API généré depuis l'OpenAPI avec `ng-openapi-gen`
- Proxy `/api` en développement, PWA

### Dev local
- Docker Compose : PostgreSQL et Mailpit (pour lire les emails envoyés en dev)

### Déploiement
- VPS (Hostinger ou autre) + Docker Compose + Caddy (HTTPS)
- GitHub Actions : build puis publication des images sur GHCR
- Comptes d'hébergement et nom de domaine **au nom de l'association**

## 7. Propriété et licence

- Code **privé**, « tous droits réservés » à Tim Fromentin.
- Accord écrit simple avec l'association (un message suffit) qui précise : usage
  gratuit par l'association, propriété du code à Tim, données et hébergement à l'association.
- Passage en AGPL-3.0 possible plus tard.

## 8. Design

- Maquette cliquable (style « surligneur sur cahier », bleu marine + jaune
  fluo) : https://claude.ai/artifact/J4PdCjSC5ZiPtqKbagvXN3
- Maquette basse fidélité sur Figma (page « low fidelity »). Points relevés à
  la relecture : ajouter le choix du prof et du lieu, rendre la barre de
  progression cohérente, agrandir boutons et champs, placer le récap avant la
  validation, ajouter l'écran de confirmation, corriger la signature et les
  fautes.

## 9. Organisation

- Tableau : https://github.com/users/Tim-Fromentin/projects/8
  (champs *Estimation (soirées)* et *Difficulté*).
- Préfixes des tickets : `[DÉCISION]`, `[OTHER]`, `[BACK]`, `[FRONT]`.
- Ordre de départ : #1 décisions de l'association → #2 monorepo → #3 Spring Boot + Docker →
  #4 schéma Flyway → #5 entités + données de test → #6 `GET /api/matieres` →
  #7 profs par matière/classe → #8 jours dispo et créneaux, en parallèle de
  #19 à #23 (mise en place d'Angular).

## 10. Points encore ouverts

- Demander le téléphone du parent ou non.
- Décisions à valider avec l'association (ticket #1).
