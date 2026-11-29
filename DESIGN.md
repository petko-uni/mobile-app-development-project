# Workout Log — Design Specification

## 1. Purpose

Workout Log is an offline-first Android app for people who exercise independently and want a simple record of their training. It replaces scattered notes with a searchable history of workouts. A user records where a session took place, which body part was trained, and a matching exercise. Each workout stores its date, duration, optional notes, and set-by-set details. A set contains repetitions, weight in kilograms, and a regular/power-set flag. Home highlights recent activity; History supports finding and managing records; Insights summarizes training totals. An optional inspiration card retrieves a quote from ZenQuotes and can be activated by shaking the device. Workout data stays on the device in Room, so logging and reviewing do not require an account or a network. The interface provides English and Russian resources. The design prioritizes quick entry, clear summaries, and a focused alternative to complex fitness platforms.

**Intended user:** an independent gym-goer who wants a personal workout journal rather than a training plan, social network, or cloud service.

## 2. Requirements and feature mapping

| Requirement | Workout Log design |
|---|---|
| Kotlin / Jetpack Compose | Single-activity Android app with Compose screens and Material 3 components. |
| At least three screens | Home, History, and Insights; the workout form is an additional screen. |
| Data entry and scrollable list | Workout form captures session and set data; History displays Room-backed records in a scrollable list. |
| Room CRUD | Create and update a session with its sets transactionally; observe records as `Flow`; delete sessions with cascading set deletion. |
| Two interface languages | English and Russian string resources, selectable through Android app-language settings. |
| Two technical features | ZenQuotes HTTP request and accelerometer-based shake detection. |
| Beyond-lab UI | Dependent dropdowns, a dynamic set editor, searchable/filterable history, and set-derived insights. |
| Theme Builder and Vector Asset | Material 3 schemes in `ui/theme/Color.kt` and `Theme.kt`; sports vector at `res/drawable/baseline_sports_gymnastics_24.xml`. |

## 3. Use cases

```mermaid
flowchart LR
    U[User]
    subgraph WL[Workout Log]
        A((Record workout))
        B((Find / manage history))
        C((Review insights))
        D((Get inspiration))
    end
    DB[(Room: sessions + sets)]
    API[ZenQuotes API]
    SENSOR[Accelerometer]
    U --> A
    U --> B
    U --> C
    U --> D
    A --> DB
    B --> DB
    C --> DB
    D --> API
    SENSOR --> D
```

### UC-01 — Record a workout

| Item | Description |
|---|---|
| Goal / trigger | Save a completed workout from Home, or edit an existing one from History. |
| Preconditions | App is open. An edit starts with an existing session selected. |
| Main flow | Open the form; choose location and body part; choose an exercise filtered for that body part; enter date, positive duration, and optional notes; add one or more sets with reps, kilograms, and power-set status; save. The form validates required values and Room saves the session and numbered sets in one transaction. |
| Alternatives / exceptions | “Other” location accepts a custom value. Invalid date, duration, selections, or set values disable saving. Editing prepopulates the form and replaces its previous set rows. |
| Result | The session and its sets are persisted locally. Save returns to Home. |

### UC-02 — Find and manage workout history

| Item | Description |
|---|---|
| Goal / trigger | Find, edit, or delete a previously recorded workout from History. |
| Preconditions | History can be opened whether or not records exist. |
| Main flow | Browse newest-first cards; optionally search by workout details/notes and select all-time or this-week; choose Edit or Delete. Edit opens the populated form. Delete asks for confirmation. |
| Alternatives / exceptions | Clearing search/filter restores the broader list. Cancelling deletion preserves the record. No matches show an empty state. |
| Result | An edit is saved to the same session; a confirmed deletion removes the session and its sets; cancellation leaves both unchanged. |

### UC-03 — Review insights and get inspiration

| Item | Description |
|---|---|
| Goal / trigger | Review training metrics, or request a motivational quote from Insights. |
| Preconditions | Insights is available; metrics may be zero when no workouts have been logged. |
| Main flow | View totals calculated from local sessions and sets. Tap the inspiration button or shake the device to request a quote; show the returned quote and author. |
| Alternatives / exceptions | The button works if no accelerometer is available. While loading, repeated requests are ignored; network or response errors show feedback. |
| Result | Local statistics remain available offline. A quote appears only after a successful response. |

## 4. Navigation and screen designs

