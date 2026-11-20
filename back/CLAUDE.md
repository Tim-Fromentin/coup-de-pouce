# Back

## Base de données

- Le schéma vient uniquement de Flyway (`db/migration/V<n>__*.sql`), Hibernate est en `ddl-auto: validate`.
- Ne jamais modifier une migration déjà mergée : en créer une nouvelle.
- `db/seed-dev/R__seed_dev.sql` n'est chargé qu'en profil `dev`. Les tests n'ont que les migrations de `db/migration`, sans seed.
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

## Tests

- Tests d'intégration : `@SpringBootTest @Import(TestcontainersConfiguration.class) @Transactional`.
- Structure Arrange / Act / Assert, assertions AssertJ.
- Chaque test contient une donnée témoin qui ne doit pas sortir, pour prouver que le filtre agit.
- Les tests qui dépendent de la date utilisent un `Clock.fixed`.
