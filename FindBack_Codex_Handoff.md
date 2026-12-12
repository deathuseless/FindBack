# FindBack — Codex Engineering Handoff

> **Status:** implementation handoff / kickoff specification  
> **Date:** 2026-12-12  
> **Project:** FindBack — Offline AI-Assisted Personal Belongings Memory and Location-Aware Reminder System  
> **Platform:** Native Android; **no website, required backend, or custom tracking hardware**  
> **Audience:** Codex or another coding agent implementing the Android repository  
> **Source of product intent:** the separately drafted *FindBack Capstone Plan*; this handoff takes priority on immediate engineering sequencing and implementation constraints.

---

## 0. Instructions to Codex — read before touching code

**Mission:** Build a usable, offline-first Android application that remembers **where a person last recorded an object**, lets them search that memory using everyday language, and can eventually remind them when leaving a saved location. Produce compilable, tested code in deliberate milestones, not a pile of placeholder screens.

**Start with Milestone 1 only.** Do **not** try to integrate a multi-gigabyte language model, sophisticated scene understanding, or background geofencing before a reliable object-capture → save → search → retrieve flow exists. Model interfaces, search logic, and locations should be replaceable from the start.

**Working rules:**

1. Inspect the existing repository and installed development tools first. Preserve existing configuration, user work, git history, and naming conventions. If the repository is empty, create a clean new Android Gradle project.
2. Use Kotlin, Jetpack Compose, Material 3, CameraX, Room, Coroutines/Flow, and AndroidX ViewModel. Prefer a **single Gradle `:app` module with organized packages** at the start; do not create a complicated multi-module build before it is necessary.
3. Follow current stable Android/Jetpack documentation and **verify dependency compatibility before selecting versions**. Prefer a version catalog (`libs.versions.toml`). Do not invent package names, model artifacts, or Gradle versions. Do not use alpha APIs unless required and documented.
4. No network endpoints, Firebase, authentication service, cloud AI, account registration, or analytics SDK in the MVP. Local user photos, object descriptions, and locations must never be uploaded silently.
5. Implement true vertical slices. Each increment should be runnable and testable, including offline or denied-permission behavior.
6. Do not pretend a placeholder classifier is real AI. Provide an honest lexical/manual search fallback until real models are verified, downloaded/bundled, and tested on the target device.
7. Do not silently request background location. Explain the optional Proximity Guard feature and request permissions contextually only when the user enables it.
8. **Never claim the object is currently at a location.** Always say **“last recorded at”** or **“last photographed at.”** A phone's coordinates are not an object's real-time location.
9. Avoid unnecessary abstraction, `TODO()` crashes, unused dependencies, empty catch blocks, dead code, placeholder data in production screens, hard-coded secrets, and misleading success messages.
10. After changes, run available tests/build/lint, report exact commands and outcomes, and distinguish verified behavior from things not tested because the environment lacks Android SDK or an emulator.

### Suggested first Codex prompt (paste this into Codex)

```text
Read FindBack_Codex_Handoff.md completely and inspect this repository.
Implement Milestone 1 only: an offline native Android app using Kotlin,
Jetpack Compose, CameraX (plus Photo Picker import), Room, MVVM, and
repository interfaces. Build these flows end to end:

- onboarding/permissions explanation (no forced location permissions)
- Home / object gallery
- capture or import a photo
- register an object with a name, optional description/tags, and a
  user-confirmed location label
- save the photo in app-private storage and the object/sighting in Room
- search saved objects by name/tags/description using a local query parser
- accept natural-language queries such as "where did I last put my
  calculator?" using deterministic retrieval and templated answers
- object details with the last saved location, photo and history
- priority selector: LOW / MEDIUM / HIGH (no live geofencing yet)
- edit/delete operations, including associated file cleanup
- meaningful empty, loading, permission-denied and error states

Create interfaces for future VisualEmbeddingEngine, ChatEngine,
LocationProvider and ProximityGuard but do NOT fabricate model inference.
Add unit tests for object/sighting queries, deterministic conversational
search, search ranking, and deletion behavior. Add a concise README with
build steps and feature status.

Use existing repo conventions if present. Otherwise bootstrap a sensible
project with package name `app.findback` (change only if the repo already
has an established application ID). Prefer stable, compatible dependency
versions. Build/test/lint where available. At the end show changed files,
what works, tests run, remaining issues, and precise next steps.
```

---

## 1. Product vision

