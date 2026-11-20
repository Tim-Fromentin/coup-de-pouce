# TODO back : tests manquants

Relevé le 2026-11-20. Les services ont des tests Testcontainers, mais aucune route n'est testée par HTTP.

## Couche HTTP (aucun test aujourd'hui)

Tests avec `MockMvc` ou `RestTestClient`, sur la vraie configuration Spring.

- [ ] **`ReservationController`**
  - `POST /api/reservations` : 400 si un champ est manquant, vide ou trop long, ou si l'email est invalide ; 409 si le créneau est déjà pris
  - `POST /api/reservations/confirm` : 404 si le token est inconnu, 410 s'il est expiré, et le token n'apparaît jamais dans la réponse
  - `GET /api/reservations/cancel/{token}` et `POST /api/reservations/cancel` : 404 ou 410 selon le token
- [ ] **`AvailabilityController`** : 400 si `from` / `to` sont absents ou mal formés, 404 si le niveau ou la matière n'existe pas ; la réponse ne contient aucune donnée personnelle de bénévole
- [ ] **`LevelController`**, **`SubjectController`** : 404 pour un niveau inconnu, 400 pour un id qui n'est pas un UUID
- [ ] **`GlobalExceptionHandler`** : une exception imprévue donne un 500 avec le message générique, sans trace ni détail technique dans le `ProblemDetail`
- [ ] **`ApiDocsController`** : `/scalar` et `/v3/api-docs` répondent en profil `dev` et pas dans les autres profils

## Services

- [ ] **`TokenService`** : `createToken()` donne des tokens différents à chaque appel et assez longs ; `hash()` donne toujours le même résultat pour le même token, jamais le token en clair
- [ ] **`ReservationEmailListener`** : l'email part après la création d'une réservation, et une erreur d'envoi ne casse pas la réservation
