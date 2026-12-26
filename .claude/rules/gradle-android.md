---
paths:
  - "**/*.gradle.kts"
  - "gradle/**"
  - "gradle.properties"
  - ".sdkmanrc"
  - ".github/workflows/**"
---

# Gradle, AGP et CI

- `build.gradle.kts` racine reste vide : y déclarer les plugins Kotlin (`apply false`) casse AGP 9 (`BaseVariant` introuvable) et forcerait la résolution d'AGP pour `:domain:test`.
- AGP 9 : pas de plugin `kotlin-android` (Kotlin intégré) ; `buildFeatures.resValues = true` obligatoire ; paquet SDK nommé avec sa version mineure (`platforms;android-37.x`) dans `setup-android`.
- Montée du JDK : `.sdkmanrc`, `compileOptions` (app), `java`/`jvmTarget` (domain) et README dans le même commit. Montée de `compileSdk` : aussi `ci.yml` et `release.yml`.
- `app_name` est défini par variante (`resValue`), **pas** dans `strings.xml`.
- Version appliquée par variante via `androidComponents.onVariants` ; `release.yml` la passe par `-PappVersionName`/`-PappVersionCode` (code `yyMMddNN`, N ≤ 99). Sans propriété : rang 0 = jamais publié.
- Variante dev : suffixe `.dev`, code = minutes depuis 2020.
- Release : R8 actif ; les règles de `app/proguard-rules.pro` protègent kotlinx.serialization.
- Signature : ne jamais changer de clé (les installations existantes ne seraient plus mettables à jour).
- Actions GitHub épinglées par SHA (commentaire `# vX.Y.Z`), permissions minimales par job, `persist-credentials: false`.
