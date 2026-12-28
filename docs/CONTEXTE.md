# Contexte du projet « Coup de pouce »

Ce document résume les décisions prises avant le début du développement.
Il sert de référence pour toute personne qui rejoint le projet.

## 1. Le projet

Application web (PWA) de réservation de cours particuliers **gratuits**, donnés
par des profs **bénévoles**, pour les familles de la ville.

- Pensé pour les associations de soutien scolaire.
- L'identité de l'association (nom, logo, couleurs, textes) est dans la **configuration de
  l'instance**, jamais dans le code : l'appli doit pouvoir servir à une autre
  structure avec un thème neutre.
- Côté parents : **vouvoiement**, aucune inscription, aucun compte.

## 2. Périmètre

Seul le parcours des familles est développé : réservation, validation par email et
annulation. L'espace bénévole et l'administration ne sont pas prévus.

## 3. Parcours élève

```
Accueil → Niveau → Matière → Créneau (date + heure) → Infos → Récapitulatif → Validation par email
```

- **Créneau** : calendrier fait maison. Seuls les créneaux où au moins un
  bénévole est disponible sont affichés, avec leur lieu.
- **Bénévole attribué automatiquement** : le parent ne choisit pas le prof. Si
  plusieurs bénévoles ont le même créneau, c'est celui qui l'a ajouté en premier.
- **Infos** : première question, l'élève est-il majeur ?
  - majeur : « Votre prénom », « Votre email » ;
  - mineur : « Prénom de l'enfant », « Email du parent » ;
  - case obligatoire d'acceptation de la politique de confidentialité.
- **Récapitulatif** avant confirmation, avec possibilité de modifier chaque étape.
- **Validation par email** : la réservation est mise en attente et un lien
  valable **30 minutes** est envoyé. Passé ce délai, le créneau est libéré.
  Pages : « Vérifiez vos emails », « Réservation confirmée », « Lien expiré ».
- **Emails de confirmation** au parent (ou à l'élève majeur) et au bénévole,
  chacun avec un lien d'annulation.
- **Annulation en deux temps** : le lien ouvre un récap (GET), l'annulation se
  fait par un bouton (POST), pour que les messageries qui ouvrent les liens
  automatiquement n'annulent rien. L'autre personne est prévenue par email.
- **Anti-spam** : limite de réservations par email et par adresse IP.

## 4. Bénévoles

Pas d'espace bénévole : bénévoles, matières, niveaux et créneaux sont ajoutés
directement en base par script.

## 5. RGPD

- Données stockées : prénom de l'élève, email, majeur ou non. Pas de téléphone.
- Date d'acceptation de la politique de confidentialité enregistrée.
- Élève mineur : c'est le parent qui réserve et donne son consentement.
- Suppression automatique **3 mois après la date du cours**, ou avant sur
  demande (adresse de contact dans la politique de confidentialité).
- L'**association qui utilise l'appli est responsable du traitement**.

## 6. Stack technique

### Back-end
- Java 25, Spring Boot 4
- Spring Data JPA, PostgreSQL, Flyway (migrations)
- Spring Mail + Thymeleaf (emails), `@Scheduled` (expiration des réservations non validées, purge à 3 mois)
- Bucket4j (limitation de débit par adresse IP)
- springdoc-openapi (spec `/v3/api-docs`) + Scalar (doc `/scalar`), en profil `dev` uniquement ; erreurs au format `ProblemDetail`

### Front-end
- Angular 22 (composants standalone, signals), tests Vitest
- Tailwind CSS 4 + daisyUI 5 : un seul thème `coupdepouce`, dans `front/src/styles.css`
- Services d'API écrits à la main dans `front/src/app/core/` (pas de client généré pour l'instant)
- Proxy `/api` en développement ; PWA plus tard

### Dev local
- Docker Compose : PostgreSQL et Mailpit (pour lire les emails envoyés en dev)

### Déploiement (prévu, pas encore en place)
- VPS (Hostinger ou autre) + Docker Compose + Caddy (HTTPS)
- GitHub Actions : build puis publication des images sur GHCR
- Comptes d'hébergement et nom de domaine au nom de l'association

## 7. Licence

- Code open source sous licence **MIT**, voir [LICENSE](../LICENSE).

## 8. Design

Le front suit la maquette V1 (« sobre »). Le thème est dans `front/src/styles.css` :

- Fond blanc, texte et bouton principal bleu marine `#14213D`, bordures fines.
- Jaune `#FFC93C` pour le logo et les mots mis en avant, jaune clair `#FFE38A`
  pour les choix sélectionnés, l'étape en cours et les jours disponibles.
- Sur ordinateur : étapes nommées dans l'en-tête et encart « Votre réservation »,
  rempli au fur et à mesure des choix.
- Polices : Bricolage Grotesque (titres) et Atkinson Hyperlegible (texte),
  embarquées dans l'appli (pas de Google Fonts, RGPD).

## 9. Règles retenues

- Élève mineur : ce sont les parents qui réservent.
- Pas de visio : chaque créneau a un lieu.
- Deux jetons d'annulation par réservation : un pour le parent, un pour le bénévole.
