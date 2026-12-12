# DESIGN SPEC: Byaheng Bohol (Jetpack Compose + Material 3)

> Original visual reference. For implementation, the [UI rules](../AGENTS.ui.md) and
> [current theme](frontend-implementation.md) supersede the font, palette, shape and icon prescriptions below.

Rebuild the Compose UI to match the reference PNGs in /reference exactly.
Use Jetpack Compose + androidx.compose.material3 only. No hand-drawn
look-alikes. If a Material 3 component exists for something, use it.

## Font
Figtree, bundled in res/font. Build a FontFamily with weights 400/500/600/700/800/900.
Define the full M3 Typography. Every Text uses MaterialTheme.typography, never hardcoded sp.
- Header hero (white): 40sp/42sp, Black (900), letterSpacing -0.03em
- Welcome hero: 48sp/50sp, Black
- titleLarge 22/28 Bold, titleMedium 16 Bold
- bodyLarge 16/24, bodyMedium 14/20, labelMedium 12 SemiBold
- Big numbers (ETA, profit): 40-56sp, Black

## Colors
Custom lightColorScheme. No dynamic color, no other colors.
| Role | Hex |
|---|---|
| Brand orange (headers) | F25A0A |
| Header circles | white 12%, FFBE32 45% |
| primary / onPrimary | A83900 / FFFFFF |
| primaryContainer / on | FFDBCC / 380D00 |
| tertiaryContainer / on | FFE08A / 251A00 |
| background, surface / onSurface | FFF8F6 / 231917 |
| onSurfaceVariant | 53433D |
| surfaceContainer | FCEAE3 |
| outline / outlineVariant | 85736C / D8C2BA |
| error | BA1A1A |
| Floating nav pill | 231917 |

## Shapes
- Header bottom corners 32dp
- Cards 24-32dp
- Grouped list items: top 20dp top / 4dp bottom, middle 4dp, bottom 20dp, 2dp gaps
- Buttons CircleShape, 56dp tall
- Icon holders are circles
- Text fields 12dp, 56dp tall
- Floating nav: 72dp tall, 36dp radius, 16dp side margin, elevated

## Component map
| UI | Material 3 component |
|---|---|
| Floating bottom bar | NavigationBar in a Surface (36dp, 231917), NavigationBarItem, F25A0A indicator, white labels |
| Primary / secondary / cancel buttons | Button / FilledTonalButton / OutlinedButton |
| Filters, vehicle chips | FilterChip |
| Terminal, vehicle, route pickers | ListItem or Card + RadioButton |
| Parked/Driving, Today/This week | SingleChoiceSegmentedButtonRow |
| Fields | OutlinedTextField with label |
| Search | SearchBar / DockedSearchBar (read-only) |
| Progress bars (home, ETA) | LinearWavyProgressIndicator (Material3 1.4 expressive) |
| Map bottom panel | BottomSheetScaffold or ModalBottomSheet with drag handle |
| Back buttons | IconButton with circular container |
| Sign-up steps | Two-segment LinearProgressIndicator |
| Unread dot | Badge |
| Icons | Vector drawables from /reference/icons, same stroke weight |

## Process
1. Do screens in order (01-19, then D01-D10).
2. After each screen, run it in the emulator, screenshot it, and compare it with its reference PNG.
3. List every difference (font, weight, spacing, radius, color, icon) and fix before moving on.
4. A screen isn't done until it matches.
5. Keep existing ViewModels, navigation and API code. Change only the UI layer.
6. Spacing in 4dp multiples, measured at 390dp width.