---
name: new-screen
description: Checklist pour ajouter un écran au front Angular (HTML statique → logique → service → route → specs). À utiliser quand une issue demande une nouvelle page ou une nouvelle étape du parcours.
---

# Nouvel écran

Suivre les étapes dans l'ordre. Une étape = un commit (`feat:`, `style:` ou `test:`, corps `Refs #<n>`).
Claude décrit chaque étape en quelques lignes (objectif, noms à utiliser, emplacement), puis Tim code. Claude n'écrit le code que si Tim dit « fais-le ».

1. **Lire l'issue** (`gh issue view <n>`) et `docs/CONTEXTE.md` : données affichées, actions, états (chargement, erreur, vide, sélectionné), critère « Terminé quand ».
2. **Composant** : `npx ng generate component <dossier>/<nom>` depuis `front/` (`features/` pour un parcours, `pages/` pour une page simple, `shared/` si réutilisé). Noms en anglais, kebab-case.
3. **HTML statique** (Claude le fournit) : d'abord relire l'écran dans la maquette V2 (outil Artifact, `project/Main-V2.dc.html` pour le mobile et `project/Main-Desktop-V2.dc.html` pour le desktop, lien dans `front/CLAUDE.md`). Ensuite Tailwind + daisyUI, uniquement les classes du thème (jamais de couleur en dur). Contenu d'exemple en dur, tous les états visibles, aucune syntaxe Angular (`@if`, `@for`, `{{ }}`, `(click)`…). Claude indique en une ligne quel élément correspond à quel signal ou quelle méthode.
4. **Service** dans `core/` si l'écran appelle l'API : `@Service()` + `inject(HttpClient)`. URL relative `/api/...` (le proxy de dev l'envoie au back). Les erreurs arrivent déjà en `ApiError` grâce à `errorInterceptor`.
5. **Logique** du composant (Tim) :
   - signaux et `computed()`, jamais de tableau ou d'objet modifié sur place ;
   - lecture : `httpResource` ; envoi : `HttpClient` + `subscribe()` ;
   - état du parcours dans `ReservationDraftService`, comparaisons par `id` ;
   - brancher le HTML statique (`@if`, `@for`, bindings).
6. **Route** dans `app.routes.ts` : `loadComponent`, `title` en français (« … · Coup de pouce »), chemin en français, `canActivate: [reservationStepGuard]` si c'est une étape du parcours.
7. **Specs** `<nom>.spec.ts` (Vitest), à côté de chaque fichier :
   - `provideRouter([])`, `provideHttpClient(withInterceptors([errorInterceptor]))`, `provideHttpClientTesting()` ; `HttpTestingController.verify()` dans `afterEach` ; `sessionStorage.clear()` dans `beforeEach` ;
   - un `it` par cas : affichage normal, chaque erreur API (message affiché), liste vide, action sans sélection, navigation vers l'étape suivante, accès refusé par le guard ;
   - libellés des `it` en français.
8. **Vérifier** depuis `front/` : `npm test -- --watch=false`, `npm run lint`, `npm run format:check`, `npm run build`. Puis Tim teste dans le navigateur (`npm start`, back lancé) et passe axe DevTools sur l'écran.
