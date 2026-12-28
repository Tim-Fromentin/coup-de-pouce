# TODO front : écarts avec les règles

Relevé le 2026-11-20, en comparant `src/app` avec `front/CLAUDE.md`, la skill `angular-developer` et le `CLAUDE.md` global.
Déjà vérifié : `npm run lint`, `npm run format:check`, `ng build` et `npm test` passent.

## À corriger

- [ ] **`@Injectable({ providedIn: 'root' })` → `@Service()`** (règle `front/CLAUDE.md` + `CLAUDE.md` global, Angular 22).
  - `core/level.service.ts`
  - `core/slot.service.ts`
  - `core/subject.service.ts`
  - `core/reservation.service.ts`
  - `features/reservation/reservation-draft.service.ts`
- [ ] **Lectures HTTP avec `subscribe()` dans le `constructor` → `httpResource`** (skill : `references/http-client.md`, « Prefer `httpResource` for reads »). Les signaux `isLoading` / `errorMessage` faits à la main seraient remplacés par ceux de la ressource.
  - `features/reservation/level-step/level-step.ts` (`GET /api/levels`)
  - `features/reservation/subject-step/subject-step.ts` (`GET /api/levels/{id}/subjects`)
  - `features/reservation/slot-step/slot-step.ts` (`GET` des créneaux, qui dépend du mois affiché)
  - Les `POST` (`summary-step.ts`, `confirmation.ts`) restent avec `HttpClient` + `subscribe()` : c'est ce que la skill recommande pour les mutations.
- [ ] **Dossier en français** : `features/annulation/` → `features/cancellation/` (règle globale : noms de fichiers en anglais). Penser à `app.routes.ts`.
- [ ] **`confirmation.ts`** : `status` et `summary` n'ont ni `protected` ni `readonly`, contrairement aux autres composants.

## Design : passer à la maquette V2

La maquette V2 (« plus de peps ») est la référence ; le thème actuel de `src/styles.css` est encore celui de départ (bleu `#2563eb`, fond blanc, Inter). Détails dans `docs/CONTEXTE.md`, section Design.

- [ ] **Thème `coupdepouce`** dans `src/styles.css` : fond crème `#FFF0D1` (`base-100` ou `base-200`), cartes blanches, texte `#14213D`, `primary` corail `#FF6B4A` avec un texte **bleu marine** dessus (le blanc sur corail ne passe pas le contraste AA), `secondary` turquoise `#19B3A6`, `accent` lilas `#9B8CFF`, erreur `#B42318`.
- [ ] **Style « autocollant »** : bordure 2 px `#14213D` et ombre pleine `4px 4px 0 #14213D` sur les cartes et les boutons (variables `--border` / `--depth` du thème, ou une classe utilitaire).
- [ ] **Polices** : Bricolage Grotesque (titres, 600 et 800) et Atkinson Hyperlegible (texte, 400 et 700), installées avec les paquets `@fontsource` comme Inter, sans Google Fonts. Il faut vérifier que les paquets existent sous ces noms avant d'installer.
- [ ] **Couleur par cycle** (primaire corail, collège turquoise, lycée lilas) dans `level-step`, et **par matière** dans `subject-step` (maths corail, français turquoise, anglais lilas, physique-chimie bleu ciel `#7CC6FE`, SVT jaune `#FFC93C`, histoire-géo rose `#FF9FB2`).
- [ ] **Barre d'étapes multicolore** (`shared/reservation-steps`, `core/layout`).
- [ ] **Revoir chaque écran** avec `Main-V2` (mobile) et `Main-Desktop-V2` (desktop) : non comparé écran par écran pour l'instant.

## À décider

- [ ] **Formulaire de `info-step`** en Reactive Forms (`FormBuilder`). La règle dit de préférer les Signal Forms pour les *nouveaux* formulaires : ce n'est pas obligatoire pour celui-ci, mais ce serait cohérent avec le reste en signaux.
- [ ] **Comparaison de créneaux sans id** : `slot-step.ts` (`isSelected`) compare `startAt` + `location.id`, car `SlotDto` (back) n'a pas d'id. La règle globale demande de comparer par id. C'est à garder si un créneau est un regroupement de disponibilités, sinon il faudrait exposer un id côté back.
- [ ] **Petits composants avec `templateUrl`** (`cancellation`, `loading-indicator`, `bottom-actions`, `form-field`) : la règle préfère un template inline pour les petits composants. C'est facultatif si tu préfères garder des fichiers HTML séparés.

## Specs manquantes

7 fichiers n'ont qu'un `it('should create')`, et 5 n'ont pas de spec. Les cas les plus importants pour la sécurité sont en premier.

- [ ] **`confirmation.spec.ts`** (lien reçu par email, donc entrée non fiable)
  - sans `token` dans l'URL : affiche « lien invalide » et n'appelle pas l'API
  - retire le token de la barre d'adresse (`history.replaceState`)
  - 410 : affiche « lien expiré » ; toute autre erreur : « lien invalide »
  - succès : affiche le récapitulatif et vide le brouillon ; en cas d'erreur, ne le vide pas
- [ ] **`info-step.spec.ts`** (seul formulaire saisi à la main)
  - refuse un prénom vide ou fait seulement d'espaces, un email mal formé, la politique non acceptée
  - n'enregistre rien dans le brouillon tant que le formulaire est invalide
  - change les libellés selon majeur ou mineur
  - un prénom contenant `<script>` s'affiche comme du texte, sans être interprété
- [ ] **`summary-step.spec.ts`**
  - envoie au `POST /api/reservations` exactement les données du brouillon, sans champ en trop
  - 409 (créneau déjà pris) : affiche le message du back et reste sur la page
  - erreur réseau : affiche le message, n'envoie pas deux fois si on clique deux fois
  - succès : mène à `check-email`
- [ ] **`slot-step.spec.ts`**
  - appelle l'API avec le niveau, la matière et les bornes `from` / `to` du mois affiché
  - mois suivant / précédent : recharge les créneaux du bon mois
  - affiche les heures du jour choisi, dans l'ordre, en heure de Paris
  - liste vide, erreur API, Continuer sans créneau choisi
- [ ] **`check-email.spec.ts`** : affiche l'email de l'élève, puis vide le brouillon
- [ ] **`cancellation.spec.ts`** : à écrire avec l'écran d'annulation
- [ ] **`reservation.service.spec.ts`** : bonne URL, bonne méthode et bon corps pour `createReservation` et `confirmReservation`
- [ ] **Services sans spec** : `level.service.spec.ts`, `subject.service.spec.ts`, `slot.service.spec.ts` (URL et paramètres envoyés)
- [ ] **`error.interceptor.spec.ts`** : ajouter 409 et 410 avec un `detail` (message du back affiché), et une erreur qui n'est pas une `HttpErrorResponse`
- [ ] **`reservation-step.guard.spec.ts`** : accès direct à `/reserver/recapitulatif` sans consentement → renvoie à `infos` ; une URL avec `?param` est traitée comme la page sans paramètre
- [ ] **`bottom-actions.spec.ts`** et **`api-error.spec.ts`** : petits, à faire en dernier

## Non vérifié automatiquement

- [ ] **Accessibilité (AXE, WCAG AA)** : aucun outil dans le projet. À passer à la main avec l'extension axe DevTools sur chaque écran du parcours.
