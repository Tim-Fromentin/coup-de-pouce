# Coup de pouce

Plateforme de réservation de cours particuliers gratuits donnés par des bénévoles.
Le contexte complet (parcours élève, RGPD, décisions) est dans `docs/CONTEXTE.md` : le lire avant toute question fonctionnelle.

## Stack

- `back/` : Java 25, Spring Boot 4, Spring Data JPA (Hibernate 7), PostgreSQL 17, Flyway, springdoc (spec OpenAPI) + Scalar (doc).
- `front/` : Angular 22 (composants standalone, sans SSR), ESLint (angular-eslint) et Prettier. Commandes depuis `front/` : `npm start` (http://localhost:4200), `npm run lint`, `npm run format`, `npm test -- --watch=false`.
- Tests : JUnit 5, AssertJ, Testcontainers (Postgres dans Docker) pour le back ; Vitest (jsdom) pour le front.

## Commandes

Toutes depuis `back/`, avec Docker Desktop démarré.

| But | Commande (PowerShell) |
|---|---|
| Démarrer Postgres + Mailpit | `docker compose up -d` |
| Lancer l'API en dev | `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"` |
| Lancer les tests | `.\mvnw.cmd test` |
| Recharger le seed de dev | `docker compose down -v` puis `docker compose up -d` |

- API : http://localhost:8081 (doc Scalar : `/scalar`, spec : `/v3/api-docs`, en profil `dev` uniquement), Postgres : `localhost:5433`, Mailpit : http://localhost:8025.
- Les secrets sont dans `back/.env` (copié depuis `.env.example`), jamais commité.

Les règles propres au back (base de données, architecture, tests) sont dans `back/CLAUDE.md`, celles du front (Angular) dans `front/CLAUDE.md`.

## Erreurs

Les exceptions métier héritent de `GlobalException`. `GlobalExceptionHandler` les traduit en `ProblemDetail` :

| Exception | Statut |
|---|---|
| `BadRequestException` | 400 |
| `NotFoundException` | 404 |
| `ConflictException` | 409 |
| `ExpiredException` | 410 |
| toute autre | 500, message générique et log |

Les messages d'erreur sont en français et vouvoient l'utilisateur.

## Git

- Branches `feat/<n>-<sujet>` (ou `fix/`, `chore/`) créées depuis `develop`. PR vers `develop`.
- Commits : `feat:`, `fix:`, `test:`, `chore:`, `build:`, `style:` + titre en anglais. Corps avec `Refs #<n>`.
- La PR se termine par `Closes #<n>`. Merge avec `--merge`, pas de squash.
- Avant chaque push, les tests couvrent ce qui a été développé, front et back, pour une app la plus sûre possible :
  - front : chaque composant, service, guard et interceptor a son `.spec.ts` ;
  - back : chaque endpoint a son test Testcontainers ;
  - cas à couvrir : le cas normal, chaque erreur API (400, 404, 409, 410, réseau coupé), les entrées vides, invalides ou trop longues, l'accès direct à une étape interdite, et aucune donnée qui sort alors qu'elle ne doit pas ;
  - s'il en manque, Claude liste les cas manquants (noms des `describe` / `it`, ou des méthodes de test). Tim les écrit, sauf s'il dit « fais-le ».
- Le hook `.claude/hooks/pre-push-checks.sh` bloque tout `git push` de Claude si les tests back, les tests front, le lint, le format ou le build échouent.
- Pas de force push.
- Aucun co-auteur ni mention de Claude dans les commits et les PR.

## Aide à Tim

- Quand Claude décrit une étape, il donne directement les noms à utiliser : classes, records, méthodes, routes et fichiers.

