# FindBack scope

The engineering handoff and FindBack version catalog govern this native Android project.
Apply the copied Git, Kotlin, UI and workspace conventions within one :app module.
Use app.findback, src/main/kotlin and Android resources. BTX toolchain pins, transit
features, design specs, server and multiplatform instructions apply only to BTX.
Copied from ALZA-ORG/Bohol-Terminal-Express at 66c5dbf42114689b1200bf59fb327f644e9d0dd1.

## Overrides

- `.agents/AGENTS.git.md` - @.agents/AGENTS.git.md
- `.agents/AGENTS.kotlin.md` - @.agents/AGENTS.kotlin.md
- `.agents/AGENTS.ui.md` - @.agents/AGENTS.ui.md
- `.agents/AGENTS.workspace.md` - @.agents/AGENTS.workspace.md

Read [.agents/AGENTS.first-time.md](.agents/AGENTS.first-time.md) for setup.
Read [.agents/AGENTS.local.md](.agents/AGENTS.local.md) if present for machine-specific preferences. Keep it untracked.

Read the local style guides before editing: [Android Kotlin](.agents/styleguide/android-kotlin-style-guide.md), [Kotlin conventions](.agents/styleguide/kotlin-coding-conventions.md), [Compose APIs](.agents/styleguide/compose-api-guidelines.md), and [Material 3 Expressive](.agents/styleguide/material3-in-compose.md).

Load the matching skill on demand. BTX rules and pinned versions take precedence over upstream examples:

- [Android CLI](.agents/skills/android-cli/SKILL.md) for approved SDK, emulator, device, and preview tasks. Do not install or run tools without the required approval.
- [Adaptive Compose](.agents/skills/adaptive/SKILL.md) for Android window sizes, adaptive navigation, and multi-pane Material layouts. Check availability before using Android examples in common code.
- [Material 3 Expressive](.agents/skills/material3-expressive/SKILL.md) for component selection and UI consistency checks.
