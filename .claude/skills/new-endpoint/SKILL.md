---
name: new-endpoint
description: Checklist pour ajouter un endpoint REST au back Spring Boot (requête → DTO → mapper → service → controller → test). À utiliser quand une issue demande une nouvelle route API.
---

# Nouvel endpoint

Suivre les étapes dans l'ordre. Une étape = un commit (`feat:` ou `test:`, corps `Refs #<n>`).

1. **Lire l'issue** (`gh issue view <n>`) : route, paramètres, réponse, cas d'erreur, critère « Terminé quand ».
2. **Requête** dans `repositories` : méthode dérivée si elle suffit, sinon `@Query` JPQL.
   - Noms des champs d'entité, pas des colonnes SQL.
   - Chaque `:param` a son `@Param("param")`.
   - Heure courante passée en paramètre, jamais calculée dans la requête.
3. **DTO** `record` dans `dto` : uniquement ce que le front affiche, aucune donnée personnelle de bénévole.
4. **Mapper** statique dans `mappers` : `public static XxxDto mapToDto(Entity e)`.
5. **Service** dans `services` :
   - `@Transactional(readOnly = true)` pour une lecture ;
   - vérifie les entrées et lève `NotFoundException` (404), `BadRequestException` (400), `ConflictException` (409) ou `ExpiredException` (410) ;
   - heure via le bean `Clock`, dates de l'API lues en `Europe/Paris`.
6. **Controller** dans `controllers` : `@PathVariable` pour les ids de la route, `@RequestParam` pour les filtres (`@DateTimeFormat(iso = ISO.DATE)` pour les `LocalDate`). Il n'appelle que le service.
7. **Test** Testcontainers dans `src/test` : `@SpringBootTest @Import(TestcontainersConfiguration.class) @Transactional`.
   - Arrange / Act / Assert, AssertJ.
   - Au moins une donnée témoin qui ne doit pas sortir.
   - `Clock.fixed` si le résultat dépend de la date.
8. **Vérifier** : `.\mvnw.cmd test` depuis `back/`, puis l'appel dans Swagger (http://localhost:8081/swagger-ui.html) avec le seed de dev.
