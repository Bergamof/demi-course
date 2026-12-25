# Décisions techniques

Les écarts aux règles de projet d'Adrien sont marqués « écart ».

- 2026-09 — `StepSpec` unique pour étape et modèle ; prototype Claude Design comme référence.
- 2026-09 — Release uniquement manuelle (merger ne publie rien). Versions `yyyy.MM.dd-N`, pas SemVer (écart).
- 2026-11 — Équipe d'agents et CI de vérification des PR ; ktlint (formatage officiel, `Composable` exempté de la règle de nommage).
- 2026-11 — Toolchain : JDK 25 (dernière LTS), bytecode Java 21, AGP 9 (Kotlin intégré).
- 2026-11 — Logique de l'éditeur, `Formatting` et JSON dans `domain` pour être testés ; R8 activé en release.
- 2026-11 — Commits et documentation en français (choix d'Adrien ; écart : pas de Conventional Commits en anglais).
- 2026-11 — Pas de `Dockerfile` (écart, confirmé par Adrien le 2026-12-25) : app Android sans service, build natif sur runner GitHub. `verifier-init.sh` le signale en `FAIL`, attendu.
- 2026-12 — Compose BOM 2026.11.01 exige `compileSdk` ≥ 37.1 (`release(37) { minorApiLevel = 1 }`, paquet CI `platforms;android-37.1`) ; `targetSdk` reste 37.
- 2026-12 — CI : Android Lint dans le job `build` et Semgrep (SAST) dans le job `security`, ajoutés à des jobs existants pour rester couverts par les mêmes checks. Pas de Lighthouse (pas de web) ni de `rest-en-paix` (pas d'API).
- 2026-12 — CVE des dépendances (Adrien) : job `dependencies`, Trivy (version et somme épinglées) sur les seules dépendances embarquées dans l'APK (ni outils de build ni tests). Leurs versions sont listées par un verrouillage Gradle activé par la CI et non commité, pour ne rien avoir à régénérer à chaque mise à jour. Pas de dependency-submission : elle exige `contents: write`.
- 2026-12 — Les cinq jobs de vérification sont obligatoires pour fusionner dans `main` (Adrien).
