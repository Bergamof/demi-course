# Changelog

Format : [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/). Les releases
sont versionnées `yyyy.MM.dd-N` (date de publication + rang du jour), pas en SemVer :
voir le README, § Versions.

## [Non publié]

### Ajouté
- Android Lint et analyse statique Semgrep dans la CI.
- Contrôle des CVE des dépendances embarquées dans l'APK (Trivy), aussi chaque semaine.
- `docs/architecture.md`, `docs/decisions.md`, `.claude/rules/`, `.claude/settings.json`.

### Modifié
- Toolchain : AGP 9.5.3, Gradle 9.9.3, Kotlin 2.5.0, compileSdk 37.1 (exigé par Compose 1.13), Compose BOM 2026.11.01.
- Documentation réorganisée et alignée sur les règles de projet.

### Corrigé
- Lecture de l'état pendant la composition dans `MainActivity` (erreur Android Lint).

## 2026.11.18-1

### Ajouté
- Équipe d'agents spécialistes (`.claude/agents/`), CI de vérification des PR (lint ktlint, tests, build, scan de secrets) avec compte rendu commenté, Dependabot, `.editorconfig`.
- Libellés TalkBack, rôles et cibles tactiles de 48 dp, libellés de champs, bordures de focus et d'erreur, confirmation avant réinitialisation de la séance.
- Réglages : demi-tour à mi-distance ou mi-durée, unité min/km ou min/mile ; bandeau « Annuler » après la suppression d'une étape.
- Somme SHA-256 publiée avec l'APK de chaque release.

### Modifié
- Toolchain : AGP 9, Gradle 9.7, Kotlin 2.4, JDK 25 (bytecode Java 21), compileSdk et targetSdk 37.
- R8 activé sur la release.
- Un demi-tour pile à la frontière de deux segments est placé au début du suivant.
- Palette : contrastes de `muted2`/`muted3` relevés pour atteindre 4,5 : 1.
- Actions GitHub épinglées par SHA, permissions des workflows réduites au strict nécessaire.
- L'état enregistré est lu une seule fois au démarrage (plus d'écrasement par le flux DataStore).

### Corrigé
- Un nombre de répétitions saisi très grand figeait l'application à chaque lancement : plafond à 99 partout.
- `autoName` renvoyait « km » seul pour une distance inférieure à 5 m.
- Les copies de sauvegarde d'une ancienne clé de signature ne sont plus visibles de git.

## 2026.11.17-1 et antérieures

### Ajouté
- Séance de course : étapes (allure unique ou intervalle, distance ou durée, répétitions, récupération), modèles réutilisables, calcul du point de demi-tour par distance ou par durée, thèmes clair/sombre/système, persistance locale (DataStore).
- Reste de l'effort ou de la récupération au point de demi-tour, durées affichées en `3m02s`.
- Variantes dev (`.dev`, nom « Demi Course (dev) ») et prod ; release GitHub déclenchée manuellement avec APK signé ; scripts `deploy.sh` et `setup-signing.sh`.
- Icône « piste » sur fond clair avec calque monochrome.

### Modifié
- Feuille d'édition scrollable, suivant le champ actif.