FindBack is an **offline personal visual-memory application** for everyday belongings. People can photograph a calculator, bag, keys, wallet, charger, or another object and save where they left it. Later they ask FindBack questions like:

- “Where did I last put my calculator?”
- “I can't find the black bag with a SOG sticker beside it.”
- “What was the last place I saved my charger?”
- “Show the photo of my glasses from yesterday.”

FindBack retrieves **evidence-backed matches** (photo + location label + recorded time) rather than relying on a chatbot's invented memory. If it has multiple plausible records, it shows candidates and asks the user to choose.

A later **Proximity Guard** feature can remind someone when their **phone exits the general geographic area** where a priority item was last recorded. This is **best-effort departure checking**, not AirTag-style detection of the item itself. Future BLE tags are explicitly out of scope for the initial capstone.

### North-star user journey

1. Open FindBack → tap **Save object**.
2. Capture/import an image → select/crop the relevant object (manual cropping acceptable for MVP).
3. Name it **Black Calculator**, optionally add aliases/tags, enter **Bedroom / Bookshelf**.
4. Save; photo and sighting history are persisted locally.
5. Later type **“where did I last put my calculator?”** in chat/search.
6. Receive **“Last recorded at Bedroom / Bookshelf”**, with the actual saved photo and date/time.
7. When the item moves, record another sighting; the old record remains in history.
8. Optionally mark it HIGH priority and enable Proximity Guard after the baseline is stable.

### The key usability hypothesis

Does FindBack save more time and frustration than it costs users to record their belongings? Keep the capture experience short, explicit, and reliable.

---

## 2. Scope and delivery gates

| Level | In scope | Definition of done |
|---|---|---|
| **Milestone 1 — Offline core** | capture/import, local storage, object registration, labels, aliases/tags, sighting history, local text search, lightweight chat/search UI, priority flags | Full end-to-end flow survives app restart and airplane mode; tested with real local data |
| **Milestone 2 — Visual memory** | OCR on saved photos, optional object crop suggestion, text–image embeddings, image-to-image retrieval, explainable ranking | A user can search photo content and review correctly grounded matches; no AI fabrication |
| **Milestone 3 — Conversational assistant** | optional local LLM, multi-turn clarification, grounded answer generation | LLM output cites local record IDs; no hallucinated objects/locations; fast fallback always available |
| **Milestone 4 — Proximity Guard** | opt-in coordinate capture, high-priority geofences, exit notifications, reminders and suppression | Works best-effort under Android OS restrictions; handles denied permission and duplicates correctly |
| **Milestone 5 — Capstone evaluation** | test corpus, performance measurements, participant usability study, documentation | Reproducible results and honest discussion of limitations |

**Out of scope for the initial release:** cloud sync, website/dashboard, accounts, custom AirTag-like hardware, crowdsourced tracking, GPS monitoring of physical objects, indoor room-level GPS accuracy, surveillance/continuous camera recording, autonomous recognition of every object in arbitrary scenes, paid APIs.

---

## 3. Technology choices

| Area | Preferred choice | Implementation note |
|---|---|---|
| Application | Kotlin Android | One native codebase; no JavaScript or webview UI |
| UI | Jetpack Compose + Material 3 | Dynamic color optional, accessible controls |
| App architecture | ViewModel + unidirectional UI state + repositories | Kotlin Coroutines/Flow; lifecycle-aware collection |
| Build | Gradle Kotlin DSL + version catalog | Current stable compatible Android Gradle Plugin/Kotlin/Compose toolchain |
| Camera | CameraX | Allow importing via Android Photo Picker for emulator/testing and permission fallbacks |
| Data | Room / SQLite | Store structured object/sighting records; transactions for consistency |
| Image files | Internal app-private storage | Store relative file identifiers, not stale temporary content URIs |
| OCR, Milestone 2 | **Bundled** ML Kit Text Recognition v2 | Bundle local model to ensure airplane-mode operation; do not accidentally choose Play-services-on-demand path |
| Object crop hints | Manual crop initially; ML Kit detector later | ML Kit's built-in classes are coarse; it does not identify exact personal items |
| Semantic retrieval, Milestone 2 | EmbeddingGemma 2 (candidate) via LiteRT-compatible Android runtime | Validate availability, conversion, performance, licensing and on-device support first; retain interchangeable embedding interface |
| Conversation, Milestone 3 | Gemma 4 E2B (candidate) via LiteRT-LM | Optional large quantized model; confirm actual hardware memory/latency; app must work without it |
| Vector comparison | In-process normalized cosine similarity | Sufficient for a modest capstone-sized collection; no remote vector DB needed |
| Location | Fused Location Provider | Only when asked and explicitly permitted; user confirms place label |
| Departure alerts | Google Play services Geofencing API | Opt-in only; grouped place-level/geofence IDs; no polling loop |
| Scheduled maintenance | WorkManager | Async indexing and cleanup; **not** the geofence event source |
| Secrets | Android Keystore when encryption keys are needed | Do not claim all Room data is encrypted unless encryption is actually implemented and tested |
| Unit tests | JUnit + kotlinx-coroutines-test | Also include Room in-memory tests and Compose UI tests where feasible |
| Research evaluation | Test fixtures + optional Python notebook outside Android app | No Python runtime needed on the user's device |

