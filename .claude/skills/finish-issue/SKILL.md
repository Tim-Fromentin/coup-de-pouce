---
name: finish-issue
description: Termine une issue GitHub du projet (tests, push, PR vers develop, puis après merge mise à jour de develop et vérification de la fermeture).
disable-model-invocation: true
---

# Finir une issue

1. **Vérifier l'issue** : `gh issue view <n>`. Chaque case et le « Terminé quand » doivent être couverts. Signaler ce qui manque au lieu de continuer.
2. **Tests**, front et back :
   - vérifier que chaque fichier ajouté ou modifié par l'issue a ses tests (`.spec.ts` côté front, test Testcontainers côté back), avec les cas listés dans `CLAUDE.md` (section Git). S'il en manque, lister les cas manquants et s'arrêter : Tim les écrit, sauf s'il dit « fais-le » ;
   - lancer `.\mvnw.cmd test` depuis `back/` (Docker démarré), puis `npm test -- --watch=false`, `npm run lint`, `npm run format:check` et `npm run build` depuis `front/`. Le hook de push refait ces vérifications, mais les lancer ici montre les erreurs plus tôt ;
   - si une étape échoue, s'arrêter et montrer l'erreur.
3. **État Git** : `git status` propre. Tous les commits ont un préfixe (`feat:`, `fix:`, `test:`, `chore:`, `build:`, `style:`), `Refs #<n>` dans le corps et aucune mention de Claude.
4. **Push** : `git push -u origin <branche>`. Jamais de force push.
5. **PR** vers `develop` : `gh pr create --base develop`.
   - Titre au format des commits.
   - Corps : ce qui a été fait, les choix importants, les tests, ce qui reste hors périmètre.
   - Dernière ligne : `Closes #<n>`. Aucune mention de Claude.
   - Donner le lien de la PR.
6. **Ne pas merger** sans demande explicite. Si demandé : `gh pr merge <pr> --merge`.
7. **Après le merge** :
   - `git checkout develop` puis `git pull --ff-only` ;
   - vérifier que l'issue est fermée (`gh issue view <n> --json state`) ;
   - proposer l'issue suivante.
