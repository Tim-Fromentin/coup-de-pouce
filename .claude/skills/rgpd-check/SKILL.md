---
name: rgpd-check
description: Vérifie le respect du RGPD sur le code d'une issue ou sur tout le projet (données collectées, consentement, durée de conservation, fuites dans les logs, DTO, emails ou services tiers). À utiliser quand une issue touche aux données de l'élève, aux emails, aux logs ou à la politique de confidentialité, et avant de finir une issue qui ajoute un champ.
---

# Vérification RGPD

Référence : section « RGPD » de `docs/CONTEXTE.md`. Ne modifie aucun fichier : liste les constats, du plus grave au moins grave, avec le fichier, la ligne, le risque pour l'élève et la règle en cause. Termine par une question à Tim sur le point le plus grave.

Périmètre : le diff de la branche (`git diff develop...HEAD`) ou, si Tim le demande, tout le projet.

## Grille

1. **Minimisation** : seules sont collectées les données prévues (prénom de l'élève, email, majeur ou non). Tout nouveau champ personnel (téléphone, nom, âge exact, adresse…) est un constat, sauf s'il est validé dans `docs/CONTEXTE.md`.
2. **Consentement** : la date d'acceptation de la politique de confidentialité est enregistrée. Il est impossible de réserver sans l'accepter, côté front **et** côté back (validation du `POST`). Pour un mineur, les textes s'adressent au parent.
3. **Durée de conservation** : toute table ou colonne qui contient une donnée personnelle est supprimée par la purge (`ReservationCleanupService`, `app.retention.reservation-months`, 3 mois après la date du cours). Les réservations non confirmées expirent aussi. Une nouvelle table hors purge est un constat.
4. **Fuites dans les logs** : aucun prénom, email, token ou corps de requête dans les `log.*`, les messages d'exception ou les `ProblemDetail`. On logue des ids, jamais des données.
5. **Fuites dans l'API** : un DTO public ne contient ni l'email de l'élève, ni des données personnelles d'un bénévole. Une réponse d'erreur ne dit pas si un email existe (même réponse dans tous les cas).
6. **Tokens** : ils sont stockés hachés (`TokenService.hash`), ont une durée de vie, sont à usage unique, et sont retirés de l'URL côté front après lecture.
7. **Emails** : ils ne contiennent que le nécessaire (créneau, lieu, liens), et le lien d'annulation est présent.
8. **Front** : aucun service tiers qui reçoit l'IP du visiteur (Google Fonts, CDN, analytics, cartes, vidéos). Le brouillon dans `sessionStorage` (prénom, email) est vidé à la fin du parcours (`ReservationDraftService.clear()`) et mentionné dans la politique.
9. **Politique de confidentialité** (`pages/privacy-policy`) : elle reflète la réalité du code (données, durée, responsable = l'association, contact pour la suppression). Tout écart entre le code et la page est un constat.
10. **Droits** : une suppression sur demande est possible (procédure ou script documenté).

## Sortie

- Un tableau : gravité (bloquant / à corriger / à vérifier), fichier:ligne, constat, règle.
- Les points vérifiés sans problème, en une ligne chacun.
- Ce qui n'a pas pu être vérifié depuis le code (hébergement, sauvegardes, registre des traitements de l'association).