**Caution about model sizes and tooling:** EmbeddingGemma 2 is a real multimodal embedding model, but an Android-ready package, backend, and memory usage must be established on target hardware. Gemma 4 E2B as distributed for LiteRT-LM can occupy approximately **2.6 GB of model storage**, before runtime memory. Large models are not a prerequisite for the MVP. The latest LiteRT-LM Android Kotlin artifacts may require a more recent Kotlin compiler than other plugins support; check compiler + Android Gradle Plugin + dependency compatibility before integrating them.

**Target compatibility:** Start with a supported `minSdk` appropriate to your tested Android/CameraX/Room dependencies, preferably API 26+ if compatible. Use the current installed compile/target SDK and Google Play policy requirements as applicable. Do not hardcode unknown library versions in the prompt.

---

## 4. Architecture and data boundaries

```text
FindBack (single Android app)
│
├── Presentation (Compose screens + ViewModels)
│   ├── Home / gallery
│   ├── Add / edit object
│   ├── Search / chat
│   ├── Object detail / location history
│   └── Settings / permissions / Proximity Guard
│
├── Domain (Kotlin data models, use cases, interfaces)
│   ├── RegisterObjectUseCase
│   ├── RecordSightingUseCase
│   ├── SearchObjectsUseCase
│   ├── GetLastSeenUseCase
│   └── ResolveReminderUseCase
│
├── Data (repositories and local persistence)
│   ├── Room DAOs / entities
│   ├── Internal image storage
│   └── Local index / query and ranking
│
├── AI adapters (optional and replaceable)
│   ├── OcrEngine
│   ├── VisualEmbeddingEngine
│   ├── ObjectRegionEngine
│   └── ChatEngine
│
└── Platform adapters
    ├── Camera / photo picker
    ├── LocationProvider
    ├── GeofenceScheduler
    └── NotificationSender
```

**Design principles:**

- The repository and **domain-layer truth** determine which object exists, when it was saved, and where it was recorded. The chatbot may summarize; it **must not invent or modify authoritative fields**.
- Separate **object identity** from **individual sightings**; one object has multiple sightings over time.
- Keep geographic coordinates **nullable**, since many useful registrations happen indoors without GPS.
- The latest sighting is selected by timestamp with deterministic tie-breaking; never overwrite earlier history.
- AI outputs carry provenance (`modelId`, `preprocessingVersion`, `sourceSightingId`) and a score, not just free text.
- Keep fast lexical/metadata retrieval available when the AI model is missing, slow, incompatible, or crashes.
- Integrate optional capabilities through stable interfaces; don't make AI imports appear in UI code.

### Candidate interfaces (illustrative Kotlin signatures)

```kotlin
interface ObjectRepository {
    fun observeObjects(): Flow<List<SavedObject>>
    suspend fun createObject(input: NewObject): String
    suspend fun recordSighting(input: NewSighting): String
    suspend fun findObject(objectId: String): SavedObject?
    suspend fun latestSighting(objectId: String): Sighting?
    suspend fun deleteObject(objectId: String)
}

interface ObjectSearchEngine {
    suspend fun search(query: String, limit: Int = 10): List<SearchHit>
}

interface VisualEmbeddingEngine {
    val modelId: String
    suspend fun embedImage(photoPath: String): FloatArray
    suspend fun embedText(query: String): FloatArray
}

interface ChatEngine {
    suspend fun respond(query: String, evidence: List<SearchHit>): ChatAnswer
}

interface LocationProvider {
    suspend fun getCurrentFix(): LocationFixResult
}

interface ProximityGuard {
    suspend fun arm(objectId: String, sightingId: String): ArmResult
    suspend fun disarm(objectId: String)
}
```

