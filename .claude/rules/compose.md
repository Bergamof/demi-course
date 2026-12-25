---
paths:
  - "app/src/**"
---

# Compose et application

- Clavier de la feuille (voulu, voir `chats/chat1.md`) : Entrée (ou « suivant ») avance **et sélectionne** le texte, soumet au dernier champ ; Tab avance **sans** sélectionner. La sélection n'a lieu qu'à l'ouverture de la feuille ou à une avance explicite : ne pas câbler de select-all sur le gain de focus.
- `fieldOrder(sheet)` (domain) est la seule source de vérité de la chaîne de focus ; `Draft.toStepSpec()` la seule conversion brouillon → étape.
- Couleurs : `LocalSeanceColors.current`, pas `MaterialTheme.colorScheme`.
- Accessibilité : cibles tactiles ≥ `MIN_TOUCH_TARGET` (le dessin reste petit), `clickable(onClickLabel, role)`, glyphes décoratifs en `clearAndSetSemantics {}`, libellés de champ dérivés de `FieldKey` dans `SeanceTextField`.
- Ne pas collecter le flux DataStore en continu : il écraserait l'état optimiste (scintillement, étapes ressuscitées).
- Textes d'interface en français. Pas de tests ici : toute logique pure va dans `domain/`.
