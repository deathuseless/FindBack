# Compose and Material 3 Expressive rules

## Component and styling order

1. Read the [Compose API guidelines](styleguide/compose-api-guidelines.md) and [Material 3 guide](styleguide/material3-in-compose.md). Use the stock Material 3 Expressive component with its default styling when it fits. Call it directly; do not wrap it to restate defaults.
2. For a system-owned task, use the native Android surface at the platform boundary. Use the system picker, permission prompt, or share sheet rather than drawing a lookalike. Keep Android APIs out of shared UI.
3. If no stock component fits, compose existing components and layouts. Reuse an installed, compatible component library only if it closes a real gap. Get approval before adding a new dependency; do not import web Material UI into the native app.
4. Style only to meet a concrete need such as accessibility, brand identity, or a missing interaction. Use shared theme tokens for color, typography, shape, and motion. Put an app-wide exception in the shared theme; do not invent per-screen palettes, gradients, elevations, shapes, or motion. Describe any custom component or visual override in the PR and name the stock option that fell short.

## Shapes and icons

- Prefer Material Design APIs and theme tokens over hardcoded artwork or exported PNGs. Use `MaterialShapes` with `toShape()` for expressive silhouettes.
- Use built-in Compose Material icons first. Pass `Icons` vectors directly to Material 3 `Icon` or accept an `ImageVector` in a shared component. Use `AutoMirrored` for directional icons, theme colors for tint, and built-in filled/outlined variants for selection. Do not copy available Material icons into XML.
- Only when no suitable Material icon exists (for example, a brand mark or a jeepney), convert the custom SVG to an Android XML `VectorDrawable` in `composeResources/drawable`. Reuse one vector across sizes and screens. Check callers before removing a drawable.

## Compose behavior

- Use supported, non-deprecated Jetpack Compose and Compose Multiplatform APIs. Check shared availability and prefer stable APIs. Scope any experimental opt-in to the declaration that needs it and record why in the PR.
- Put **all user-facing text** in `strings.xml`, including titles, labels, hints, errors, plurals, accessibility descriptions, and previews. Use Compose Multiplatform resources in shared UI and Android resources at the Android boundary. Format through resource arguments; do not concatenate sentences.
- Hoist state to the lowest shared owner. Pass immutable display state and events into reusable UI. Collect flows with lifecycle awareness at screen boundaries. Keep business effects out of composition and preserve loading, empty, error, and restored states where applicable.
- Give reusable UI elements one default modifier, applied to the outermost element. Use stable lazy item keys and supply content types when rows differ. Keep blocking work and heavy mapping out of composition. Do not add caching, stability annotations, or derived state without a concrete reason.
- Keep 48 dp touch targets, meaningful semantics, logical traversal, and contrast in light and dark themes. Handle system bars and IME insets without double padding. Check large text, screen reader announcements, and reduced motion for changed flows.