These are *contracts*, not drop-in compilation-ready source. Design actual types in the project and preserve clean boundaries.

---

## 5. Proposed database schema (Room)

**`SavedObject`**

| Field | Type | Notes |
|---|---|---|
| `id` | String UUID primary key | Stable identity across sightings |
| `displayName` | String | User-confirmed name; required |
| `description` | String? | Optional user-entered identifying details |
| `aliases` | normalized child table or JSON converter | Search aliases |
| `tags` | normalized child table or JSON converter | Text search fallback |
| `priority` | enum LOW/MEDIUM/HIGH | Default LOW |
| `createdAt` / `updatedAt` | epoch milliseconds | Timestamp handling |

**`Sighting`**

| Field | Type | Notes |
|---|---|---|
| `id` | String UUID primary key | One immutable sighting record |
| `objectId` | foreign key to SavedObject | `ON DELETE CASCADE` at DB level |
| `photoRelativePath` | String | App-private, owned image file |
| `recordedAt` | epoch milliseconds | Use capture/save semantics consistently |
| `locationLabel` | String | User-confirmed: e.g., `Bedroom / Chair` |
| `latitude` / `longitude` | Double? | Optional phone coordinates at capture |
| `horizontalAccuracyMeters` | Float? | May be unknown |
| `note` | String? | e.g., `next to SOG sticker` |
| `source` | enum CAMERA/PHOTO_PICKER/MANUAL | Record provenance |
| `ocrText` | String? | Populated in later milestone |

**`PhotoEmbedding`** (Milestone 2)

| Field | Type | Notes |
|---|---|---|
| `id` | String UUID primary key | One indexed photo/crop |
| `sightingId` | foreign key | Link to original saved photo |
| `modelId` | String | Versioned model identity |
| `preprocessingVersion` | String | Needed for reliable re-index |
| `dimension` | Int | Must match vector length |
| `vector` | ByteArray/BLOB | Use consistent Float32/other format |
| `createdAt` | Long | Timestamp |

**`GuardState`** (Milestone 4)

| Field | Type | Notes |
|---|---|---|
| `objectId` | PK/FK | Guard belongs to a specific object |
| `sightingId` | FK | Guards the location of a chosen sighting |
| `enabled` | Boolean | Explicit opt-in |
| `status` | ARMED/PAUSED/ACKNOWLEDGED/UNAVAILABLE | State machine |
| `geofenceGroupId` | String? | Nearby objects may share a place fence |
| `lastNotifiedAt` | Long? | Duplicate suppression |
| `acknowledgedAt` | Long? | User confirmation time |

**Storage integrity:** Write image to a temporary internal file, persist DB state transactionally where possible, then finalize/clean up; handle failures with compensation. Delete orphaned photos after interrupted operations. Test that deleting an object deletes its associated photos and vectors, not just Room rows. If the same file is shared by two sightings, use clear ownership/reference semantics rather than deleting a shared file prematurely.

### Important semantic distinctions

- `SavedObject` = user's concept of an item (one black calculator).
- `Sighting` = one time/photo/place where it was recorded.
- `LocationFix` = where the **phone** was at a given time, with uncertainty.
- A saved coordinate is **not** evidence that the item remains there.
- A high search similarity score is **not** verification of physical identity.

---

## 6. Product screens and interaction requirements

### Home / gallery

- Recent objects with thumbnail, name, and last recorded place.
- Prominent **Save object** and **Ask FindBack** actions.
- Search field accepts phrases, not only exact names.
- Meaningful empty-state CTA; no fake sample items in user storage.

### Registration

1. Capture with CameraX or import with system Photo Picker.
2. Preview, rotate/crop if available (manual crop is sufficient initially).
3. Enter/confirm `displayName`, optional aliases/tags/description.
4. Enter/confirm location label; GPS capture is **optional** and must never block save.
5. Choose priority LOW/MEDIUM/HIGH.
6. Save photo and DB records; show explicit success only after persistence succeeds.

### Object detail

- Display user-confirmed name, last photo, last recorded label, and timestamp.
- Allow new sighting, edit metadata, priority change, and deletion with confirmation.
- List earlier sightings in reverse chronological order.
- Show coordinates only when available; never replace location labels with vague GPS guesses.

### Search / chat

