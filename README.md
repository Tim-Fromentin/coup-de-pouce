# Coup de pouce

[![Back](https://github.com/Tim-Fromentin/coup-de-pouce/actions/workflows/back.yml/badge.svg?branch=develop)](https://github.com/Tim-Fromentin/coup-de-pouce/actions/workflows/back.yml)
[![Front](https://github.com/Tim-Fromentin/coup-de-pouce/actions/workflows/front.yml/badge.svg?branch=develop)](https://github.com/Tim-Fromentin/coup-de-pouce/actions/workflows/front.yml)

Application web de réservation de cours particuliers gratuits, donnés par des
bénévoles. Elle est pensée pour les associations de soutien scolaire : les familles
réservent un créneau en quelques étapes, sans créer de compte.

[![Démo : réserver un cours en 5 étapes, de l'accueil à la confirmation](docs/demo.gif)](docs/demo.mp4)

*Démo de 30 secondes avec des données fictives. Cliquez dessus pour ouvrir la vidéo en meilleure qualité.*

| Accueil | Choix du créneau | Récapitulatif |
|---|---|---|
| ![Page d'accueil](docs/screenshots/home.png) | ![Calendrier et créneaux disponibles](docs/screenshots/slot.png) | ![Récapitulatif de la réservation](docs/screenshots/summary.png) |

## Fonctionnalités

- Choix de la classe, de la matière puis d'un créneau : seuls les choix avec un bénévole disponible sont proposés.
- Validation par email : le créneau est réservé 30 minutes, puis libéré si le lien n'est pas utilisé.
- Annulation par un lien envoyé à la famille et au bénévole.
- Deux réservations simultanées du même créneau : une seule réussit.
- Limite de réservations par email et par adresse IP.
- RGPD : peu de données collectées, suppression automatique 3 mois après le cours, aucun service tiers côté navigateur.

L'espace bénévole et l'administration ne sont pas développés : les bénévoles, les lieux
et les créneaux s'ajoutent directement en base.

## Technologies

- **Back** : Java 25, Spring Boot 4, Spring Data JPA, PostgreSQL 17, Flyway
- **Front** : Angular 22, Tailwind CSS 4, daisyUI 5
- **Tests** : JUnit 5, AssertJ et Testcontainers (back), Vitest (front)

## Structure

- `back/` : API Spring Boot
- `front/` : application Angular
- `docs/` : documentation, voir [docs/CONTEXTE.md](docs/CONTEXTE.md)

## Lancer le back en local

Prérequis : Java 25 et Docker Desktop démarré.

1. Dans `back/`, copier `.env.example` en `.env` et choisir un mot de passe.
2. Démarrer Postgres et Mailpit : `docker compose up -d` (depuis `back/`).
3. Lancer l'API avec le profil `dev` : `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`
   (sous PowerShell : `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`).
4. Vérifier : http://localhost:8081/actuator/health répond `UP`.

| Service | Adresse |
|---|---|
| API | http://localhost:8081 |
| Doc de l'API (Scalar, profil `dev`) | http://localhost:8081/scalar |
| PostgreSQL | `localhost:5433` |
| Mailpit (emails de dev) | http://localhost:8025 |

## Lancer le front en local

Prérequis : Node.js 22 ou plus.

1. Dans `front/`, installer les dépendances : `npm install`.
2. Lancer l'appli : `npm start`, puis ouvrir http://localhost:4200.
3. Vérifier le code : `npm run lint` (ESLint) et `npm run format:check` (Prettier) ; `npm run format` corrige la mise en forme.

## Configuration

Ces variables se règlent dans `back/.env` ou dans l'environnement.

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Accès à la base | aucune (obligatoires) |
| `DB_HOST`, `DB_PORT` | Adresse de la base | `localhost`, `5433` |
| `SERVER_PORT` | Port de l'API | `8081` |
| `INSTANCE_NAME` | Nom de l'association, affiché sur le site et dans les emails | `Coup de pouce` |
| `FRONT_URL` | Adresse du front, utilisée dans les liens des emails | `http://localhost:4200` |
| `MAIL_HOST`, `MAIL_PORT` | Serveur d'envoi des emails | `localhost`, `1025` (Mailpit) |
| `MAIL_FROM` | Expéditeur des emails | `no-reply@coupdepouce.local` |
| `API_DOCS_ENABLED` | Active la doc de l'API | `false` (`true` en profil `dev`) |

Les couleurs se changent dans `front/src/styles.css`.

**Avant une vraie mise en ligne**, remplacez les informations fictives des pages
« Mentions légales » et « Données personnelles » (`front/src/app/pages/`).

## Lancer les tests

- Back, depuis `back/` avec Docker démarré : `./mvnw test` (sous PowerShell : `.\mvnw.cmd test`)
- Front, depuis `front/` : `npm test -- --watch=false`

## Licence

Code sous licence MIT, voir [LICENSE](LICENSE).
