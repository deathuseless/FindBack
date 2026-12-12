# Android stack decision

First-party release information checked 2026-12-11. This is a setup pin, not a verified build.

| Layer | Pin and rationale |
| --- | --- |
| Kotlin and Compose compiler | [2.5.0](https://github.com/JetBrains/kotlin/releases/tag/v2.5.0), released 2026-12-02. Both plugins follow the Kotlin version. |
| Android Gradle Plugin | [9.4.1](https://developer.android.com/build/releases/agp-9-4-0-release-notes) is the highest AGP in the [Kotlin 2.5.0 compatibility table](https://kotlinlang.org/docs/gradle-configure-project.html). Newer stable AGP 9.5.3 was outside that table. |
| Gradle | [9.8.1](https://github.com/gradle/gradle/releases/tag/v9.8.1) is the highest Gradle in that Kotlin table. [9.9.4](https://github.com/gradle/gradle/releases/tag/v9.9.4) was newer but outside it. The wrapper distribution and JAR were checked against Gradle's published SHA-256 sums. |
| JDK | 26 is the team default for running Gradle. It is not an LTS release and does not change the app's bytecode target. Check the [Gradle compatibility matrix](https://docs.gradle.org/9.8.1/userguide/compatibility.html) and verify a clean Android build before treating the full toolchain as validated. |
| Compose Multiplatform | [1.13.0](https://github.com/JetBrains/compose-multiplatform/releases/tag/v1.13.0), released 2026-12-01. Its Material 3 1.13.0 artifact maps to [AndroidX Material 3 1.5.0](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0) on Android. |
| AndroidX Activity Compose | [1.13.0](https://developer.android.com/jetpack/androidx/releases/activity#1.13.0), the stable release listed by AndroidX. |
| Android SDK | Compile against Android 17, API 37.2; target API 37. [Android 18](https://developer.android.com/about/versions/18) was still preview. The [Compose UI 1.13.0 AAR](https://dl.google.com/dl/android/maven2/androidx/compose/ui/ui-android/1.13.0/ui-android-1.13.0.aar) requires compile API 37.1 or newer. |

The app supports installation on Android 11 (API 30) and newer. This is a project support decision, not a Compose requirement: the Compose UI and [Material 3 Android AAR](https://dl.google.com/dl/android/maven2/androidx/compose/material3/material3-android/1.5.0/material3-android-1.5.0.aar) both declare API 24. Keep runtime checks or fallbacks for APIs above 30. Verify the merged manifest and test on API 30 when building is in scope. Pilot handset coverage has not been measured.

The legacy implementation remains in commit `76c3aa1`. No backend or data migration is in this setup.
