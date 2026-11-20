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

La référence détaillée (dictionnaire de données, liste des routes) est le
*Dossier de conception* sur Notion. Ce fichier n'en garde que l'essentiel.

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

## 4. Bénévoles et admins

- **Phase 1** : pas d'espace bénévole. Bénévoles, matières, niveaux et créneaux
  sont ajoutés directement en base par script.
- **Phase 2 (dashboard)** : connexion des bénévoles et des admins par lien
  magique, sans inscription publique. Le lien n'est envoyé qu'aux comptes
  actifs, avec une réponse identique dans tous les cas.

## 5. RGPD

- Données stockées : prénom de l'élève, email, majeur ou non. Pas de téléphone.
- Date d'acceptation de la politique de confidentialité enregistrée.
- Élève mineur : c'est le parent qui réserve et donne son consentement.
- Suppression automatique **3 mois après la date du cours**, ou avant sur
  demande (adresse de contact dans la politique de confidentialité).
- L'**association est responsable du traitement**.

## 6. Stack technique

### Back-end
- Java 25, Spring Boot 4
- Spring Data JPA, PostgreSQL, Flyway (migrations)
- Spring Security avec `oneTimeTokenLogin` (lien magique) : phase 2 seulement
- Spring Mail + Thymeleaf (emails), `@Scheduled` (expiration des réservations non validées, purge à 3 mois)
- Bucket4j (limitation de débit) : prévu, **pas encore en place** ; Cloudflare Turnstile plus tard si besoin
- springdoc-openapi (spec `/v3/api-docs`) + Scalar (doc `/scalar`), en profil `dev` uniquement ; erreurs au format `ProblemDetail`

### Front-end
- Angular 22 (composants standalone, signals), tests Vitest
- Tailwind CSS 4 + daisyUI 5 : un seul thème `coupdepouce`, provisoire, dans `front/src/styles.css` (à aligner sur la maquette V2) ; thème neutre plus tard
- Services d'API écrits à la main dans `front/src/app/core/` (pas de client généré pour l'instant)
- Proxy `/api` en développement ; PWA plus tard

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

- Maquette cliquable : https://claude.ai/artifact/J4PdCjSC5ZiPtqKbagvXN3
  - **V2 « plus de peps » : la référence** (`Main-V2` mobile, `Main-Desktop-V2`
    desktop). Fond crème `#FFF0D1`, texte bleu marine `#14213D`, style
    « autocollant » (bordure 2 px marine, ombre pleine 4 px), bouton principal
    corail `#FF6B4A`, une couleur par cycle (primaire corail, collège turquoise
    `#19B3A6`, lycée lilas `#9B8CFF`) et par matière, barre d'étapes
    multicolore. Polices : Bricolage Grotesque (titres) et Atkinson
    Hyperlegible (texte), à embarquer dans l'appli (pas de Google Fonts, RGPD).
  - V1 « sobre » (bleu marine + jaune fluo) : remplacée par la V2. Ses écrans
    d'erreur, de chargement et ses emails restent la référence tant qu'ils
    n'ont pas de version V2.
- Maquette basse fidélité sur Figma (page « low fidelity »). Points relevés à
  la relecture : rendre la barre de progression cohérente, agrandir boutons et champs, placer le récap avant la
  validation, ajouter l'écran de confirmation, corriger la signature et les
  fautes.

## 9. Organisation

- Tableau : https://github.com/users/Tim-Fromentin/projects/8
  (champs *Estimation (soirées)* et *Difficulté*).
- Préfixes des tickets : `[DÉCISION]`, `[OTHER]`, `[BACK]`, `[FRONT]`.
- Ordre du back : #2 monorepo → #3 Spring Boot + Docker → #4 schéma Flyway →
  #5 entités + script de données → #6 `GET /api/levels` → #7 matières d'un
  niveau → #8 créneaux libres → #9 création d'une réservation → #40 validation
  → #10 emails → #11 annulation. Les tickets marqués « (phase 2) » attendent.
- Front en parallèle à partir de #19 (mise en place d'Angular).

## 10. Points encore ouverts

- Réponses de l'association (ticket #1, notées sur la maquette) : bénévoles ajoutés par
  l'admin uniquement, après vérification ; mineurs : ce sont les parents qui
  réservent ; hébergement et nom de domaine au nom de l'asso, financés par
  elle ; pas de visio, chaque créneau a un lieu ; limites anti-spam fixées par
  Tim.
- Encore ouvert : durée des cours (1 h pour tous ?), un élève par cours ou
  petits groupes, logo et couleurs officielles, textes légaux (responsable,
  contact), qui valide le design côté association.
- Deux jetons d'annulation (parent et bénévole) : faits dans le schéma
  (`V1__initial_schema.sql`), à reporter dans le dictionnaire de données sur
  Notion.