Bottom navigation connects Home, History, and Insights. Logging from Home opens the workout form. Editing from History opens the same form prepopulated. Saving either new or edited data returns to Home; Back from the form also returns to Home. Confirmed deletion stays in History.

```mermaid
flowchart LR
    H[Home] -->|Log workout| F[Workout form]
    L[History] -->|Edit| F
    F -->|Save| H
    F -->|Back| H
    L -->|Search / filter| L
    L -->|Delete| D{Confirm?}
    D -->|Yes| L
    D -->|Cancel| L
    H <-->|Bottom navigation| L
    H <-->|Bottom navigation| I[Insights]
    L <-->|Bottom navigation| I
    I -->|Tap or shake| Q[Request quote]
    Q --> I
```

| Screen | Low-fidelity layout and purpose |
|---|---|
| **Home** | `Weekly totals` → primary **Log workout** action → three recent sessions → empty state on first use. |
| **History** | Search field → all-time/this-week filter → scrollable workout cards with set details and Edit/Delete actions. |
| **Workout form** | Location → body part → dependent exercise → date and duration → set editor → optional notes → Save. The same form supports create and edit. |
| **Insights** | Session/time totals → set/repetition/volume/power-set metrics → inspiration card with quote, loading/error feedback, and button. |

## 5. Data design

Room stores a session and its sets in separate tables. A session can have multiple sets; deleting a session cascades to its set rows. Newly saved workouts require at least one valid set. Pre-existing sessions remain preserved through migration and may have no set rows.

```mermaid
erDiagram
    WORKOUT_SESSION ||--o{ WORKOUT_SET : contains
    WORKOUT_SESSION {
        int id PK
        string activity
        string bodyPart
        string location
        date date
        int durationMinutes
        string notes
    }
    WORKOUT_SET {
        int workoutId PK, FK
        int setNumber PK
        int reps
        double weightKg
        boolean isPowerSet
    }
```

The `workout_sets` composite key is (`workoutId`, `setNumber`). Its foreign key references `workout_sessions.id` with `ON DELETE CASCADE`. Database version 2 migration adds body-part/location columns when absent, assigns `UNSPECIFIED` defaults, and creates the set table and index.

## 6. Insights calculations

| Metric | Calculation |
|---|---|
| Sessions / time | Session count; sum of `durationMinutes`. |
| Sets / reps | Number of set rows; sum of set `reps`. |
| Lifted volume | Sum of `reps × weightKg`, displayed in kilograms. |
| Power sets | Count of rows where `isPowerSet` is true. |
| Average reps per set | Total reps divided by set count; zero when no sets exist. |

## 7. Separation of concerns

```mermaid
flowchart LR
    UI[Compose UI and state<br/>WorkoutLogApp + screens]
    LOGIC[App logic<br/>WorkoutCatalog, HistoryFilter,<br/>WorkoutStats, form validation]
    DAO[Room DAO<br/>Flow queries + transactional save]
    DB[(WorkoutLogDatabase<br/>WorkoutSession + WorkoutSet)]
    QUOTE[ZenQuoteService]
    SENSOR[Android accelerometer]
    UI --> LOGIC
    UI --> DAO
    DAO --> DB
    UI --> QUOTE
    SENSOR --> UI
```

The single activity starts the Compose app. `WorkoutLogApp` collects DAO flows and owns top-level navigation and coroutine actions; screen composables hold form/filter state. Pure helpers handle catalog choices, history filtering, and statistics. `WorkoutSessionDao.saveWithSets()` performs parent and child writes in a Room transaction. `ZenQuoteService` handles quote retrieval, and the inspiration card registers/unregisters the accelerometer listener with its Compose lifecycle.

**Current architecture note:** the implementation directly connects Compose UI to the DAO; it does not currently have a separate ViewModel or repository. This document describes the code as implemented rather than claiming those layers exist.

## 8. Visual design and accessibility

The app uses a fixed dark Material 3 scheme generated in `ui/theme/Color.kt` and applied by `ui/theme/Theme.kt`. Key colors are background `#11140F`, surface `#191D17`, primary `#A7D393`, and dark primary `#426834`. Use clear type hierarchy, consistent spacing, rounded cards, and visible navigation labels.

Keep controls labelled, touch targets comfortable, text readable at larger font sizes, and meaning independent of color alone. Confirm destructive deletion and show localized network/loading errors. Quote text from the remote service is English.

**Out of scope:** accounts, cloud sync, reminders, training plans, and social features.
