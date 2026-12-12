# BYAHENG BOHOL application map

The reference PNGs guide screen layout. Material 3 Expressive supplies typography and shapes. The app follows system light/dark mode, using dynamic colors on Android 12+ and Material defaults on Android 11. Compose Material icons cover standard actions and vehicles; the jeepney uses one shared XML vector.

## Screens and navigation

| Flow | Reference screens | Destination and behavior |
| --- | --- | --- |
| Passenger onboarding | 01–05, including 03a | Welcome, account form, ID form, review, approved account, location choice |
| Passenger terminals | 06–08 | Terminal picker, Tagbilaran board, Island Pier board |
| Passenger travel | 09–14 | Home, Routes, Route details, Vehicle ETA, Live trip, Alerts |
| Passenger states | 15–19 | Offline, location off, coming later, waiting for ride, waiting for boat |
| Driver onboarding | D01–D05 | Welcome, account form, ID and license form, review, registered account |
| Driver shift | D06–D10 | Vehicle choice, matching route choice, parked, driving/on water, profit |

Passenger tabs are Home, Routes, and Alerts. Driver tabs are Drive, Route, and Profit. Details and live trip use back navigation. Waiting is entered from the corresponding terminal board and can be stopped. New accounts remain in review; the two preconfigured mock accounts are verified for local use.

## Modules

- `app`: Android activity, permission/document picker, local persistence of nonsensitive account and shift state.
- `shared`: Compose screens, theme, navigation state, API models and typed client boundary.
- `server`: local HTTP API that holds mock accounts, routes, shifts, and driver-published location for two-device development.
- `api/openapi.yaml`: explicit HTTP contract and timestamp conventions.

The PNGs remain in ignored `.local/reference/` and are not packaged as screen backgrounds. The [Compose reconstruction tracker](ui-reconstruction.md) records comparisons from before the native theme migration.

## Live data and production boundary

The local server accepts driver location updates and exposes them to passenger devices. A vehicle with no recent driver update has no live marker or live ETA. Mock credentials and example schedules are local data; demand comes from active waiting requests, while revenue and costs are entered by the driver. Profit shows active-shift totals and does not substitute sample figures for unavailable weekly history. Production authentication, document storage and review, ETA computation, alerts, and verified transport schedules require a trusted backend and transport sources.

## Run on two devices

1. From the repository root, run `./gradlew :server:run` (`.\gradlew.bat :server:run` on Windows) on a computer reachable by both Android devices. The server listens on port 8080. Its default account, shift, waiting, and ledger state lives in the ignored `server/.local/server/state.json`.
2. Install the Android debug build on a phone or emulator. On a physical phone, use the same trusted local network as the server, allow inbound TCP port 8080 on the host, and set **Sign in > Server address** to `http://<computer-LAN-IP>:8080`. The Android emulator can use the default `http://10.0.2.2:8080`. Neither option requires a source change.
3. Sign in as `driver@byaheng.test` / `Drive123!` on one device and `passenger@byaheng.test` / `Ride123!` on the other. Select the same route, permit driver location, and keep the driver app open. The passenger tracking screen polls every five seconds; positions older than 30 seconds are withheld.
4. Internet access is needed for OpenFreeMap map tiles. Route names, departure times, and bay assignments bundled with the local service are examples. Live GPS position, shift status, passenger waiting count, and driver-entered ledger amounts come through the HTTP API.

The local service uses HTTP and mock credentials for testing on a trusted LAN. It does not verify identity documents, compute an ETA, push background location, or provide production authentication. Those capabilities need a production backend and Android foreground location service before public deployment.
