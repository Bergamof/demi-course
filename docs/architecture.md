# Architecture

Deux modules, pour tester le calcul sans la toolchain Android. Chaque module applique ses propres plugins.

## `domain/` — Kotlin pur, testé dans `domain/src/test`

- `Models.kt` — `StepSpec` sert **à la fois** d'étape et de modèle (modèle = + `id`/`name`) : ne pas créer de type `Template`. `MAX_REPS = 99` borne les répétitions (saisie, validation et calcul).
- `PaceMath.kt` — parsing et formatage `mm.ss` et distance, `piece()`/`metrics()` (allure simple ou plage × distance ou durée → enveloppe distance/temps). Allure = secondes par unité de distance ; étape en distance : `dMin == dMax` ; en durée : `tMin == tMax`.
- `Draft.kt`, `DraftLogic.kt` — brouillon de la feuille d'édition (`Draft`, `SheetState`, `FieldKey`, `fieldOrder`), validation (`DraftValidation.validate`), `withTemplate`/`withRepsBumped`/`toDraft`/`toStepSpec` : toute la logique pure de l'éditeur.
- `Formatting.kt` — textes d'affichage (puces, totaux, marqueur de demi-tour), port du `renderVals()` du prototype.
- `SeanceJson.kt` — encodage et décodage JSON de ce qui est stocké (tolérant : champ inconnu ignoré, JSON corrompu → liste vide ou réglages par défaut).
- `SessionCalculator.kt` — aplatit les étapes en segments effort/récupération, somme, puis cherche le demi-tour à la moitié de la distance **ou** de la durée (`HalfBy`). Un segment compte pour le **milieu** de son enveloppe : une plage d'allure ne l'élargit pas.

## `app/` — Jetpack Compose

- `data/SeanceRepository.kt` — seule persistance : un DataStore, trois blobs JSON (étapes, modèles, réglages). Lu **une fois** au démarrage par le ViewModel, qui est le seul écrivain (état mémoire = source de vérité).
- `ui/SeanceViewModel.kt` + `ui/UiState.kt` — orchestration seulement : un seul `SheetState` (domain) pour une feuille réutilisée trois fois (`STEP`, `TEMPLATE`, `SETTINGS`). `lastDeleted` porte l'étape supprimée pour le bandeau « Annuler ».
- `ui/components/SheetFocusController.kt` + `SeanceTextField.kt` — clavier de la feuille (voir `.claude/rules/compose.md`).
- `ui/theme/Theme.kt` — `SeanceColors`, reflet des variables CSS du prototype.

Flux principal : saisie → `Draft` → `DraftValidation` → `toStepSpec()` → `SeanceViewModel` (état + DataStore) → `SessionCalculator` → `Formatting` → écran.

## Règles fonctionnelles

- `mm.ss` en **saisie** : `1.30` = 1 min 30 s ; un seul chiffre après le séparateur = unités (`2.1` = `2.01`) ; secondes ≥ 60 rejetées. En **affichage** : `3m02s`, `3m02s/km`, sans partie nulle — divergence voulue avec le prototype.
- Récupération (si activée) après **chaque** répétition, la dernière comprise. Défaut : plage 9.00–11.00 (`AppSettings.recovery`, éditable dans les réglages, préremplit les nouvelles étapes).
- Répétitions : 1 à 99 (message « Répétitions : de 1 à 99 »).
- Un modèle exige au moins l'allure **ou** la longueur. L'appliquer copie toujours les répétitions et le nom ; l'allure, la longueur et la récupération seulement si le modèle les définit.
- Le marqueur de demi-tour indique aussi le reste du **segment** (une répétition ou une récupération, jamais les répétitions suivantes : `TurnPoint.restDistance`/`restTime`). Une récupération s'exprime toujours en temps, un effort selon la `measure` de son étape : valeur exacte, pas dérivée de l'allure.
- Un demi-tour pile à la frontière de deux segments appartient au **début** du suivant.
- Réglages (`AppSettings`) : thème `SYSTEM`/`LIGHT`/`DARK`, demi-tour à mi-distance ou mi-durée (`halfBy`), unité km ou mile (libellés seulement : pas de conversion des valeurs saisies).
- Supprimer une étape propose « Annuler » quelques secondes ; « Réinitialiser » demande confirmation.

Le « pourquoi » de ces règles est dans la conversation de conception (`chats/chat1.md`, `chats/chat2.md`) ; le prototype de référence (textes, espacements, formules) est `project/Séance.dc.html`.