- Support queries including `where did I last put my calculator`, `bag with sticker`, and `show my charger`.
- Initial deterministic path: normalize text; strip common conversational fillers; match names/aliases/tags/description/location; return top candidates.
- Create a **templated response** from structured records, e.g. `I found "Black Calculator". Last recorded at Bedroom / Bookshelf on …`.
- Multiple matches: `I found 3 possible matches` with clickable evidence cards; no arbitrary confident single-object assertion.
- No matches: `I couldn't find that in your saved records.` Do not hallucinate.
- Long queries should not crash; results should be deterministic in tests.

### Proximity Guard settings (later)

- Explain the difference between **phone-location reminder** and true item tracking.
- Offer LOW / MEDIUM / HIGH priority descriptions, pause controls, and known-safe-place suppression.
- Android permissions requested only on enabling the feature. Graceful fallback to a manual departure checklist when denied.
- Confirmation options: **I have it**, **I left it there**, **Remind me later**. Selecting **I have it** acknowledges the alert; it **does not** fabricate a new object location record.

---

## 7. Search and AI design

### Milestone 1 — fast deterministic search

Search confirmed object names, aliases, tags, descriptions and sighting notes/location labels. Use a simple local tokenizer and weighted ranking:

1. Exact object-name match.
2. Token match in name and aliases.
3. Match in tags and description.
4. Match in user-entered sighting note/location label.
5. Sort ties by latest sighting time and stable object ID.

Do not use a chat LLM just to fetch rows from Room. Keep a small intent parser for common `where`, `last put`, `find`, `show` phrasing, then use templated grounded answers.

### Milestone 2 — visual similarity and OCR

Index **at registration time**, not at search time:

```text
Saved photo
  ├─ user-confirmed object/crop
  ├─ OCR: text visible in scene (e.g., SOG)
  ├─ image embedding from local model
  └─ persisted Sighting ID + model metadata

Incoming query
  ├─ parse / normalize text
  ├─ lexical & OCR matches
  ├─ text embedding → cosine similarity against saved image embeddings
  ├─ optional image-to-image query
  └─ fused ranked results with provenance and user confirmation
```

Important: a phrase like **“bag with a SOG sticker beside it”** requires more than identifying a generic bag. Search OCR from the **same saved scene**, and retain the scene photo. Do **not** assert that a specific sticker is spatially beside the bag unless regions/spatial relationships have actually been computed or manually confirmed. Model scores should be calibrated empirically; do not hardcode a fictional “95% certainty.”

For small collections, normalized cosine similarity in memory is adequate. Re-index when the embedding model or preprocessing version changes, and keep query/document embeddings in the same vector space and dimensions. If you truncate EmbeddingGemma 2 vectors, normalize again before comparing.

**Offline requirement:** use supported on-device model runtime and bundled/explicitly installed model assets. No hidden downloads or silent calls to hosted endpoints. If an optional model isn't installed, show **Fast Find mode**, not a broken chat interface.

### Milestone 3 — optional conversational responses

The language model is a presentation/interpretation layer over **retrieved evidence**. Retrieval runs deterministically and returns authoritative records first. Build the prompt using only minimal necessary fields, such as:

```json
{
  "userQuery": "I forgot where the bag with the SOG sticker is",
  "candidates": [
    {
      "objectId": "example-object-id",
      "sightingId": "example-sighting-id",
      "name": "Black Shoulder Bag",
      "lastRecordedPlace": "Bedroom / Chair",
      "note": "Sticker visible in scene",
      "recordedAt": "EXAMPLE_TIMESTAMP",
      "evidence": ["user note", "indexed OCR", "photo"]
    }
  ]
}
```

LLM instructions: **Don't invent locations, timestamps, ownership, recognition confidence, or unseen observations. If ambiguous, present choices. If no records, say so.** Validate model output against retrieved object IDs before linking any result. Never let unconstrained model text write to Room or activate geofences.

**Runtime gating:** only enable the local chat model after a compatibility test for app startup, RAM, model download/storage, thermal behavior, response latency, and airplane-mode operation on the reference phone. Explicitly document if users must opt into a **one-time model download** prior to fully offline chat. If device memory cannot handle the model, default to Fast Find.

---

## 8. Proximity Guard implementation (Milestone 4, not Milestone 1)

### Core sequence

1. User captures a photo and explicitly opts to save the phone's coordinates.
2. The user marks an object **HIGH** priority and activates Proximity Guard.
3. The app confirms that required permissions are granted and the saved location fix is usable.
4. The app registers a **place-level exit geofence** (potentially shared by multiple objects).
5. Android delivers a best-effort exit event to the registered `BroadcastReceiver` / `PendingIntent`.
6. The app checks the matching still-armed records and suppresses repeats.
7. The app notifies: **“Leaving the area where you last saved [object]. Check that you have it.”**
8. User confirms or dismisses; persist the state change.

