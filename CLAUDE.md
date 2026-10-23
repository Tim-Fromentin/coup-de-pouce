# Coup de pouce

Plateforme de réservation de cours particuliers gratuits donnés par des bénévoles.
Le contexte complet (parcours élève, RGPD, décisions) est dans `docs/CONTEXTE.md` : le lire avant toute question fonctionnelle.

## Stack

- `back/` : Java 25, Spring Boot 4, Spring Data JPA (Hibernate 7), PostgreSQL 17, Flyway, springdoc (spec OpenAPI) + Scalar (doc).
- `front/` : Angular 22 (composants standalone, sans SSR), ESLint (angular-eslint) et Prettier. Commandes depuis `front/` : `npm start` (http://localhost:4200), `npm run lint`, `npm run format`.
- Tests : JUnit 5, AssertJ, Testcontainers (Postgres dans Docker).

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

## Base de données

- Le schéma vient uniquement de Flyway (`db/migration/V<n>__*.sql`), Hibernate est en `ddl-auto: validate`.
- Ne jamais modifier une migration déjà mergée : en créer une nouvelle.
- `db/seed-dev/R__seed_dev.sql` n'est chargé qu'en profil `dev`. Les tests n'ont que V1 + V2, sans seed.
- Les dates sont des `Instant` stockés en UTC. L'API reçoit des `LocalDate`, lues dans le fuseau `Europe/Paris`.
- Période : `startAt >= début and startAt < fin` (fin exclue).

## Architecture back

Package racine : `fr.coupdepouce.back`.

- `controllers` → `services` → `repositories`. Un controller n'appelle jamais un repository.
- Les réponses sont des DTO `record` dans `dto`, construits par un mapper statique dans `mappers` (ex. `AvailabilityMapper.mapToDto`).
- Un DTO public ne contient jamais de données personnelles d'un bénévole.
- Les services de lecture sont en `@Transactional(readOnly = true)`.
- L'heure courante passe par le bean `Clock` (`config/ClockConfig`), jamais par `Instant.now()` seul.
- Injection par constructeur, pas de `@Autowired` sur les champs (sauf dans les tests).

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

## Tests

- Tests d'intégration : `@SpringBootTest @Import(TestcontainersConfiguration.class) @Transactional`.
- Structure Arrange / Act / Assert, assertions AssertJ.
- Chaque test contient une donnée témoin qui ne doit pas sortir, pour prouver que le filtre agit.
- Les tests qui dépendent de la date utilisent un `Clock.fixed`.

## Git

- Branches `feat/<n>-<sujet>` (ou `fix/`, `chore/`) créées depuis `develop`. PR vers `develop`.
- Commits : `feat:`, `fix:`, `test:`, `chore:`, `build:`, `style:` + titre en anglais. Corps avec `Refs #<n>`.
- La PR se termine par `Closes #<n>`. Merge avec `--merge`, pas de squash.
- Pas de force push.
- Aucun co-auteur ni mention de Claude dans les commits et les PR.

