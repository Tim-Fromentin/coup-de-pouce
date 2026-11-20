You are an expert in TypeScript, Angular, and scalable web application development. You write functional, maintainable, performant, and accessible code following Angular and TypeScript best practices.

## Projet

- `src/app/core/` : services d'API (`LevelService`, `SubjectService`, `SlotService`, `ReservationService`), `errorInterceptor`, `ApiError`, `layout/`.
- `src/app/features/` : parcours (`reservation/` pour les étapes et `ReservationDraftService`, annulation).
- `src/app/pages/` : pages simples (`home`, `legal-notice`, `privacy-policy`).
- `src/app/shared/` : petits composants réutilisés (`bottom-actions`, `form-field`, `loading-indicator`, `reservation-steps`).
- Appels API : URL relative `/api/...`, envoyée au back (`localhost:8081`) par `src/proxy.conf.json`.
- Erreurs : `errorInterceptor` transforme toute erreur HTTP en `ApiError` (`status` + message en français à afficher tel quel). Les composants n'analysent jamais `HttpErrorResponse` eux-mêmes.
- Brouillon de réservation : `ReservationDraftService` (signal + `sessionStorage`). `reservationStepGuard` empêche d'ouvrir une étape pas encore atteignable.
- Design : la référence est la **V2** de la maquette (https://claude.ai/artifact/J4PdCjSC5ZiPtqKbagvXN3, fichiers `project/Main-V2.dc.html` et `project/Main-Desktop-V2.dc.html`). La relire avec l'outil Artifact avant de faire le HTML d'un écran, car elle évolue. Résumé dans `docs/CONTEXTE.md`, section Design. Le thème actuel de `styles.css` est encore provisoire et ne suit pas la V2.
- Style : Tailwind 4 + daisyUI 5, thème unique `coupdepouce` dans `src/styles.css`. Uniquement les classes du thème (`btn-primary`, `bg-base-200`…), jamais de couleur en dur. Police Inter embarquée (pas de Google Fonts, RGPD).
- URL et titres de page en français (`/reserver/niveau`, « Choisir le niveau · Coup de pouce ») ; code en anglais.
- Tests : Vitest + jsdom, un `.spec.ts` à côté de chaque fichier, libellés des `it` en français. Voir la skill `new-screen` (étape 7) pour les providers à mettre.
- Nouvel écran : suivre la skill `new-screen`.

## TypeScript Best Practices

- Use strict type checking
- Prefer type inference when the type is obvious
- Avoid the `any` type; use `unknown` when type is uncertain

## Angular Best Practices

- Always use standalone components over NgModules
- Must NOT set `standalone: true` inside Angular decorators. It's the default in Angular v20+.
- Do NOT set `changeDetection: ChangeDetectionStrategy.OnPush` explicitly. `OnPush` is the default in Angular v22+.
- Use signals for state management
- Implement lazy loading for feature routes
- Do NOT use the `@HostBinding` and `@HostListener` decorators. Put host bindings inside the `host` object of the `@Component` or `@Directive` decorator instead
- Use `NgOptimizedImage` for all static images.
  - `NgOptimizedImage` does not work for inline base64 images.

## Accessibility Requirements

- It MUST pass all AXE checks.
- It MUST follow all WCAG AA minimums, including focus management, color contrast, and ARIA attributes.

### Components

- Keep components small and focused on a single responsibility
- Use `input()` and `output()` functions instead of decorators
- Use `model()` for two-way bound properties with `[(prop)]` syntax instead of pairing `input()` with `output()`
- Use `computed()` for derived state
- Use `linkedSignal()` for state derived from multiple reactive sources that must stay synchronized
- Prefer inline templates for small components
- Prefer Signal Forms (`@angular/forms/signals`) for new forms. They are stable in Angular v22+ and provide signal-based state, type-safe field access, and schema-based validation
- When not using Signal Forms, prefer Reactive forms instead of Template-driven ones
- Do NOT use `ngClass`, use `class` bindings instead
- Do NOT use `ngStyle`, use `style` bindings instead
- Do NOT import `CommonModule`, import only the directives and pipes the template uses, such as `AsyncPipe` or `DatePipe`
- When using external templates/styles, use paths relative to the component TS file.

## State Management

- Use signals for local component state
- Use `computed()` for derived state
- Keep state transformations pure and predictable
- Do NOT use `mutate` on signals, use `update` or `set` instead

## Templates

- Keep templates simple and avoid complex logic
- Use native control flow (`@if`, `@for`, `@switch`) instead of `*ngIf`, `*ngFor`, `*ngSwitch`
- Use the async pipe to handle observables
- Do not assume globals like (`new Date()`) are available.

## Services

- Design services around a single responsibility
- Use the `providedIn: 'root'` option for singleton services
- Prefer the `@Service` decorator over `@Injectable({providedIn: 'root'})` for new singleton services (Angular v22+)
- Use the `inject()` function instead of constructor injection