### Platform limitations to enforce

- Android documents **approximately 100–150 m or larger geofence radii** for better reliability; it cannot guarantee detection as the user exits a bedroom, desk area, or tiny building.
- Background geofence events may be delayed **minutes** and require the appropriate Android background-location permissions; low-power modes, device customization, location settings, and unavailable network positioning can affect reliability.
- On Android 13+, request `POST_NOTIFICATIONS` contextually.
- Some Google Play services APIs limit the number of simultaneously registered geofences; maintain grouped place fences and clean up obsolete registrations.
- Respect denied permissions and settings changes. Never secretly poll GPS, bypass OS privacy controls, or continuously track movement.
- **No location ≠ no object memory:** users may still register objects and manually mark reminders without enabling geofencing.
- Geofencing can need Google Play services and supporting system signals; do **not** promise a fully standalone guaranteed offline departure event on every Android device. Core FindBack remains offline.

### Notification state-machine guardrails

- Arm against a specific `sightingId` and avoid stale geofence notifications after a later sighting is recorded.
- Disarm when object priority drops, Proximity Guard is disabled, or the object is deleted.
- Group multiple high-priority items at the same place into one notification.
- Support **safe places**, pause/snooze, acknowledgement, and deduplication.
- If `I have it` is tapped, acknowledge it; **do not** silently update last-seen location to the current GPS position.

---

## 9. Proposed repository organization

Avoid premature Gradle multi-module complexity. Start with a tidy single `app` module:

```text
FindBack/
├── README.md
├── AGENTS.md                         # optional: same build/test rules as this handoff
├── FindBack_Codex_Handoff.md
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/app/findback/
│       │       ├── MainActivity.kt
│       │       ├── ui/
│       │       │   ├── navigation/
│       │       │   ├── home/
│       │       │   ├── capture/
│       │       │   ├── objects/
│       │       │   ├── search/
│       │       │   ├── settings/
│       │       │   └── theme/
│       │       ├── domain/
│       │       │   ├── model/
│       │       │   ├── repository/
│       │       │   └── usecase/
│       │       ├── data/
│       │       │   ├── database/
│       │       │   ├── repository/
│       │       │   └── media/
│       │       ├── search/
│       │       ├── ai/
│       │       ├── location/
│       │       ├── proximity/
│       │       └── di/
│       ├── test/
│       └── androidTest/
└── docs/
    ├── architecture.md
    ├── milestones.md
    └── evaluation.md
```

Use the actual established application ID/package if the repo is already initialized. Avoid writing files merely to match the proposed tree; create directories as implementation warrants.

---

## 10. Detailed milestone work orders

### Milestone 1 — offline core (**implement first**)

**Implementation checklist**

- [ ] Detect existing repo state and available Android toolchain; bootstrap if empty.
- [ ] Build a single-activity Compose navigation app.
- [ ] Implement Room `SavedObject` + `Sighting` entities, foreign keys, DAOs, migrations strategy, and repositories.
- [ ] Implement internal-photo storage with safe filenames and deletion cleanup.
- [ ] Implement camera capture and Android Photo Picker fallback; handle missing camera/emulator.
- [ ] Implement registration form, validation and persist success/error states.
- [ ] Implement gallery, object details, recording additional sightings, and history.
- [ ] Implement search by name, aliases, tags, description, and known notes/location.
- [ ] Implement query parser and grounded templated chat/search answers.
- [ ] Implement priority LOW/MEDIUM/HIGH as stored metadata; **no geofence yet**.
- [ ] Implement edit/delete and ensure linked photos are actually removed.
- [ ] Handle airplane mode, permissions denial, corrupt/unavailable photo, empty gallery, and process restart.
- [ ] Add unit tests, Room instrumented tests where available, simple Compose smoke tests, README.

**Acceptance tests**

1. Register **Black Calculator** at **Bedroom / Bookshelf** with a photo.
2. Force close/relaunch app; its photo, name, and location remain present.
3. Ask `Where did I last put my calculator?` → returns actual saved object and last recorded place.
4. Record another sighting **School / Desk** → latest answer becomes School / Desk, previous Bedroom / Bookshelf remains in history.
5. Register a **Black Bag** with the manual note `SOG sticker beside it`; `bag with SOG sticker` retrieves it via metadata (no claim of AI scene understanding yet).
6. Register two matching objects → show candidates rather than inventing certainty.
7. Deny location permission → registration and retrieval still work.
8. Turn on airplane mode → all Milestone 1 functions still work.
9. Delete an object → all related DB records and owned photo files are cleaned up.
10. Run tests and build successfully, or report exact toolchain blockers without claiming success.

