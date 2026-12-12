---
name: material3-expressive
description: Choose or review stock Material 3 Expressive and Android system components for Bohol Terminal Express. Use for new screens, UI changes, and reviews of custom styling.
---

1. Read the [BTX UI rules](../../AGENTS.ui.md) and [local Material 3 guide](../../styleguide/material3-in-compose.md). Look for a matching component and theme pattern in nearby screens first.
2. Match the job to a stock component: actions to Material buttons, choices to selection controls, notices to banners or snackbars as appropriate, and decisions to dialogs. For Android-owned tasks such as picking a file or requesting a permission, use the platform surface at the app boundary.
3. Use the component directly with its defaults. Compose existing components if one is not enough. If neither meets the requirement, name the gap and use shared theme tokens for the smallest necessary change. Do not add a dependency or replace a screen's palette just to change its look.
4. Check the chosen API against the pinned Compose versions and source set. Review resource strings, semantics, large text, contrast, insets, and touch targets. In a PR, state why any custom treatment was necessary and report only the checks that ran.
