# coup-de-pouce
Plateforme de réservation de cours particuliers avec des bénévoles (Spring Boot + Angular)

## Structure

- `back/` : API Spring Boot
- `front/` : application Angular (à venir, #19)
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

## Licence

Tous droits réservés, voir [LICENSE](LICENSE).