### Milestone 2 — vision indexing and retrieval

- [ ] Select/verify on-device runtime and model artifacts with proper licensing and size information.
- [ ] Add model deployment/install strategy and runtime capability detection.
- [ ] Add bundled on-device OCR; index saved photo text and handle missing OCR content.
- [ ] Add optional object-region/crop suggestion while preserving manual selection.
- [ ] Add image + text embedding engine and versioned embedding storage.
- [ ] Implement ranked hybrid search (name/tags + OCR + embedding similarity).
- [ ] Add user corrections and explicit `possible match` UI.
- [ ] Benchmark cold/warm embedding generation, memory, battery, and retrieval quality on actual test hardware.
- [ ] Keep lexical fallback functional without model assets.

### Milestone 3 — offline conversational model

- [ ] Confirm an actually supported Gemma 4 E2B LiteRT-LM artifact and Kotlin toolchain compatibility.
- [ ] Implement optional model import/install; no hidden network dependency.
- [ ] Add conversational context and multi-turn clarification using retrieved records.
- [ ] Validate evidence IDs before constructing answer/photo links.
- [ ] Implement cancellation, bounded context, memory-limit handling, and deterministic fallback.
- [ ] Benchmark cold start, p50/p95 latency, memory footprint and offline operation.

### Milestone 4 — Proximity Guard

- [ ] Add user education and optional foreground location capture on new sightings.
- [ ] Add geofence registration abstraction, permissions flow, `BroadcastReceiver`, notification channel.
- [ ] Implement eligible/high-priority place grouping and exit event deduplication.
- [ ] Add safe places, pause, confirm, and reminder history.
- [ ] Test real-device departures, permission revocation, OS throttling and stale-location behavior.

### Milestone 5 — formal research and capstone package

- [ ] Create sample dataset with user consent, or use fully staged/synthetic records for development.
- [ ] Measure object retrieval top-1/top-3 accuracy, latency, registration effort, search-task time, reminder delay/false alarms, memory and power usage.
- [ ] Compare against manual photo-gallery search and a basic keyword-only version.
- [ ] Recruit participants with proper consent/approvals; document limitations.
- [ ] Produce setup guide, test plan, evaluation report, architecture diagrams and repeatable defense demo.

---

## 11. Quality gates and evaluation

**Minimum engineering quality:**

- `./gradlew assembleDebug` succeeds when Android SDK is available.
- `./gradlew testDebugUnitTest` succeeds.
- `./gradlew lintDebug` reports no new fatal issues or explicitly documented blockers.
- `./gradlew connectedDebugAndroidTest` where an emulator/device is connected.
- No `INTERNET` permission for core MVP unless a later explicitly approved model-download workflow truly needs it.
- All data access via repositories; no blocking ML/DB operations on the main thread.
- No unnecessary permissions at app launch.
- No fake AI claims or fabricated timestamps, locations, or scores.

**Research metrics (proposed, not assumed outcomes):**

| Metric | Measurement |
|---|---|
| Top-1 / Top-3 retrieval | Correct object among first 1 / first 3 results |
| Visual-text retrieval accuracy | Correct item found from descriptions like `bag with SOG sticker` under controlled dataset |
| Search latency p50/p95 | End-to-end measured response duration on reference hardware |
| Capture effort | Median time + taps to register or update an item |
| Task efficiency | Time to locate last saved evidence versus manual photo browsing |
| Offline readiness | Core actions in airplane mode after model setup |
| Proximity alert latency | Event time vs notification delivery for real geofence exits |
| False reminder rate | Alerts when user didn't need the reminder, as reported by user |
| Resource footprint | App size, model storage, RAM peak, battery impact |
| User experience | Task success, usability questionnaire, participant comments |

**Performance targets for planning only** (must be benchmarked): lexical search under 200 ms for a small collection; visual retrieval ideally under about 2 seconds after capturing a query image on a reference phone; multi-turn LLM answers may be noticeably slower and need streaming/progressive UI. Do not state that these thresholds are achieved until tested.

---

## 12. Privacy, security, and reliability requirements

