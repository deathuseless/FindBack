# Compose reconstruction tracker

References are in `.local/reference/`. Screenshots are captured on `BTX_API_30` at a
390 × 844 dp content viewport (780 × 1688 px, 320 dpi), the native size of the PNGs.
The content crop removes the measured Android system bars without scaling or redrawing it.
Build and functional checks are recorded separately from visual acceptance.
The tracker covers 30 screens; `contact.png` is an overview, not another screen.
29 screens have emulator captures and reference comparisons. Screen 17 has no runtime entry point.
No screen is marked VISUAL VERIFIED while its listed differences remain.
These comparisons predate the switch from Figtree and the fixed palette to Material
Expressive typography, system colors, and Compose icons. They do not verify the current UI.

The pinned Compose Multiplatform Material 3 1.13.0 Android artifact resolves AndroidX
Material 3 1.5.0. Its installed classes declare the wavy linear progress indicator,
segmented buttons, search bar, bottom-sheet scaffold, and bottom navigation. No dependency
upgrade is required. The original design export contains the SVG paths used for the reference
icons; this workspace has no separate `reference/icons` directory.

| Screen | Reference PNG | Material 3 components | Implementation | Build | Runtime screenshot | Remaining visual differences | Function |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 01 Welcome | `01 Welcome.png` | Card, Button, TextButton, DropdownMenu | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/01-welcome.png` | Header and card bounds and CTA align; Android hero glyph edges/spacing and circle edges differ by a few pixels | FUNCTIONAL VERIFIED: opens account details and sign-in; driver option present |
| 02 Passenger account | `02 Create passenger account.png` | LinearProgressIndicator, OutlinedTextField, Button, ModalBottomSheet, OutlinedSecureTextField | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/02-account.png` | Spec's 56 dp controls exclude the PNG's extra CSS border height; placeholder tint and glyph edges differ slightly | FUNCTIONAL VERIFIED: empty-form validation, system Back, credential collection, and registration to Verify Identity on local API |
| 03 Verify identity | `03 Verify identity.png` | LinearProgressIndicator, OutlinedTextField, ListItem, Button, AlertDialog, OutlinedButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/03-verify.png` | PNG adds CSS border height, and glyph edges differ slightly; adjusted notice wrapping, icon, and placement | Empty and filled form reach the required native document picker |
| 03a Verification in review | `03a Verification in review.png` | IconButton, FilledTonalButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/03a-review.png` | Final capture aligns the header, seal, text blocks, and footer. Android glyph edges/spacing and the yellow circle edge still differ slightly. | FUNCTIONAL VERIFIED: refresh leaves the account in review; Back to sign in opens the existing form |
| 04 Account verified | `04 Account verified.png` | Icon, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/04-verified.png` | Reduced the header height by 2 px and matched the seal, colors, text placement, and footer bounds. Minor Android glyph and vector-edge rasterization differences remain. | FUNCTIONAL VERIFIED: verified passenger signs in and Continue opens Location permission |
| 05 Location permission | `05 Location permission.png` | Surface, Icon, TextButton, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/05-location.png` | Adjusted text baselines after the first capture. Illustration size, radius, pin stroke, footer widths, and colors align; Android glyph edges and the larger header circle still differ slightly. | FUNCTIONAL VERIFIED: manual choice and Use my location with existing Android permission both open the picker |
| 06 Choose terminal | `06 Choose terminal.png` | Card, RadioButton, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/06-terminal.png` | Tightened the label spacing and aligned card bounds. Remaining differences: stock radio center dot/stroke, minor font rasterization, and header decoration edges. | FUNCTIONAL VERIFIED: selecting Island Pier and Tagbilaran opens the corresponding API-backed board |
| 07 Tagbilaran terminal | `07 Tagbilaran terminal.png` | IconButton, Button, ListItem, Surface, TextButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/07-road.png` | Matched header and list placement, row shapes, icon strokes, and CTA. Visual acceptance BLOCKED: API returns three scheduled rows, not the four boarding/arriving rows in the PNG. Home is retained. | FUNCTIONAL VERIFIED: departure opens route details; waiting request opens and cancels; Change opens picker |
| 08 Island Pier | `08 Island pier.png` | IconButton, Button, ListItem, Surface, TextButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/08-pier.png` | Corrected title break, circle placement, and boat label order. Visual acceptance BLOCKED: only one scheduled boat is available; boarding, crossing, parked and ETA sample rows are absent. Home is retained. | FUNCTIONAL VERIFIED: picker opens the board, waiting request opens and cancels, and Home opens the existing dashboard |
| 09 Home | `09 Home.png` | DockedSearchBar, Card, ListItem, Button, TextButton, NavigationBar, NavigationBarItem, LinearWavyProgressIndicator (loading) | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/09-home.png` | Matched header, card, list, CTA, and navigation bounds after adjustment. Stock indicator width/shadow and glyph rasterization differ. Live progress, boarding data, and unread dot are unavailable; shown times are explicitly trip estimates. | FUNCTIONAL VERIFIED: Board Home route, text search, and See all open the correct content |
| 10 Routes | `10 Routes.png` | DockedSearchBar, FilterChip, ListItem, Surface, NavigationBar | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/10-routes.png` | Aligned header, search, chip heights, and circular badges. The real Pumpboat filter and route add a fourth chip/row. API has no live ETA; dashes, stock indicator width, and Android arrow/font rendering differ. | FUNCTIONAL VERIFIED: Bus and Pumpboat filters select the matching routes; All restores Dauis and its row opens details |
| 11 Route details | `11 Route details.png` | IconButton, Card, Surface, ListItem, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/11-route-detail.png` | Shortened the unavailable-ETA title to recover the reference summary height. Bay, stops, marker shapes, and CTA align closely. Sample ETA and drop-off time are unavailable; the journey list sits about 4 dp lower. | FUNCTIONAL VERIFIED: API-backed boarding and stops render; Track opens Vehicle ETA |
| 12 Vehicle ETA | `12 Vehicle ETA.png` | BottomSheetScaffold, DragHandle, IconButton, Card, FilledTonalButton, LinearWavyProgressIndicator, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/12-eta.png` | Back, sheet top/radius, inset, secondary button width and footer align. Stock handle sits 11 dp lower, moving the title/card down; the empty ETA card is shorter so the footer stays aligned. BLOCKED: real map/boarding data replace the sample grid, marker, trip timeline and countdown. | Route/map load and reminder-unavailable feedback verified; no live countdown available |
| 13 Live trip | `13 Live trip.png` | BottomSheetScaffold, DragHandle, IconButton, Card, Surface, VerticalDivider, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/13-live.png` | Sheet bounds/radii, left inset and footer align; native handle adds 11 dp above its center and 20+ dp before the heading/card. BLOCKED: no live ETA or departure timestamp; actual stop names and neutral timeline markers replace the sample. Map tiles differ from the illustrated map. | Actual route stops and map load; Live trip and Back transitions verified |
| 14 Alerts | `14 Alerts.png` | ListItem, Surface, Icon, NavigationBar | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/14-alerts.png` | Tuned hero baseline, radius and Today placement; imported filled active bell. Minor circle-edge and stock indicator width differences. BLOCKED: API returns no alerts and exposes no unread flag or alert destination, so the three sample rows, badge, and link cannot be verified. | Alerts navigation and actual API empty state verified |
| 15 Offline | `15 Offline.png` | Card, Icon, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/15-offline.png` | Banner, reference Wi-Fi vector, radii, palette and retry align. Header punctuation, circle edges, and glyph baselines differ slightly. BLOCKED: no saved-route storage or data; no fabricated saved route is shown. | FUNCTIONAL VERIFIED: disabling emulator networking before opening the terminal picker shows Offline; enabling it and retrying loads terminals |
| 16 Location off | `16 Location off.png` | Surface, Icon, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/16-location-off.png` | Tile placement, shape, supplied slashed pin and CTA align. The PNG's unapproved `#F6E4DD` tile uses `surfaceContainer`; minor baseline and decorative-circle edges differ. | FUNCTIONAL VERIFIED: denied the native Android request, then opened the manual terminal picker |
| 17 Coming later | `17 What's coming.png` | Card, Badge, NavigationBar | IMPLEMENTED — NOT VERIFIED | BUILD VERIFIED | — | BLOCKED: existing `Screen.COMING` has no incoming transition. The screen cannot be reached by the runtime flow without a navigation change. | BLOCKED: no runtime entry point |
| 18 Waiting for a ride | `18 Waiting for a ride.png` | Card, ListItem, Surface, OutlinedButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/18-waiting-ride.png` | Corrected CTA color and notice spacing. Header, card bounds, radii and circles' base colors align; circle positions and text edges differ slightly. No public vehicle code or live ETA; real Bay 3 and an accessible dash replace the sample. | Wait request opens; Stop waiting returns to the road board |
| 19 Waiting for a boat | `19 Waiting for a boat.png` | Card, ListItem, Surface, OutlinedButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/19-waiting-boat.png` | Tuned two-line header, circles and notice spacing. The real scheduled time, pier and neutral departure wording replace the sample 9:50 and boarding claim. Minor icon/glyph rasterization and row baseline differences. | Wait request opens and Stop waiting returns to the pier board; existing boat tracking action retained |
| D01 Driver welcome | `D01 Driver welcome.png` | Card, Button, TextButton, DropdownMenu | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D01-driver-welcome.png` | Tuned both circles against the reference. Hero and card align; minor rasterization differences. Not now remains for the existing sign-in and passenger switch actions. | FUNCTIONAL VERIFIED: passenger choice opens Driver Welcome; Create driver account opens the form |
| D02 Driver account | `D02 Create driver account.png` | LinearProgressIndicator, OutlinedTextField, Button, ModalBottomSheet, OutlinedSecureTextField | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D02-driver-account.png` | Fixed line break. Two progress segments and CTA match; the spec's 56 dp input outlines are 2 dp shorter than the PNG's height with borders. Circle and glyph edges differ slightly. Credentials require a separate sheet. | FUNCTIONAL VERIFIED: validation, credential sheet, registration and transition to ID and license observed |
| D03 ID and license | `D03 ID and license.png` | LinearProgressIndicator, OutlinedTextField, OutlinedButton, Button, Android document picker | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D03-driver-verification.png` | Hero, progress and CTA align closely. The 56 dp solid, rounded Material controls replace the taller dashed CSS upload buttons. The outline and glyph edges differ slightly, and the explanation sits higher because of the shorter controls. | FUNCTIONAL VERIFIED: Android 11 picker opens, two QA photos are selected, and both submissions reach the real in-review state. Fixed API-30 picker crash without changing the 5 MiB bound. |
| D04 Driver review | `D04 In review.png` | ListItem, Badge, FilledTonalButton | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D04-driver-review.png` | Tuned the group and badge heights to the reference. Stock badges are more rounded than the PNG's 8 dp chips; header circle edges, driver-license apostrophe and glyph placement differ slightly. The CTA reads Refresh status. | FUNCTIONAL VERIFIED: sign-in returns to pending review, Refresh does not grant approval, and system Back opens sign-in. |
| D05 Registered driver | `D05 Registered driver.png` | Icon with reference seal, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D05-driver-approved.png` | Corrected the hero apostrophe and the gap to the body. Seal, header, button and palette align; the mandated 22/28 title moves the second baseline slightly lower than the PNG, and glyph and circle edges differ. | FUNCTIONAL VERIFIED: seeded verified driver reaches this screen and Continue opens vehicle selection. |
| D06 Choose vehicle | `D06 Choose vehicle.png` | Selectable Expressive ListItem, Button | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D06-driver-vehicle.png` | Adjusted label inset and circle size. The three rows use reference SVG strokes, heights, colors and radii; minor text rasterization, circle-edge and antialiasing differences remain. | FUNCTIONAL VERIFIED: switching from Jeep to Bus and back changes the selected row, and Start driving opens the route picker without starting a shift. |
| D07 Choose route | `D07 Choose route.png` | FilterChip, Card, RadioButton, Button, FilledTonalButton, NavigationBar | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D07-driver-route.png` | Tuned chip, row, and nav spacing. Chips are a few pixels wider than the CSS ones. Stock radio marks differ; route-arrow weight, glyph edges, nav shadow and pre-shift unavailable tabs differ. | Vehicle filter and route selection work; unsupported Profit entry stays disabled before a shift. Parked action started the selected Dauis shift. |
| D08 Parked | `D08 Parked, waiting.png` | Surface, SingleChoiceSegmentedButtonRow, Card, Button, NavigationBar | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D08-driver-parked.png` | Tuned pill and card height. The real shift has no assigned bay and returns 0 waiting riders and ₱0. Stock check spacing, unselected nav labels, glyph edges and elevation differ. | FUNCTIONAL VERIFIED: restores a parked shift; View breakdown opens Profit and Back returns; Depart now changes shift to driving with existing location authorization. |
| D09 Driving | `D09 Driving.png` | BottomSheetScaffold, DragHandle, Surface, SingleChoiceSegmentedButtonRow, Card, Button, NavigationBar | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D09-driver-driving.png` | Tuned card placement/radius and sheet elevation. The stock drag handle adds 28 dp above the toggle. The live map/pin and status and ledger labels differ. Material check spacing, nav label color, route arrow, peso glyph, and shadows also differ. | FUNCTIONAL VERIFIED: emulator GPS reached the authenticated passenger endpoint as EN_ROUTE; I've arrived, park returned to the parked UI and the endpoint reported PARKED. The saved ledger total also appears on this screen. |
| D10 Profit | `D10 Profit.png` | SingleChoiceSegmentedButtonRow, Card, ListItem, TextButton, ModalBottomSheet, OutlinedTextField, Button, NavigationBar | IMPLEMENTED | BUILD VERIFIED | `.local/redesign-screens/D10-profit.png` | Aligned header, card bounds and radii, rows, amount color, and selected icon stroke. The weekly bars are unavailable and Edit amounts is required to preserve the ledger. Period and weekly headings sit a few pixels lower; the fallback peso glyph, small glyph/circle edges, white inactive nav labels, and elevation differ. | FUNCTIONAL VERIFIED: empty submission shows validation; saving ₱1,850 fares, ₱600 fuel and ₱50 fees returns ₱1,200, which survives relaunch. Today/This week switch without inventing data; Android Back returns to the shift. |

## Reference conflicts

- **01:** The prototype's “Not now” opens the terminal picker without authentication.
  The app retains its existing routes: the action offers sign-in and driver onboarding
  without adding a guest or approval bypass.
- **02/D02:** The PNG omits email and password but registration requires both. The Continue
  action first validates the displayed fields, then collects credentials in a Material sheet.
  The registration request, validation rules, and destination stay unchanged.
- **03:** The PNG omits a photo picker, but both app and API require a photo. Submit prompts for
  selection through Android's document picker. The user must still confirm with Submit.
- **03a:** The review seal refreshes the real verification status. It cannot preview or force approval.
- **05:** The PNG uses a 44 dp rounded square for the large pin illustration, not a circular
  icon holder. The non-interactive Material surface follows the PNG. Google/Android owns the
  actual permission prompt, which is not part of the comparison.
- **06:** The picker uses standalone cards (28/16 dp radii and 8 dp gaps in the PNG), not
  grouped departure rows. A stock Material `RadioButton` replaces the CSS-drawn thick ring.
- **07/08:** The departure API supplies scheduled rows, not the samples' live arrival groups,
  ETAs, or extra departures. The UI shows returned departures and their scheduled times in
  local terminal time. The existing Home action remains available on both boards.
- **09:** Home receives routes and trip durations, not live arrivals, boarding data, or unread
  alerts. It shows route estimates and an unavailable ETA notice rather than sample numbers or
  progress. The loading state uses the stock wavy indicator. The profile tile is decorative
  because the existing app has no profile destination. The compact Track action is 48 dp as in the PNG.
- **10:** Pumpboat remains a filter because the existing route list supports it. Empty ETA
  slots use an accessible dash rather than the sample countdowns.
- **11:** A bay is shown only when the matching departure is already available. The route
  provides an estimated trip duration and stops, not an arrival timestamp.
- **D04:** The reference's “Preview approved account” bypasses verification. The same tonal
  button refreshes server status, and Android Back retains the existing sign-in action instead.
  Document rows are shown only for in-review accounts, not for unsubmitted or rejected accounts.
- **D06:** Standalone selectable Material list items use the reference's 40/20 dp selection radii.
  They are not cards or grouped departure rows. Selection is announced as a radio choice without
  adding a radio dot absent from the PNG.
- **D07:** Drive and Profit show as unavailable until a shift exists; no route is added that
  opens shift-dependent content without starting a shift. Radio rings use the stock component.
- **D08:** The driver's shift has no bay assignment. The park title says terminal; the real route
  is in the pill, the actual route demand and shift profit replace sample values, and the body
  does not claim that boarding is visible before location sharing.
- **D09:** The prototype map is illustrative. The screen keeps MapLibre and the actual driver
  position rather than drawing its street grid, route polyline, or vehicle marker. The server
  publishes a position, not an arrival time. The spec also requires a Material drag handle,
  which is absent in the PNG.
- **D10:** The API returns totals for the active shift, not daily or weekly history. Today
  labels the displayed value as shift profit. This week shows the real unavailable state
  instead of the sample chart and totals. Edit amounts opens a Material sheet for the existing
  ledger form and uses the existing save callback. The screenshot uses figures entered through
  that form on the isolated QA service, not values hardcoded in the screen.

## Final checks

- `:app:assembleDebug` and `:app:lintDebug` passed. Existing dependency, manifest icon,
  and KTX lint warnings remain; no lint checks were disabled.
- `:app:testDebugUnitTest` reported `NO-SOURCE`. The functional results above are emulator
  and local API checks, not automated unit-test coverage.
- The emulator display settings and the original server address were restored after capture.
