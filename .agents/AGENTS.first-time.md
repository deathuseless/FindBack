# First-time setup

Use this flow when a teammate asks for setup or lacks a working Android toolchain. Do not restart setup on every task. Read the [workspace rules](AGENTS.workspace.md), [Kotlin rules](AGENTS.kotlin.md), [UI rules](AGENTS.ui.md), and local guides listed in the [root agent instructions](../AGENTS.md).

## Ask before installing

1. Ask: **“Do you want Android Studio or VS Code?”** Offer Android Studio as the beginner default: it includes the SDK Manager, emulator setup, and Android debugging. Use VS Code if they prefer it.
2. Ask: **“Will you run the app on an Android phone or an emulator?”** Offer **“Build only for now”** if they have neither ready.
3. Detect the OS, CPU architecture, installed editor, JDK, and SDK. Ask only for missing facts or decisions. Show what is missing and get approval before installing software or changing machine settings. Reuse compatible tools already installed.

## Android Studio

1. Install [stable Android Studio](https://developer.android.com/studio) if missing. Lead the teammate through installer or Setup Wizard prompts that require their input.
2. Open the repository root. Use SDK Manager to install the shared Android requirements below. Select JDK 26 as the Gradle JDK, not as the IDE runtime. Use the IDE download option or select an existing JDK 26 install.
3. If they chose an emulator, use Device Manager to create one with an image that matches the host CPU. If they chose a phone, guide them through USB debugging and the device authorization prompt.

## VS Code

1. Install [VS Code](https://code.visualstudio.com/) if missing. Open the repository root. Install the official JetBrains Kotlin extension for language support. Add Microsoft's Gradle for Java extension only if the teammate wants Gradle tasks in the editor. Verify extension publishers before installing; do not install duplicate Kotlin extensions.
2. Install JDK 26 and Google's [Android SDK command-line tools](https://developer.android.com/tools/sdkmanager). Use SDK Manager from the terminal to install the shared Android requirements below. Set the JDK and SDK paths for the teammate's shell. VS Code and its extensions do not supply the Android toolchain.
3. If they chose an emulator, install Google's emulator and a matching system image, then create the device with Android's AVD Manager CLI. If they chose a phone, guide them through USB debugging and confirm ADB sees it. Do not install Android Studio just to use VS Code.

## Shared Android requirements

- Use JDK 26 to run the checked-in Gradle wrapper. Do not install Gradle globally or raise the app's bytecode target to match the host JDK.
- Install Android SDK Platform **37.2**, Platform-Tools, and the Build Tools required by the pinned Android Gradle Plugin. Read current pins in the [version catalog](../gradle/libs.versions.toml). Use SDK Manager's package list to identify the exact platform package; do not substitute API 37.0.
- Let the teammate review and accept SDK license prompts. Keep SDK paths in local environment settings or an untracked `local.properties`. Keep personal setup notes in `.local/`.
- Verify the selected JDK, SDK packages, and wrapper first. If approved, run the debug build and launch on the chosen device. Report what passed, what needs a manual action, and what was skipped. Verify Android 11 (API 30) on an API 30 device or emulator, not only on a newer device.
