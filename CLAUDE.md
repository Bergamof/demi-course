# demi-course

App Android pour planifier **une** séance de course (allure cible, distance ou durée, répétitions, récupération) et calculer où faire demi-tour. Pas d'historique : une séance à la fois, stockée sur le téléphone. Portée depuis un prototype Claude Design (`project/`, `chats/` : à n'ouvrir que pour trancher un comportement qui semble arbitraire).

## Stack
- Kotlin, Jetpack Compose, Gradle (wrapper) + AGP, DataStore Preferences + kotlinx.serialization. `minSdk 26`, `compileSdk 37.1`, `targetSdk 37`. Versions des dépendances : `gradle/libs.versions.toml`.
- JDK 25 (Temurin) pour Gradle, bytecode Java 21 ; épinglé dans `.sdkmanrc`, source de vérité lue par la CI. Activation : voir le README.
- Packages : `com.demicourse.domain` (module `domain`), `com.demicourse.seance` (module `app`).

## Commandes
- Lint : `./gradlew ktlintCheck` ; correction : `./gradlew ktlintFormat` (règles : `.editorconfig`)
- Tests : `./gradlew :domain:test` (une classe : `--tests "*PaceMathTest"`)
- Build : `./gradlew :app:assembleDebug` ; Android Lint : `./gradlew :app:lintDebug`
- Installer sur un téléphone (ADB) : `./scripts/deploy.sh` (`--help`)
- **Session cloud** : pas de SDK Android, `:app` ne compile pas. Avec `export ANDROID_HOME=<dossier vide>`, `ktlintCheck` et `:domain:test` tournent. Maven Central peut répondre 429 : réessayer. Une modification de `app/` n'est vérifiée que par la CI : relire imports et signatures avant de pousser.

## Contexte et outils MCP
- Connecteurs claude.ai coupés (`disableClaudeAiConnectors` dans `.claude/settings.json`) ; en session cloud, ils se gèrent côté claude.ai.
- Serveurs MCP du projet : aucun. Un nouveau besoin s'ajoute dans `.mcp.json`, avec accord d'Adrien.

## CI
- `.github/workflows/ci.yml`, sur chaque PR, push `main` et chaque lundi : `lint` (ktlint), `test` (domain), `build` (APK debug et release, Android Lint), `security` (gitleaks, Semgrep), `dependencies` (Trivy sur les dépendances embarquées dans l'APK) → job `report` qui commente la PR. Toute nouvelle vérification va aussi dans les `needs` de `report` et dans les vérifications obligatoires de `main`.
- `.github/workflows/release.yml` : **manuel** (`workflow_dispatch`, `main`) ; tag `yyyy.MM.dd-N`, APK signé et `.sha256`. Merger ne publie rien.
- Dependabot (`.github/dependabot.yml`) : Gradle et actions, hebdomadaire.

## Équipe d'agents (`.claude/agents/`)
| Agent | Rôle | Modèle |
|---|---|---|
| Chef Bouillon (session principale) | seul développeur : code, CI/CD, arbitrage | celui de la session |
| `gardien-du-phare` | UX & accessibilité Android | `sonnet` |
| `turbo-escargot` | performances | `sonnet` |
| `cerbere-le-paranoiaque` | sécurité & CVE | `opus` |
| `maniaque-du-plumeau` | clean code & architecture | `sonnet` |
| `capitaine-assertion` | stratégie de tests | `sonnet` |
| `madame-irma-des-versions` | versions & compatibilités | `haiku` |

Les spécialistes ne modifient aucun fichier : ils rendent des rapports que le chef suit.

## Méthode de travail
- Choix structurant non tranché, ou remise en cause d'un choix validé (périmètre, architecture, dépendance) : demander à Adrien.
- Boucle : le chef développe → rapports des seuls spécialistes concernés → corrections → nouvelle passe, jusqu'à zéro bloquant ou majeur. Recommandation contestable : le chef tranche et justifie ; enjeu significatif → Adrien.
- Réutiliser les spécialistes existants, jamais de suppression sans accord d'Adrien ; piège appris → enrichir sa définition. `model:` toujours explicite, changé d'un cran seulement sur preuve et consigné dans `docs/decisions.md`.

## Définition de « done » (sauf indication contraire d'Adrien)
- Terminé quand toutes les CI déclenchées sont vertes sur le dernier commit poussé ; des tests locaux verts ne suffisent pas.
- Après chaque push : suivre les runs ; échec → cause racine, correction, nouveau push.
- Interdit sans accord d'Adrien : skipper un test, assouplir le lint, `continue-on-error`, supprimer un job, baisser un seuil.
- Échec externe (flaky, infra) : une relance, puis signalement avec diagnostic. ~3 échecs sur le même problème : s'arrêter et exposer les pistes.
- CI inaccessible : « terminé localement, CI non vérifiée », jamais « done ». CI verte : annoncer la fin avec le lien du run et cesser de surveiller.

## Architecture
- `domain/` — Kotlin pur et testé : calcul, validation, textes affichés, format stocké.
- `app/` — écran Compose, ViewModel, persistance DataStore.
- Détail et flux : `docs/architecture.md`.

## Modèle de domaine
- `StepSpec` — étape **et** modèle de séance ; `AppSettings` — réglages ; `SessionResult`/`TurnPoint` — totaux et demi-tour.
- Règles fonctionnelles (à lire avant de toucher au calcul ou à la saisie) : `docs/architecture.md`.

## Décisions techniques
- Journal daté, écarts aux règles compris : `docs/decisions.md`.

## Pièges et conventions
- Par zone, chargés à la demande : `.claude/rules/` (`domain.md`, `compose.md`, `gradle-android.md`).
- Clean code (nommage explicite, fonctions courtes, pas de nombre magique ni de code mort, commentaires pour le « pourquoi »), Kotlin idiomatique.

## État du projet
- Fait : édition d'étapes et de modèles, calcul du demi-tour (distance ou durée), thèmes, persistance locale, variantes dev/prod, release manuelle signée, CI.
- Dette connue : pas d'annulation après suppression d'un modèle ; comportement de R8 non vérifié sur appareil (relecture des données enregistrées) ; pas de tests d'UI ; la CI n'audite pas les CVE des dépendances.

## Licence
GPL-3.0 — tout nouveau fichier et toute dépendance restent compatibles.

## Code et Git
- Tout nouveau code est testé (`domain`).
- Messages de commit en français, présent à la 3e personne (`Ajoute…`, `Corrige…`) ; branche `claude/<sujet-en-kebab-case>` parlante (jamais un nom généré : renommer avant le premier push).
- Une session ouvre au plus une PR, sauf demande contraire : un second sujet va sur la même branche et élargit le titre.
- `CHANGELOG.md` (Keep a Changelog) pour tout changement notable ; versions des releases : `yyyy.MM.dd-N`. Lint et tests au vert avant chaque commit.

## Maintenance de ce fichier
- Avant chaque commit, le mettre à jour si la tâche a changé stack, commandes, CI, MCP, équipe, architecture, domaine, décisions, pièges ou état. Même commit.
- Rester sous ~150 lignes : condenser, déplacer le détail dans `docs/` ou `.claude/rules/`, supprimer l'obsolète.
