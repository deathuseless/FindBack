# Bohol Terminal Express workspace rules

- Ship Android first. Follow the [project layout](#project-and-module-layout); add targets only when needed.
- State the requested behavior and scope. Inspect neighboring code, callers, and tests; reuse existing behavior before adding code. Keep unrelated cleanup out of the change.
- Do not reintroduce Docker, Capacitor, the old Node service, or its database schema. A new backend or migration needs a separate decision.
- Use `.local/` for personal notes, local tooling, logs, screenshots, and unshared prototypes. Never hardcode machine paths or commit local files, secrets, signing keys, or real passenger data.
- Put shared notes in `.agents/docs/` and unmodified upstream guides in `.agents/styleguide/`. Keep upstream attribution and full Apache terms in the [root license file](../LICENSE).
- Use the checked-in Gradle wrapper when execution is in scope. Check debug assemble, affected tests, and lint one invocation at a time. Do not build or test when asked for setup only. Report skipped checks with reasons.
- Fix new warnings at the source. Do not weaken lint, change verification flags to hide failures, or hand-edit generated output.
- Do not add dependencies, targets, permissions, public API breaks, or release actions outside the requested scope. Never commit or push without an explicit request.
- Treat schedules, fares, rider locations, and operator affiliations as unverified unless a real source is known. Never invent live data or charge real money from a prototype.

## Project and module layout

Each Gradle subproject has its own `build.gradle.kts`, like a C# project has its own `.csproj`. Keep one subproject per build or platform boundary, not per folder.

```text
app/                             Android application module
  src/main/kotlin/ph/btx/android/   Activity and Android-only wiring
  src/main/res/                    Android shell resources
  src/test/                        Android module unit tests when needed
  src/androidTest/                 Device tests when needed
shared/                          Compose Multiplatform library module
  src/commonMain/kotlin/ph/btx/shared/
  src/commonMain/composeResources/
  src/androidMain/               Android implementations when needed
  src/commonTest/                Portable tests when needed
gradle/                          Version catalog and wrapper
.agents/                         Agent rules and upstream guides
.local/                          Ignored machine-local work
```

- When backend work starts, add a separate `:server` Kotlin/JVM subproject for the API and persistence. Android must not depend on it. Extract a plain Kotlin module only when both sides actually share rules or contracts; never put database tables or server models in shared UI.

### Kotlin source folders

Treat `app` as a thin Android launcher and `shared` as the application library. Keep `MainActivity.kt` at the Android package root for startup only. Put Android integrations in feature packages. `BoholTerminalExpressApp.kt` applies the theme and selects the top-level section; each section owns navigation between its screens.

Example: login is one section for both passengers and drivers.

```text
shared/src/commonMain/kotlin/ph/btx/shared/
  BoholTerminalExpressApp.kt
  models/login/
    Accounts.kt
    RegistrationStep.kt
  login/
    LoginWorkflow.kt
  ui/
    component/
    theme/
    screens/login/
      LoginFlow.kt
      WelcomeScreen.kt
      SignInScreen.kt
      RegisterScreen.kt
      VerifyScreen.kt
      ReviewScreen.kt
      VerifiedScreen.kt
shared/src/commonTest/kotlin/ph/btx/shared/
  login/                         Tests mirror the package under test
```

- Group screens by feature section under `ui/screens/<section>/`, not by individual screen or flow step. Keep related screens and section-specific UI together. Start flat; add subfolders only when several files share a distinct responsibility.
- Use short, clear screen and navigation names. Prefer `RegisterScreen` and `VerifyScreen` over `RegistrationScreen` and `VerificationScreen`. Do not repeat the section name on every screen.
- Name components and files by purpose, without project initials such as `Bb` or `bb_`. Keep shared strings in `composeResources/values/strings.xml`.
- Put reusable UI in `ui/component/` and the Material 3 Expressive theme in `ui/theme/`. Prefer the default light and dark schemes over hand-maintained palettes.
- Group data classes (records), enums, and interfaces in `models/<feature>/`. Keep state holders, workflows, validation, and repositories in `<feature>/`, not in screens or entry points.
- Use lowercase package names that match folders. Avoid global `services/`, `helpers/`, and `utils/` buckets. Do not create empty packages or extra Gradle modules to mirror the layout.
- Keep Android framework code in the Android app or the shared Android source set, not in common code. Keep Compose resources in the existing resource tree, separate from Kotlin packages.
- Follow the same feature-first shape on the future server: keep route handlers, queries, and models with the feature. Keep only app-wide wiring, such as database connection setup, outside features.