- Keep saved photos, metadata, coordinates, queries, and embeddings local by default.
- Use private app storage; do not dump images into world-readable directories.
- Request camera/location permissions only for the corresponding user-initiated feature. Prefer Android's Photo Picker for gallery imports.
- Avoid logging coordinates, private object details, or captured photos to Logcat in release builds.
- Include delete object/history/data options and explain backup behavior honestly.
- If encryption is implemented, store keys securely and test that sensitive files are actually encrypted. Do not label standard unencrypted Room data as encrypted.
- Do not collect or infer bystander identity from photos or run background camera surveillance.
- Treat all AI findings as suggestions and allow user correction.
- A location label is user-provided context, not proof of an object's current presence.
- Don't make a Proximity Guard notification sound like a guaranteed left-behind detection. Show **“Check whether you brought…”**.
- Implement graceful degraded mode for missing AI assets, declined permissions, no Play services, low storage, and insufficient RAM.
- Use no secret tokens or sensitive credentials in git.

---

## 13. Risks and mitigations

| Risk | Practical mitigation |
|---|---|
| User does not remember to photograph objects | Minimize registration taps; measure recording overhead |
| Similar-looking objects match incorrectly | Provide evidence photo, multi-match view, and user correction |
| OCR doesn't capture tiny sticker text | Retain user notes, original full-scene photo, and uncertain-result messaging |
| Embedding search does not capture spatial `beside` relation | Treat nearby OCR as weak evidence; implement explicit region relationships only if validated |
| On-device LLM is too large/slow | Keep Fast Find independent and default on lower-end hardware |
| ML SDK/version incompatibility | Verify official docs and build minimal model proof-of-concept before deep integration |
| Photos and DB drift after interrupted writes | Temporary files, compensating cleanup, orphan-file tests |
| Geofence fires late or fails indoors | Describe as best-effort; use practical radius, manual fallback, record observed delays |
| False leave-behind alerts | User-confirmed priorities, place grouping, pause/safe-place rules and deduplication |
| Scope becomes too large for capstone | Lock milestones and finish testable vertical slices; defer BLE tags/GPS enhancements |

---

## 14. Delivery report format for each Codex milestone

At the end of every coding session, report:

1. **Milestone / objective:** what was attempted.
2. **Implemented:** user-visible behavior, not just files created.
3. **Changed files:** short path list.
4. **Build/test/lint:** exact commands, passed/failed, and relevant error excerpts.
5. **Verification:** device/emulator/airplane-mode checks actually performed.
6. **Known gaps:** limitations and incomplete work, plainly stated.
7. **Next 3 actions:** focused, executable tasks.

Do not claim tests passed if SDK/emulator unavailable. Leave the repository in a coherent state. Don't promise background work or future execution.

---

## 15. Official technical references (review before implementing relevant milestones)

- Android app architecture: https://developer.android.com/topic/architecture
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- CameraX with Compose: https://developer.android.com/media/camera/camerax/compose
- Room persistence: https://developer.android.com/training/data-storage/room
- Android Photo Picker: https://developer.android.com/training/data-storage/shared/photopicker
- ML Kit Text Recognition v2 (check **bundled** dependencies): https://developers.google.com/ml-kit/vision/text-recognition/v2/android
- ML Kit Object Detection (coarse classes, unbundled initial model): https://developers.google.com/ml-kit/vision/object-detection/android
- EmbeddingGemma 2 model card: https://ai.google.dev/gemma/docs/embeddinggemma/model_card_2
- LiteRT-LM overview / Android: https://developers.google.com/edge/litert-lm/overview and https://developers.google.com/edge/litert-lm/android
- LiteRT-LM Kotlin getting started: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- Geofencing: https://developer.android.com/develop/sensors-and-location/location/geofencing
- Android background location: https://developer.android.com/develop/sensors-and-location/location/background
- Android notification runtime permission: https://developer.android.com/develop/ui/compose/notifications/notification-permission
- Google Play services geofence limits: https://developers.google.com/android/reference/com/google/android/gms/location/GeofenceStatusCodes

**Do not copy dependency versions from stale examples blindly.** Verify against the current official release notes and this repository's Kotlin/Gradle configuration.

---

## 16. Final kickoff instruction

**Do this now:** Implement **Milestone 1**, make it buildable and demonstrably useful **without AI**, and introduce clear interfaces for later models and Proximity Guard. A tested local app that can answer **“Where did I last put my calculator?”** from actual saved history is the foundation. **Do not trade that foundation for an elaborate but nonfunctional chatbot demo.**
