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

## Design : maquette V1

La maquette V1 (« sobre ») est la référence. Le thème, les polices et les écrans du parcours sont faits. Détails dans `docs/CONTEXTE.md`, section Design.

- [ ] **Calendrier** (`slot-step`) : l'en-tête affiche l'année puis le mois, la maquette montre « Novembre 2026 » sur une ligne.
- [ ] **`check-email`** : lien « Je me suis trompé d'email » absent. L'écran vide le brouillon à l'arrivée, il faudra le garder pour pouvoir revenir à `infos`.
- [ ] **États à regarder à l'écran** : réservation confirmée, lien expiré, annulation, créneau déjà pris (409).
- [ ] **Captures du `README.md`** à refaire.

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
