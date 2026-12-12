# Kotlin rules

## Gold standard

- Apply SOLID, KISS, and DRY. Keep responsibilities focused, contracts substitutable, interfaces narrow, and dependencies owned at the right boundary. Do not add interfaces or layers solely to satisfy a principle.
- Give each rule one implementation. Search for duplicates and callers before changing validation, mapping, or workflows. Share the invariant; keep caller-specific behavior visible. Do not abstract code that merely looks alike.
- No code smells: no god objects, feature envy, primitive obsession, magic values, dead code, hidden global state, deep nesting, or swallowed errors. Use guard clauses and names that expose intent.
- No comments in new application code. Express intent in names, types, and control flow. Put rationale in shared docs or a PR. Preserve required legal notices and generated text.
- No stubs or passthrough functions. Call the real operation directly. Do not add forwarding wrappers, overload families, one-method interfaces, or converters without a real contract or behavior. Framework entry points and required interface implementations are boundaries, not helper wrappers.

## File and API design

- Follow the [Gradle module layout](AGENTS.workspace.md#project-and-module-layout) and [Kotlin source folders](AGENTS.workspace.md#kotlin-source-folders) before adding packages or modules.
- Read the [Android Kotlin style guide](styleguide/android-kotlin-style-guide.md) and [Kotlin coding conventions](styleguide/kotlin-coding-conventions.md). Follow Android style where they differ. Keep one primary declaration per file unless declarations are closely related.
- Keep packages feature-focused and shallow until size justifies a split. Use the narrowest visibility. Place an extension near its owner only when it reads naturally on the receiver. Separate logical phases with one blank line; no walls of statements.
- Use idiomatic Kotlin: `val`, immutable views of collections, null-safe operators, named and default arguments, function types, and standard library operations. Do not chain scope functions or use `!!` to bypass an invariant. Prefer direct code over DSLs and factories that add no behavior.
- Use data classes for cohesive values, enums for named modes, and sealed types for closed states. Avoid boolean mode flags and strings for domain-critical values. Store money in integer centavos.
- New or changed functions, constructors, and composables have at most **four inputs**. Count the extension receiver and optional inputs; exclude the implicit instance receiver. Framework overrides and fixed external signatures are exempt. Remove unnecessary inputs first, put repeated dependencies on the owner, and group related inputs into a real request or state type. Never create a grab bag or one-use wrapper to pass the limit.
- Prefer a single function with named/default arguments to short forms that only forward defaults. Use nullable parameters only when absence is meaningful. Do not hand-roll a builder for a small Kotlin API.

### File order and spacing

- Put the primary type or entry point first. Put supporting declarations below it or in their own file when shared. Within a type, put owned state before public behavior and private helpers after callers; keep overrides together.
- Separate validation, state changes, I/O, and final results with one blank line when they are distinct steps. Keep short guards and closely related assignments together. Do not add blank lines just inside braces.
- Use expression bodies for simple calculations and mappings. Switch to a block when named intermediate values or separate steps make it clearer.

### Ownership and reuse

- Keep pure or self-contained work in top-level functions when it does not need instance state. Use an instance when it owns a dependency, state, or resource lifetime. Do not pass the same dependency through every call or make it globally mutable to avoid passing it.
- Accept the narrowest input that still fits the contract. Do not copy collections unless taking a snapshot or transferring ownership. Do not expose owned mutable collections to callers.
- Use one shared instance only for a real app-wide lifetime. Tie cleanup to the owner, keep per-operation data out of shared state, and guard concurrent mutation.
- Use the standard library for ordinary parsing, collections, and resource cleanup before adding helpers. Use generic code for real repeated type-independent behavior, not to hide two unrelated operations.

### Example: a cohesive request and one owned dependency

The route ID and time window describe one query. The reader belongs to the lookup instance. The lookup combines results rather than just forwarding a call.

```kotlin
data class DepartureWindow(
    val routeId: RouteId,
    val from: Instant,
    val until: Instant,
) {
    init {
        require(from < until)
    }
}

enum class DepartureFilter { SCHEDULED_ONLY, ALL }

class DepartureLookup(private val reader: DepartureReader) {
    suspend fun upcoming(
        window: DepartureWindow,
        filter: DepartureFilter = DepartureFilter.SCHEDULED_ONLY,
    ): List<Departure> {
        val departures = reader.read(window)

        return when (filter) {
            DepartureFilter.SCHEDULED_ONLY -> departures.filterNot { it.isCancelled }
            DepartureFilter.ALL -> departures
        }
    }
}
```

Call the same function with a named option when needed. Do not add a second method that only supplies the default.

### Example: put validation on the value it protects

Call the same parser from each boundary instead of copying validation into screens, endpoints, or imports.

```kotlin
@JvmInline
value class SeatCount private constructor(val value: Int) {
    companion object {
        fun parse(text: String): SeatCount? = text.trim().toIntOrNull()
            ?.takeIf { it > 0 }
            ?.let(::SeatCount)
    }
}
```

## Platform, errors, and data

- Keep portable UI and behavior in `commonMain`. Use platform source sets for system APIs and only introduce a boundary when there is actual platform behavior to isolate.
- Use the current non-deprecated API supported by the pinned Kotlin, Jetpack Compose, and Compose Multiplatform releases. Verify common-code availability and Android runtime API level separately. Do not copy stale samples, add compatibility shims without need, or silently opt into alpha dependencies.
- Use lifecycle-owned coroutines. Move blocking work off the main thread; preserve cancellation and exception causes. No `runBlocking` in app paths or silent catches. Handle expected failures with an explicit state or result at the layer that can act.
- Use nullable parsing for expected bad input; do not use exceptions to choose a normal branch. Use guard clauses and typed failures at boundaries. Catch specific exceptions only where the caller can recover or add actionable context.
- Use structured concurrency for related work and return only after its children finish. Close resources at the boundary that opened them. Measure before adding caches, pools, or concurrency to a hot path; remove redundant copies first.
- Validate untrusted inputs. Keep DTOs and database entities out of UI state; do not log credentials or passenger locations. Test migrations and preserve existing data and preferences.
- Add focused regression tests for logic changes. Test behavior rather than implementation details. Fix warnings at source; do not hide them with blanket suppressions.
