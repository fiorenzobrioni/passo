# Passo — Technical Planning

> Companion to [VISION.md](VISION.md). This document defines the architecture, the design of the tracking engine, and the delivery phases.
> It is written to be read by humans and by Claude Code.
>
> How it is kept, and where its closed parts went (the phases done, the log's past periods): «How it is made», below.

---

## How it is made (2 Nov 2026)

The same rules as the family's other plans (owner, 2 Nov 2026: "the same rules and mechanism,
so they are uniform"):

- **This file** is the live plan: how it is made, the state, what is open, the architecture
  (§1 to §10, §12 to §14, cited by number in the code), the phases not yet done (§11), and the
  log of the current period (§15). A new decision or deviation is written **at the end of §15's
  log**, one entry each, with its date and who asked, as always; a box opened or ticked goes in
  «Open» below.
- **`docs/planning/NN-<period>.md`** are the closed parts of the plan (the phases done, the log's
  past periods), **frozen**: never edited. A decision that changes an archived one is written
  here, naming the archived file and the entry it changes.
- **`docs/planning/README.md`** is the index of every archived title (`##`, `###`, `####`) and
  every log entry (its bold title), with its line: a reference by name in the code («§11
  Phase 10», «§15 "Phase 11's device checks done"») that is not in this file is found there. It
  is written by `python3 tools/planning_index.py`, never by hand, and changes only when the plan
  is archived (`--check` says whether it is behind).
- **Archive** when §15's log passes ~1,000 lines, or at a release, whichever comes first: the log
  becomes the next archive file (with the same header as the others), a phase done moves with it,
  here an empty log stays with its start date, «Open» is read again, and the index script is run.

## State

- **Released**: 1.0.0 (1 Oct 2026, `v1.0.0`), 1.1.0 (2 Nov 2026, `v1.1.0`) and **1.2.0** (9 Dec
  2026, `v1.2.0`, tagged on `main` at the owner's word, after the merge of PR #82): its notes in
  `CHANGELOG.md`, its record in `docs/CHANGELOG-1.2.0.md`. What comes after it goes in
  `CHANGELOG.md`, `[Unreleased]`.
- **Done since 1.0.0**: Phase 11 (the Ways and the city walks), Phase 13 (the interval walk), Phase
  14 (more ways, beyond Europe), in archive 01 with Phases 0 to 8 and 10; Phase 12 in archive 03.
- **Done on 2 Nov 2026**: Phase 12, Your year on foot (archive 03), checked on a device by the owner.
- **Not started**: Phase 9, Google Play (optional, later; §11, below).
- **Done on 21 Nov 2026**, checked on a phone by the owner (archive 05, «The phone checks up to
  Phase 23 done»), released in 1.2.0 (9 Dec 2026): the first of the location's phases
  (`docs/adr/0016-location.md`; archive 04, from «Location, for an outing that asks for it» on),
  Phase 15, the measured outing, and Phase 16, the outing's page, released together or not at
  all; Phase 17, the step that learns; Phase 21, the open outing, in three steps; Phase 23, the
  doors, with Your outings. All five in archive 05, with the log that built them; the figures of
  the measures written on 9 Dec 2026, and all five released in 1.2.0 with the widgets' finish
  (archive 06).
- **Next: 18**, a city walk measured with GPS (re-planned on 19 Nov 2026), not started, and to
  be weighed by the owner before it is (22 Nov 2026). Phases 19 and 20 dropped; Phase 22, the
  walk already begun, later, when the owner asks.

## Open

What is left to do or decide, in one place: a box opens here, naming the entry it comes from,
and closes here, naming the one that closes it. Phase 12's own boxes stay in its section (§11).

- [ ] **Baseline Profiles; R8 full mode; startup check** (archive 01, «Phase 7»).
- [x] **The accessibility scanner reports no critical issues** (archive 01, «Phase 7»). Done by
  the owner (confirmed on 21 Nov 2026).
- [x] **The full install and update path**: install the last release, then update to the next
  over it, with the data kept (archive 01, «Phase 8»). Done by the owner on 2 Nov 2026, 1.0.0 to
  1.1.0, before the tag («I did the tests and everything works»); the database's road from schema
  3 to 6 is also tested (`UpgradeFromFirstReleaseTest`).
- [x] **On a device (owner): the new icon** (archive 04, «The new icon: two prints on the green», 9 Nov
  2026): the launcher icon in the phone's own mask, the themed icon, the status-bar icon and the
  Quick Settings tile, the Outing shortcut and the walker on an outing's bar. Done by the owner on
  9 Nov 2026 (archive 04, «The new icon checked on the phone»).
- [x] **On a device (owner): the Outing shortcut as an adaptive icon** (archive 04, «The Outing
  shortcut, an adaptive icon», 9 Nov 2026): long press on the icon, in the phone's own mask and
  with the themed icons on. Done by the owner on 9 Nov 2026 (archive 04, «The adaptive shortcut checked
  on the phone, and Tetto in the family»).
- [x] **On a device (owner): each outing's shortcut wears its own mark** (archive 04, «Each outing's
  shortcut wears its own mark», 9 Nov 2026): after starting or saving a plan, a long press on the
  icon shows the interval walk with its slow and fast line, a run with its bolt. Done by the owner
  on 9 Nov 2026 (archive 04, «The outings' own marks checked on the phone»).
- [x] **On a device (owner): a 30-minute interval outing with the screen off**: each change
  felt, its delay read from the log, the battery check of §9, numbers in `docs/battery/`
  (archive 01, «Phase 13»). Done by the owner (confirmed on 21 Nov 2026). Its numbers are
  left to the box «The figures of the two measures, written», below.
- [x] **On a device (owner): the new ways' maps** in both themes and on an open foldable; the
  Ways page with its groups at twice the text size (archive 01, «Phase 14»). Done by the owner
  (confirmed on 2 Nov 2026).
- [x] **On a device (owner): an outing left still on a phone with no wake-up step counter**: the
  log's `SIGNAL_WAKE` row says it was let go about 15 minutes after the last step (archive 03, «2 Nov
  2026. A review of the wakes»). Done by the owner on 2 Nov 2026, before the tag.
- [x] **Your year on foot names the cities walked that year** (archive 01, «Phase 11»): done
  with Phase 12, on its ways' page (archive 03, «Your year on foot»).
- [x] **On a device (owner): Your year on foot**: the share sheet with two or three apps, the
  image in both themes, a page saved (archive 03, «Phase 12»). Done by the owner on 2 Nov 2026,
  before the tag.

- [x] **On a device (owner): the outings, the editor and the maps reviewed** (archive 04, «The outings,
  their editor and the city walks' maps, reviewed», 11 Nov 2026): the Outings page and an outing
  under way in both themes and at a large text size; the editor's legend, each signal felt; a
  city walk's map before a start and under way, a way's map; TalkBack on a card and on the legend.
  Done by the owner (confirmed on 21 Nov 2026).

- [x] **On a device (owner): Phase 15's proof, before the rest is built** (archive 05, Phase 15, «On a
  device (owner), the proof first»; archive 04, «Phase 15, the slice for the proof on the phone», 18 Nov
  2026). With the debug build of `feature/phase-15-measured-outing`: an outing with «Measure
  with GPS» started from the Outings page and from the launcher's shortcut; the screen off for
  ten minutes; pause and Resume from the notification; the app opened and closed meanwhile; a
  stop of five minutes; "Walk now" from the evening reminder with GPS on that plan; the
  permission as «Only this time»; the process ended mid-outing and the app opened again. Each
  outing's `GPS` row in the log says whether the type was added, and whether fixes came with
  the screen off, in batches or one by one.
  With the card built (archive 04, «Phase 15, what the reader sees, and the documents»), also: the
  card's line in each state (finding the satellites at the start, a tunnel or an arcade,
  location turned off and on from the quick settings, «GPS stopped» after the process is
  ended, with «Resume GPS» from the card and from the notification); «measured» under the
  distance and the pace beside a known one; the permission refused, then allowed from the
  card, and refused twice (the system's page); in both themes, at a large text size, with
  TalkBack. Done by the owner (confirmed on 21 Nov 2026).

- [x] **On a device (owner): Phase 15's measure** (archive 05, Phase 15, «On a device (owner), the
  measure»): a 30-minute and a 2-hour outing with GPS, the battery an hour, a known distance
  against the fused one; numbers in `docs/battery/`, then the editor's cost line, §9's rule 9
  and the CHANGELOG say the figure. Done by the owner (confirmed on 21 Nov 2026). Its
  numbers are left to the box «The figures of the two measures, written», below.

- [x] **On a device (owner): Phase 16's page** (archive 05, Phase 16; archive 04, «Phase 16, the outing's
  page», 18 Nov 2026): a walk with a hill and a tunnel or an arcade, then its page: the line
  where it was walked, the dashed stretch, the climb against a known figure, each kilometre's
  pace; the map pinched, dragged and brought back whole, a bead touched, the page scrolled
  with a finger that starts on the map; the GPX opened in a map app; the image shared to two
  apps; «With the routes» in a backup, imported on the other phone; «Delete this route» and
  «Delete all routes»; the page at a large text size, in both themes, on the open foldable,
  with TalkBack. On a phone with no barometer, if one is at hand: the climb said as rough.
  Done by the owner (confirmed on 21 Nov 2026). The GPX was also imported into Google My Maps, which
  drew it on the streets walked.

- [x] **On a device (owner): Phase 17's step that learns** (archive 05, Phase 17, and «Phase 17 built:
  the step that learns», 19 Nov 2026): after three or more outings with GPS at the usual pace,
  the line «Your step at this pace» on each finished page, and on the one that made it ready the
  line to the card; the proposal's figures against the wizard's own measure; «Use it», then a
  walk without GPS on a known distance reads closer than before; «Apply to past days too» and
  History; «Not now», the quiet row on the calibration page, the card opened again; «Go back»
  to the step measured, typed or estimated; the card in both themes, at a large text size and
  with TalkBack on the chart. Done by the owner (confirmed on 21 Nov 2026).

- [x] **On a device (owner): Phase 21.1's open outing** (archive 05, Phase 21, step 21.1, and «Phase
  21.1 built: the open outing», 20 Nov 2026). Done by the owner (confirmed on 21 Nov 2026).
  Step 21.1's own box «On a device (owner)» says it all; in short:
  - an open outing with GPS at a park, started from the Outings page and from the shortcut;
  - its card, «See the outing», the route growing on the page, Pause and Stop from the page;
  - the notification and its chip; both widgets and the tile;
  - one forgotten, with a ride of more than 15 minutes and one of less;
  - the doors to its page from the notification, «Still walking?», «GPS stopped», a widget and
    the tile;
  - one without GPS with two pauses; the editor's «None» in Italian;
  - an update over the old build: «Walk» offered once at the top of the list;
  - in both themes, at a large text size, with TalkBack.

- [x] **On a device (owner): Phase 21.2's marks on the way** (archive 05, Phase 21, step 21.2, and «Phase
  21.2 built: the marks on the way», 20 Nov 2026). Done by the owner (confirmed on 21 Nov 2026).
  Step 21.2's own box «On a device (owner)» says it all; in short:
  - an open outing with GPS: the pulse at each kilometre in a pocket with the screen off, and the
    voice in the headphones with that kilometre's pace;
  - one without GPS: the ten minutes, and a pause inside them;
  - the editor's group «Signals» for «None» (in Italian too), its «Try it» felt and heard;
  - the battery note of §9 unchanged: no wake beyond the signals' own.

- [x] **On a device (owner): Phase 21.3's shape on the card** (archive 05, Phase 21, step 21.3, and «Phase
  21.3 built: the shape on the card», 20 Nov 2026). Done by the owner (confirmed on 21 Nov 2026).
  Step 21.3's own box «On a device (owner)» says it all; in short:
  - an open outing with GPS at a park, halfway: the strip before the first fixes, then the route
    taking its place with a fade, growing as you walk; a touch on it opens the page;
  - one without GPS, with a pause: its strip, the pause a gap, the minutes growing to the right;
  - the day's share against Today's ring, and after a change of the day's goal;
  - a goal outing taken on with «Keep going»: «Goal reached, and 20 minutes more», the strip with
    the goal's line where the bar stood;
  - a long walk's card and page (scrolling smooth, the route drawn at once);
  - «The shape of the walk» on an outing's page, and none on an outing from before;
  - in both themes, at a large text size, on the open foldable, with TalkBack on the strip and the
    route.

- [x] **On a device (owner): Phase 23.1's doors** (archive 05, Phase 23, step 23.1, and «Phase 23.1 built:
  the doors that lead where they say», 21 Nov 2026). Done by the owner (confirmed on 21 Nov 2026).
  Step 23.1's own box «On a device (owner)» says it all; in short:
  - with the app left on Settings (or a Way), the tile, each widget and the counting
    notification open Today, and back from Today leaves the app;
  - a paused tile or card: Today, counting again;
  - while an outing counts, the same three open its page, and back lands on Today;
  - the weekly summary opens its week; goal reached and the evening reminder open Today;
  - a stage's notification opens its way, on the new stamp, with an outing's notification in the
    shade at the same time (each opens its own page);
  - from an outing on a city walk, its page's row and its card's small map open the walk;
  - «Walk through a city» lands on the cities;
  - a launcher shortcut's outing, then back out of the app, then Passo from Recents: no second
    outing starts, no page opens again;
  - an outing's row in Today's and History's lists wears its arrow; TalkBack says «See the
    outing» on it, and «See the walk» on the walk's row and map.

- [x] **On a device (owner): Phase 23.2's Your outings** (archive 05, Phase 23, step 23.2, and «Phase 23.2
  built: Your outings», 21 Nov 2026). Done by the owner (confirmed on 21 Nov 2026).
  Step 23.2's own box «On a device (owner)» says it all; in short:
  - the door under the plans, with its count and its latest, the latest's route as its picture;
  - the list after a few weeks of outings, scrolled fast: the routes drawn as their rows come, the
    months' headers, the page's sentence;
  - the filter both ways; from Your data's «Your routes» to the list on its filter, one route
    deleted from its outing's page, back: the row wears its mark, the count is one fewer;
  - «Ready to start» over the plans, «Outings to start» in Settings;
  - in both themes, at a large text size, on the open foldable, with TalkBack (a row read whole,
    the months as headings).

- [x] **The figures of the two measures, written** (archive 05, «The phone checks up to Phase 23
  done», 21 Nov 2026). The owner made both measures, Phase 15's and Phase 13's 30-minute interval outing;
  their numbers are not written yet, and no figure is written without them:
  - Phase 15's, in `docs/battery/`: the phone and whether it held the wake lock of §9.7, the
    battery an hour of the 30-minute and the 2-hour outing with GPS, the measured share, the
    receiver asleep at a stop and awake at the first step, the known distance against the
    fused one. Then the editor's cost line, §9's rule 9 and the CHANGELOG say the figure.
    Before any release.
  - Phase 13's, in `docs/battery/` beside the outings of 4 and 5 Oct: each change's delay
    read from the log, the battery an hour; then §9's rule 7 says it («About 1 to 3% of a
    battery an hour, to be measured»).
  Done by the owner (confirmed on 9 Dec 2026; archive 06, «The figures of the two measures,
  written»): about 1 to 2% of a battery an hour with GPS, on a Samsung Galaxy S24 Ultra, in
  `docs/battery/2026-12-09-outings-with-gps.md`, and said by the editor, §9's rules 9 and 7 and
  the CHANGELOG. What was not measured as a number (each delay, the share, the distances) is
  said there, and not written as a figure.

Read again on 2 Nov 2026, at archive 01 and 02: the boxes above are the ones the phases done had
left open, and the review's device check. Read again at 1.1.0's tag: the owner's checks of the
update, the outing let go, Your year on foot and the new ways' maps are done; §15 has no open
question.

Read again on 18 Nov 2026, at archive 04: nothing closed. Phase 15's and Phase 16's boxes wait
for a phone, and the entries they name are in archive 04 now.

Read again on 21 Nov 2026, at archive 05: every phone check of the phases built up to 23 is
done, and the reviews' with them (archive 05, «The phone checks up to Phase 23 done»); those
phases and the entries their boxes name are in archive 05 now. Open: Phase 7's Baseline
Profiles, and the figures of the two measures.

Read again on 9 Dec 2026, at archive 06, with 1.2.0 prepared: the figures of the two measures
are written and their box ticked (archive 06, «The figures of the two measures, written»); no
phase was done since archive 05, so none moves. Open: Phase 7's Baseline Profiles, R8 full mode
and startup check. The update from 1.1.0 to 1.2.0 needs no box of its own on a phone (owner, 9 Dec
2026): the data kept was seen in the debug builds through the work, and the database's road from
1.1.0's schema 6 to 1.2.0's 11 is tested (`UpgradeFromFirstReleaseTest`).

---

## 1. Tech stack

| Concern | Choice |
|---|---|
| Language | Kotlin (latest stable 2.x), with the Compose compiler Gradle plugin |
| Build | Gradle with Kotlin DSL; version catalog (`gradle/libs.versions.toml`); convention plugins in `build-logic/` |
| JDK | Toolchain 21, `jvmTarget` 21 |
| SDK levels | `minSdk 34`, `targetSdk 37`, `compileSdk 37` |
| UI | Jetpack Compose, Material 3 in Chiaro's design language (its generated schemes, dynamic color on request), edge-to-edge |
| Widget | Jetpack Glance (`glance-appwidget` + `glance-material3`), latest stable (1.2.x at the time of writing) |
| Architecture | MVVM with unidirectional data flow; coroutines and `Flow` |
| Dependency injection | Hilt (no `hilt-work`: the one worker, the automatic copy's, takes its graph from an entry point) |
| Persistence | Room for step data and tracker state; DataStore (Preferences) for settings and profile |
| Navigation | Navigation 3 if stable at setup time, otherwise Navigation Compose with type-safe routes |
| Charts | Custom Compose `Canvas` components in `core:designsystem` (no third-party chart library) |
| Time | `java.time` |
| Testing | JUnit 5 or JUnit 4, Turbine, Truth or AssertK, Robolectric (Room and receivers), Compose UI tests, Glance unit test utilities |
| Quality | Android Lint, ktlint (via Spotless) or detekt; Baseline Profiles in Phase 7 |
| CI | GitHub Actions: build, unit tests, lint, formatting, and a forbidden-permission check on the merged manifest. A release workflow on version tags builds the signed APK and publishes it to GitHub Releases |
| License | GPL-3.0. Every new dependency must have a GPL-3.0-compatible license (Apache-2.0, MIT, BSD are fine) |

Always pick the **latest stable** versions at setup time and record them in the version catalog. Avoid alpha versions unless a phase needs them.

---

## 2. Project structure

```
passo/
├── app/                    # Application, MainActivity, navigation, DI entry points
├── build-logic/            # Convention plugins (android-library, compose, hilt, room…)
├── core/
│   ├── model/              # Pure Kotlin data classes (no Android deps)
│   ├── domain/             # Pure Kotlin: StepAccountant, calculators, streaks/records, outings, backup format
│   ├── data/               # Room DB, DAOs, DataStore, repositories
│   ├── tracking/           # StepTrackingService, sensor source, receivers, notification
│   ├── designsystem/       # M3 theme, typography, shared components, charts, icons
│   └── testing/            # test-only: the accessibility checks and the page walk the UI tests share
├── feature/
│   ├── today/
│   ├── history/
│   ├── insights/           # records, streaks, totals
│   ├── settings/           # Settings, your data (export, import), the step calibration
│   ├── onboarding/
│   ├── sessions/           # the Outings page and the outing editor (Phase 10)
│   ├── ways/               # the Ways and the city walks (Phase 11)
│   ├── year/               # Your year on foot (Phase 12)
│   └── guide/              # the guide, in Chiaro's shape
├── widget/                 # Glance widget(s), receiver, update coordinator
├── docs/                   # ADRs, formulas, battery test notes
├── VISION.md
├── PLANNING.md
└── CLAUDE.md
```

Rules:

- `core:model` and `core:domain` are pure Kotlin/JVM modules. All business logic lives there and is unit-tested without Android.
- Feature modules depend on `core:*`, never on each other.
- `app` wires everything together.

---

## 3. Architecture overview

Reviewed at Phase 7 (25 Sep 2026) against the code: the Phase 1 diagram showed the tracking
path alone; the app now also has outings, in-process live state, pushed widget updates, goal
alarms, the tile, the export and import, and the calibration.

```mermaid
flowchart LR
    subgraph PHONE["Android"]
        SENSOR["Hardware step counter<br/>(non-wake-up, batched in the hub)"]
        BCAST["Boot, update, screen,<br/>shutdown, time broadcasts"]
        ABK["Android backup<br/>(allowlist, ADR 0007)"]
        SAF[/"Files, through the<br/>Storage Access Framework"/]
    end

    subgraph TRACKING[":core:tracking"]
        SVC["StepTrackingService<br/>(FGS type health)"]
        SURF["Counting notification<br/>StepsTileService · shortcuts"]
        GOALS["GoalNotifier<br/>(inexact alarms)"]
        PROBE["StepCounterProbe<br/>(calibration page only)"]
    end

    subgraph DOMAIN[":core:domain (pure Kotlin)"]
        ACC["StepAccountant → StepLedger<br/>SessionTracker"]
        READ["TodayOverview · PeriodOverview · Insights<br/>WalkDetector · TypicalDayCalculator"]
        POLICY["WidgetUpdatePolicy"]
        BK["BackupCodec · BackupMerge · CsvExport<br/>StepCalibration"]
    end

    subgraph DATA[":core:data"]
        REPO["Repositories (Flow)<br/>Tracking · Session · Settings · Backup"]
        DB[("Room: minutes, summaries,<br/>tracker state, outings, log")]
        DS[("DataStore: profile, settings")]
        LIVE["LiveSteps · LiveSession<br/>(in process, never stored)"]
    end

    UI["Compose screens (:feature:*)"]
    WIDGET["Glance widgets (:widget)"]

    SENSOR -->|"samples with timestamps"| SVC
    BCAST --> SVC
    SVC <--> ACC
    SVC -->|"one transaction per batch:<br/>minutes, summaries, state, outing"| REPO
    REPO <--> DB
    REPO <--> DS
    SVC -->|"stored + buffered"| LIVE
    SVC -->|"WidgetUpdates"| POLICY
    POLICY -->|"screen on only"| WIDGET
    SVC -->|"screen on, 5 s at most"| SURF
    SVC -->|"goal reached, on samples"| GOALS
    REPO --> READ
    LIVE --> READ
    READ --> UI
    READ --> WIDGET
    READ --> SURF
    UI -->|"profile, goal, settings:<br/>past days frozen first"| REPO
    UI -->|"outing commands (intents)"| SVC
    UI <-->|"export, import"| BK
    BK <--> REPO
    BK <--> SAF
    SENSOR -.->|"Start and Stop"| PROBE
    PROBE -.-> UI
    DB -.-> ABK
    DS -.-> ABK
```

**The write path, and its one writer.** Only the service writes steps. The sensor's samples go
through `StepAccountant` (deltas into minutes, §4.4) and `StepLedger` (the buffer and its write
triggers, §4.5); `SessionTracker` measures the outing under way from the same deltas. A batch
is written by `TrackingRepository.persist` in **one** Room transaction: the minutes, the
summaries of the days they touch, the tracker state, the log lines and the outing. The same
repository is the only way to change the profile or the goal, and the import's only way in: one
lock orders all of them, so a day is frozen before a new profile or goal can reach it (§5,
ADR 0003) and no batch lands inside an import.

**The read path is computed, not stored.** The screens, the widgets and the notification read
the repositories' `Flow`s and derive everything in `:core:domain`: today's sentence and pace
(`TodayOverview`), the periods (`PeriodOverview`), records and streaks (`Insights`), walks and
the usual day. Nothing of it runs in the background or is cached in a table (§5, §6).

**Live state stays in the process.** Between two writes the service publishes today's stored
plus buffered count (`LiveSteps`) and the outing as it stands (`LiveSession`). Today, the tile
and the widgets add it to what is stored (`withPending`, `byDayWithLive`), so every surface
shows the same count and it never goes back during a write. It is never persisted: the
database is the truth after any crash.

**Surfaces update only when someone can see them** (§7, §8, §9). The service tells the widgets
through `WidgetUpdates` (declared in `:core:data`, so the service never depends on `:widget`),
and `WidgetUpdatePolicy` decides now, later or not at all; with the screen off, only a change
of tracking state or of a setting repaints. The notification follows the screen; the tile reads
only between `onStartListening` and `onStopListening`. Goal reached rides on the samples; the
evening reminder and the weekly summary are one inexact alarm each (`GoalNotifier`), after a
catch-up with the sensor (`TrackerLink`).

**Control has two doors.** Pause and resume go through `TrackingControl` (Settings' switch,
Today's card, a paused widget's or tile's tap): a pause stops the service, which writes its
buffer as it goes; a resume forgets the baseline, then starts the service from the activity,
where a foreground service may start (a widget's tap opens the app to do it). An outing's
start, pause, resume, stop and "keep going" are intents to the running service
(`SessionControl`), from the screens, the notification's actions, the launcher's shortcuts and
the evening reminder's "Walk now".

**Data in and out, by the reader or by Android** (Phase 7, ADR 0011; ADR 0007). The reader's
export writes the whole history as JSON, or a table as CSV, to a file the system's picker
chose; the import reads one back and merges it (`BackupMerge`: every minute at its larger
count, never deleting). Android's backup copies the database and the settings file, nothing
else, to the cloud only encrypted; a tracker state from another installation is dropped (`adoptTrackerState`). Passo itself
has no network access either way.

**The automatic copy** (26 Dec 2026, ADR 0017). `AutoBackup` (`:core:tracking`) turns it on and off
and runs it, asked by Settings and by its daily job; `AutoBackupRepository` (`:core:data`) writes
the reader's backup, without the routes, through `BackupFolder` (the Storage Access Framework) when
its fingerprint changed; which copies stay and when a failure is told are pure (`CopyRotation`,
`CopyAlerts`, `:core:domain`). Its state is `AutoBackupStore`'s, in no backup.

**The calibration reads the counter directly** (`StepCounterProbe`), only while its page is on
screen: the counter is cumulative, so its values at Start and Stop measure the walk whatever
happened in between, independently of the service.

`:app` wires the graph (Hilt), holds the activity and the navigation (Navigation 3: the three
tabs, Settings, the Outings page and editor, the calibration), and starts the service when the
app is opened.

---

## 4. Step tracking engine (core design)

This is the riskiest part of the app. Build it first, test it in the field, and don't build UI on top of it until it is proven.

### 4.1 Why a foreground service

- `TYPE_STEP_COUNTER` is **cumulative since boot** and **resets to 0 at every boot**.
  - Steps taken while the app isn't running are still counted by the hardware. They're only lost if the device reboots before the app reads them.
- Since Android 9, `ACTION_SHUTDOWN` is delivered **only to receivers registered at runtime**, so a live process is needed to save the last value before power-off.
- Since Android 9, apps in the background don't receive sensor events. A worker waking up periodically can't reliably read the sensor.
- A foreground service of type `health` is the documented mechanism for continuous fitness tracking.
  - Prerequisites: the `FOREGROUND_SERVICE_HEALTH` permission in the manifest, and the runtime permission `ACTIVITY_RECOGNITION`.
  - The service can be started from `BOOT_COMPLETED`. `BOOT_COMPLETED` and `MY_PACKAGE_REPLACED` are exemptions from the background-start restriction, and `health` is not among the types Android 15 forbids from a `BOOT_COMPLETED` receiver (`dataSync`, `camera`, `mediaPlayback`, `phoneCall`, `mediaProjection`, `microphone`). `ACTIVITY_RECOGNITION` is not a while-in-use permission, so it does not block a start from the background either. Established from the documentation in Phase 1 (§15).

### 4.2 Service lifecycle

| Trigger | Action |
|---|---|
| App opened (activity in foreground) | Start the service if it isn't running and permissions are granted |
| `BOOT_COMPLETED` (manifest receiver) | Start the service |
| `MY_PACKAGE_REPLACED` (manifest receiver) | Start the service after an app update |
| Service `onStartCommand` | `startForeground(FOREGROUND_SERVICE_TYPE_HEALTH)` and register the sensor listener; return `START_STICKY` |
| `ACTION_SHUTDOWN`, `QUICKBOOT_POWEROFF` (runtime receiver) | `goAsync()`, then `sensorManager.flush()`, wait for `onFlushCompleted` (at most about 1.5 s), then persist synchronously |
| `ACTION_SCREEN_ON`, `ACTION_USER_PRESENT` (runtime) | Re-register with low latency, flush, refresh notification and widget |
| `ACTION_SCREEN_OFF` (runtime) | Persist the buffer, then re-register with high latency |
| `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED` (runtime) | Persist the buffer, recompute today's local date, refresh the surfaces |
| User toggles "Pause tracking" | Persist, unregister, `stopSelf()` |

If the user or the OEM stops the service, no data is lost as long as the device doesn't reboot in the meantime, because the counter is cumulative. The UI and widget then show a "Tracking paused" state with tap-to-resume. The limitation is that a force-stopped app doesn't receive `BOOT_COMPLETED` until the user opens it again; this is documented in the FAQ.

### 4.3 Sensor registration strategy

| Screen state | Sensor | `samplingPeriodUs` | `maxReportLatencyUs` |
|---|---|---|---|
| Off | Non-wake-up `TYPE_STEP_COUNTER` | `SENSOR_DELAY_NORMAL` | High, `SCREEN_OFF_LATENCY` (default 10 min) |
| On | Same sensor | `SENSOR_DELAY_NORMAL` | Low, `SCREEN_ON_LATENCY` (default 0 to 2 s) |

- A non-wake-up sensor never wakes the application processor. Events wait in the hardware FIFO and are delivered the next time the processor is awake.
- If the FIFO overflows, intermediate events are dropped, but the **total stays correct** because the counter is cumulative. Only minute-level attribution gets coarser.
- **Non-wake-up, decided from the platform documentation** (`docs/adr/0002-sensor-reporting.md`): the wake-up variant would only bound the loss on an *abrupt* power loss, and would pay for it with a wakeup per report window, every day. A device that has only a wake-up step counter still gets it.
- `sensor.fifoMaxEventCount`, `fifoReservedEventCount`, vendor, name and wake-up mode are written to the diagnostics log at every service start, with whether the phone has a wake-up counter (and its FIFO) and which step detectors it has (read, never registered).
- Some phones have no FIFO at all (`fifoMax=0`, the owner's Samsung, Oct 2026): with the screen off the counter's events are dropped while the processor sleeps, and its latest value arrives in a clump when the phone next wakes. The total stays exact; the attribution of §4.4 lays the clump over the minutes it took.

### 4.4 Accounting algorithm (`StepAccountant`, pure Kotlin)

Input for each sensor event: `counterValue` (total since boot), `eventElapsedNanos` (the event timestamp), plus an injected `SystemSnapshot(bootCount, elapsedRealtimeNanos, wallClockMillis, zoneId)`.
`bootCount` comes from `Settings.Global.BOOT_COUNT`.

```
state = TrackerState(bootCount, lastCounterValue, lastSampleElapsedNanos, lastSampleWallMillis)   // persisted in Room

delta = when {
    state == null                       -> 0                   // first run ever: baseline, don't count steps from before install
    snapshot.bootCount != state.bootCount -> counterValue      // new boot session: counter restarted from 0
    counterValue < state.lastCounterValue -> counterValue      // sensor/HAL reset without reboot
    else                                -> counterValue - state.lastCounterValue
}

eventWall = snapshot.wallClockMillis - (snapshot.elapsedRealtimeNanos - eventElapsedNanos) / 1e6
if (eventWall is in the future or before the lower bound) eventWall = snapshot.wallClockMillis   // guard against buggy timestamps

lowerBound = if (same boot session) state.lastSampleWallMillis else bootWallMillis

// Attribute delta to minute buckets, by the milliseconds each minute holds of the stretch walked:
//  - the stretch ends at eventWall and lasts delta / DEFAULT_CADENCE (≈110 spm), never before
//    lowerBound; a delta faster than that is spread evenly over [lowerBound, eventWall]
//  - one rule for every gap: a lone step lands in its own minute; a clump handed over at once
//    (a sensor with no FIFO, whose events are dropped while the processor sleeps) is laid over
//    the minutes it was walked in, never 170 steps in one minute and 25 in the next
//  (until Oct 2026: a gap ≤ 2 min put everything in the eventWall minute, §15)
// Sanity: if delta > MAX_CADENCE (250 spm) × gapMinutes + 50 → cap, log a diagnostics anomaly

newState = state.copy(bootCount, lastCounterValue = counterValue, lastSampleWallMillis = eventWall)
```

Output: a list of `(epochMinute, localEpochDay, steps)` increments, plus the new state.
All wall-clock and time-zone logic is injected, so the algorithm can be fully unit-tested.

### 4.5 Persistence rules

- Keep an in-memory buffer of minute increments in the service.
- Flush the buffer to Room in **one transaction** that also updates `TrackerState` and today's `DailySummary`. Flush when any of these happens:
  - a minute boundary is crossed while events are flowing
  - the screen turns off
  - shutdown
  - `onDestroy`
  - 100 or more buffered steps
  - Once per drain: a write asked for and still under way carries the samples recorded meanwhile, so a FIFO handed over in one burst asks for one write, not one per sample (2 Nov 2026, §15).
- Invariant: the steps stored in Room plus the stored `lastCounterValue` are always consistent.
  - If the process dies with an unflushed buffer, the next sample recomputes the delta from the stored `lastCounterValue`. Nothing is double-counted and nothing is lost; only the minute attribution may shift.

### 4.6 Edge cases (all need unit tests)

| Case | Expected behavior |
|---|---|
| First install mid-day | Baseline at the current value. Today starts from 0 and the UI explains this once. |
| Nightly shutdown | The shutdown flush saves the last value. After boot, the first sample has a new `bootCount`, so `delta = counterValue`. |
| Abrupt power loss or crash | Steps since the last delivered batch are lost (bounded by the latency window). Documented. |
| Walking across midnight | Event timestamps split the steps between days. The gap rule splits long gaps proportionally. |
| Time-zone change | Buckets are stored in UTC `epochMinute` together with the `localEpochDay` computed at write time. Days already recorded are never re-bucketed. |
| Manual clock change | Same as a time-zone change. Timestamps come from elapsed realtime, so they are monotonic. |
| Sensor jumps (buggy HAL) | Capped by `MAX_CADENCE` and logged. |
| A counter with no FIFO, handing steps over in clumps | Each clump laid back over the time it took at 110 spm, minute by minute: no false minute of running, the total exact. |
| `ACTIVITY_RECOGNITION` revoked | The service stops. The UI, notification and widget show "Permission needed". |
| No step counter sensor | The APK from GitHub installs on any device, so a blocking explanation screen is **required**. `uses-feature required=true` stays in the manifest for a future Play listing, where it filters these devices. |
| A flush the sensor never answers | Forgotten when its wait gives up (1.5 s), so the next one asks the hardware again; two asked at once share one answer (`SharedFlush`). |
| Counter float precision | Values are `Float`; convert with `toLong()`. Exact up to 2^24 steps per boot session, which is far beyond realistic use. |

---

## 5. Data model

### Room

```kotlin
@Entity(tableName = "tracker_state")          // single row, id = 0
data class TrackerStateEntity(
    @PrimaryKey val id: Int = 0,
    val bootCount: Int,
    val lastCounterValue: Long,
    val lastSampleElapsedNanos: Long,           // monotonic: gaps are measured on this clock (§15)
    val lastSampleWallMillis: Long,
    val updatedAtMillis: Long,
)

@Entity(tableName = "minute_steps", indices = [Index("localEpochDay")])
data class MinuteStepsEntity(
    @PrimaryKey val epochMinute: Long,         // UTC minute
    val localEpochDay: Long,                    // local date at write time
    val steps: Int,
)

@Entity(tableName = "daily_summary")
data class DailySummaryEntity(
    @PrimaryKey val localEpochDay: Long,
    val steps: Int,
    val distanceMeters: Double,
    val activeKcal: Double,
    val activeMinutes: Int,
    val briskMinutes: Int,
    val goalSteps: Int,                         // goal in effect that day
    val finalized: Boolean,                     // true after the day is over
)

@Entity(tableName = "diagnostics_event")      // ring buffer, ~500 rows
data class DiagnosticsEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wallMillis: Long,
    val type: String,                           // BOOT, SHUTDOWN_FLUSH, ANOMALY, SERVICE_START…
    val detail: String,
)
```

- Size estimate: about 300 minute rows per day, roughly 110k rows per year, a few MB. Keep minute data indefinitely; it's needed for hourly charts and recalculation.
- Today's `DailySummary` is recomputed from today's minute rows at every flush.
- Past days are **frozen**, so changing the profile doesn't silently rewrite history. Settings offers **"Apply profile to past data"**, which recomputes every summary from the minute rows.
- Use Room auto-migrations with exported schemas (`room.schemaLocation`) committed to the repo.
- **Schema v4 (Phase 11):** `way_journey`, a way the reader started (the way, its start day and instant, its state `ACTIVE` / `FINISHED` / `LEFT`, the day it ended, how far its stages were told). No distance: what was walked is the days' own estimates from the start, read with them (`docs/adr/0014-ways.md`).
- **Schema v5 (Phase 11, part two):** `session.walk` (the city walk an outing walks, by name; null for every other outing) and `session.walkFromMeters` (where along the walk it began). A walk's journey is a `way_journey` row like a way's; its progress is its outings', read with them (`docs/adr/0015-city-walks.md`).
- **No tables for walks or the typical day.** Both are computed on read from `minute_steps` (§6.1, §6.2). Add a cache table only if profiling shows a need.
- **Schema v2 (Phase 10), an auto-migration adding two tables and touching nothing else:**
  - `session_plan`: the reader's outings (name or null, goal kind and value, intensity, milestones as a bit set, vibrate, position, last started).
  - v3: `voice` (`OFF`, `HEADPHONES`, `ALWAYS`) on both, default `OFF` (the voice, ADR 0010).
  - `session`: each outing walked, with its goal copied at the start (frozen like a day), its state (`ACTIVE`, `PAUSED`, `FINISHED`) and end reason, its totals (steps, time in motion, time at its pace, estimated distance and energy), its last step and last measured moment, the milestones already told. The one under way is written in the step batch's transaction (§4.5).

### DataStore (Preferences)

- Profile: height, weight, sex (optional), step length mode (auto, manual, calibrated or learned), walking step length, running step length, and the learnt step in use (`profile_learned_step`, Phase 17: its points of cadence and length, the usual cadence, the metres and outings it came from, the latest outing it holds, the mode it replaced, whether its running part is in use), written as one line of text (`LearnedStepText`); the backup's `ProfileDto` carries it as `learnedStep`.
- The learnt step last proposed and put away (`step_curve_put_away`, Phase 17): the phone's state, never in the backup's file, what a new proposal must move 2% from.
- Goal, units, first day of week, theme, dynamic color, notification opt-ins, reminder time and threshold, tracking enabled.
- The last day whose goal was seen reached (not a setting: the record that keeps "goal reached" once a day).
- Walk detection enabled (default on), minimum walk duration (5, 10 or 15 min; default 10), typical-day line shown (default on), Today's "Start an outing" button shown (default on).
- Whether the outing presets were written once (so deleting them is final), and the last finished outing whose card Today has put away.

---

## 6. Derived metrics (`core:domain`)

All constants live in one file (`MetricsConstants.kt`) with comments that cite their sources. All defaults are to be validated.

- **Default walking step length:** `height × 0.415` (`× 0.413` when the profile says female). If height is unknown, 0.70 m.
- **Running step length:** default `walking × 1.3`, user-editable. It applies to minutes with a cadence of at least `RUNNING_CADENCE` (140 spm).
- **The step learnt** (Phase 17, `StepLengthLearner`): once accepted, `stepLength(cadence)` reads its curve where it has a part for the gait (walking below 140, running from it; a straight line between its points, flat beyond them), and the lengths above elsewhere.
- **Distance:** the sum over minutes of `steps × stepLength(cadence)`.
- **Active calories (net):** the sum over minutes of `distanceKm × weightKg × k(cadence)`.
  - `k_walk ≈ 0.5 kcal/kg/km`, rising slightly for brisk cadences: flat up to 100 spm, then linearly to 0.6 just below 140 spm (Phase 2, §15).
  - `k_run ≈ 1.0 kcal/kg/km`.
  - Default weight if not set: 70 kg.
  - Net means basal metabolism is not included. The UI calls this "active calories".
  - Alternative considered: MET-based tables by speed. Rejected because it is less robust for sparse minutes.
- **Active minutes:** count of minutes with at least `ACTIVE_MINUTE_THRESHOLD` (40) steps.
- **Brisk minutes:** count of minutes with at least 100 steps.
- **Average cadence:** steps in active minutes divided by the number of active minutes.
- **Streak:** consecutive finalized days with `steps ≥ goalSteps`, plus today if its goal is already met.
- **Records:** best day, ISO or locale week, month, and longest streak.

### 6.1 Walk detection (`WalkDetector`, pure Kotlin)

Input: the minute buckets of one local day, plus the settings. Output: a list of `Walk(start, end, steps, distanceM, activeKcal, avgCadence, type)`.

```
1. Mark each minute as "moving" if steps ≥ WALK_MINUTE_THRESHOLD (60).
2. Merge moving minutes into runs, bridging gaps of up to WALK_MAX_GAP_MINUTES (2) non-moving
   minutes (traffic lights, doors). Steps inside a bridged gap belong to the walk.
3. Discard runs shorter than the minimum duration setting (default 10 min).
4. For each remaining run compute the metrics with the same calculators as §6.
5. type = RUN if avgCadence ≥ RUNNING_CADENCE, else WALK.
   (Optional refinement: MIXED if both walking and running minutes exceed 30% of the walk.)
```

- A walk crossing midnight is split at midnight, like every other daily metric.
- Constants live in `MetricsConstants.kt` next to the others.
- Cost: one linear pass over at most 1,440 rows, only when the day detail or Today screen is visible. No background work.
- Accuracy depends on minute attribution (§4.4). With a working FIFO it's minute-accurate; after a FIFO overflow or a service restart, walk boundaries may be off by a few minutes. This is acceptable and documented.

### 6.2 Typical day curve (`TypicalDayCalculator`, pure Kotlin)

- Take the same weekday over the last `TYPICAL_DAY_WEEKS` (4) weeks, skipping days with fewer than 500 steps (phone left at home, tracking paused).
- For each day, build the cumulative curve in 15-minute slots (96 points).
- The typical curve is the mean of those curves, slot by slot. It is shown only if at least 2 valid days exist.
- "Ahead or behind" = today's cumulative value minus the typical value at the current slot. It is shown as a short label, for example "+1,240 vs usual".
- Computed when the Today screen opens and then once every 15 minutes while it stays visible. It never runs in the background.

---

## 7. Widgets (Glance)

Two widgets since Phase 4 (owner's request), in Chiaro's dress so a Passo card and a Chiaro card on one home screen read as one family: «At a glance» / «A colpo d'occhio» (`GlanceWidget`: today's ring where Chiaro's weather glyph was) and «In words» / «In parole» (`WordsWidget`: the day in type, with two small marks). The names were swapped on 14 Nov 2026 and swapped back on 15 Nov 2026 (owner, §15): in the whole family «At a glance» is the card with a picture and «In words» the card in type alone, and the code's names say the same again. «At a glance» is first in the manifest and opens at 4×1; a new card wears the app's green. Decisions and reasons: `docs/adr/0005-widgets.md`.

### Configuration

- `SizeMode.Exact`: every form is read off the size the launcher really granted.
- **One size spec for both cards** (`WidgetProviderTest`): default placement 4×1 (`targetCellWidth` 4, `targetCellHeight` 1, where Chiaro's pair opens), minimum one cell (`minResizeWidth`/`minResizeHeight` 40 dp), `resizeMode="horizontal|vertical"`, and **no maximum**: Launcher3 turns a dp maximum into cells on every grid profile and keeps the smallest, so no value means "four cells" everywhere (ADR 0005). Each layout has a form for any grant instead.
- `updatePeriodMillis = 0`; `configure` is the per-widget settings screen, `reconfigurable|configuration_optional`.
- Reference grants the layout tests measure against (Chiaro's): one row ≈ 85 dp tall, two cells ≈ 159 dp, three ≈ 250, four ≈ 340; two rows ≈ 189 dp.

| «At a glance» (`GlanceWidget`) form | When | Content |
|---|---|---|
| DOT | narrower than 120 dp | The ring with the count inside (compact where the language shortens thousands) |
| NARROW | one row | Ring, count, «of 10,000 steps» |
| WIDE | one row with a sentence column (4 cells) | The same, and the day's sentence at the far edge; or mirrored, the ring on the right |
| TALL | two rows and up | Ring in the top corner; count, sentence and goal from the bottom. At every form and size the ring is the family's circle, the dial of Tempo's «At a glance» at the same size (§15, 4 Nov 2026, «at every size») |
| PANEL | two rows and up, three cells or wider | The row on top, its ring the family's circle, larger without the sentence as the tall card's (the sentence under the count where the ring leaves it no room at the far edge), and under it today's steps by hour (24 bars built from boxes, current hour highlighted) or, as the reader chooses, the last 7 days against the goal (7 bars, today highlighted, a line at today's goal; §15, 2 Nov 2026) |

| «In words» (`WordsWidget`) form | When | Content |
|---|---|---|
| LINE | one row, one or two cells | «Steps today», the count, the share of the goal where it costs the number nothing |
| ROW | one row, three cells and up | The count on the leading side; the sentence, the goal and the distance and calories at the far edge |
| STACK | two rows and up | The eyebrow on top; the count large, the sentence and the facts at the bottom; «the day in figures» with height to spare |
| PANEL | two rows and up, four cells | The count beside the words, on one baseline; the day in figures under both |

### Rendering

- Colours are resolved at render time against the ground the card really has (Chiaro's ink rule, `widgetInk`), never left to the launcher's day/night resolution: white inks on one of Chiaro's six card colours, the dress's own inks on light or dark, and below 50% solidity the wallpaper's hint decides. Material 3 dynamic color when the reader turned wallpaper colours on in the app.
- **A finish over the ground** (owner, 30 Nov 2026; ADR 0005, decision 16): flat by default, or Glow, Glass or Aurora, per widget and on any background, computed from the card's colour so that every ink keeps 4.6:1 (`widgetGround`, `WidgetFinishTest`) and painted as a bitmap at the card's own pixels, with grain, where one update's grounds fit in 3 MB (`GroundPainter`, `groundScale`; 22 Dec 2026), the glass's thread at full size along the launcher's corner, carried as its two ends and a stretched sliver of its run. A finish is one picture at every opacity, computed for the inks of the ground at full solidity; a card at no opacity has none. The ring's notch cuts its gap through to the ground.
- **The ring is a bitmap** painted at the size shown, capped at 416 px a side (at most 0.7 MB, about 50 KB in a row), one per card: far under the Android 17 RemoteViews bitmap cap. Vector levels were rejected (5% steps for the arc and the notch). The bars are boxes.
- Previews: a static `previewLayout` of the default card, and generated previews on Android 15+ (`providePreview`), published once per app version.
- Tapping a card opens the Today screen. A paused card opens the app asking it to resume (the service is started from the activity). A card without the permission or stopped by the system opens the app, which fixes or restarts it.

### Update strategy (battery-aware)

- Push-based from `StepTrackingService` through `WidgetUpdates` (interface in `:core:data`, `WidgetUpdateCoordinator` in `:widget`), decided by `WidgetUpdatePolicy` (pure, `:core:domain`). There is **no periodic polling**.
  - Screen on or user present: flush the sensor, then update immediately.
  - While the screen is on: update at most every 60 s, and only if the steps changed (a trailing timer, cancelled at screen-off).
  - Day rollover (detected by the screen-on ticker), goal reached: update immediately.
  - Settings or profile changed, tracking started or stopped, an outing started, paused or ended: update immediately, with the screen off too (one repaint, and a stopped service cannot repaint at the next screen-on).
- While an outing is under way, both cards say it in the sentence's place («Brisk walk: 12 of 20 min»), as the tile's line does (Phase 10).
  - Screen off: no updates.
  - A choice in a card's settings: saved and repainted at once, by the process and not by the screen (`SettingsWork`), and the card once more as the settings close (ADR 0005, decision 17).
- The widget reads the repository plus the service's in-process buffer (`LiveSteps`), exactly as Today does, so it shows persisted truth and the steps not written yet.

---

## 8. Notifications and Quick Settings tile

- **Channel `tracking`** (low importance, silent, `setOnlyAlertOnce`): the ongoing foreground service notification.
  - Content: collapsed, today's steps; expanded, the way to the goal (or when it was reached), the share of the goal with the active minutes, the estimated distance and calories, and a progress bar to the goal.
  - Updated only while the screen is on, at most every 5 s. Both forms are built in the same update; today's minutes are read again only after a write.
  - How it shows (in full, minimized, off) is the reader's, on the system's channel page: Settings reads it and opens that page (§15).
- **During an outing** (Phase 10) the `tracking` notification is the outing's: its name, its sentence, «12 of 20 min», the pace against the outing's, the steps and the estimates, Pause/Resume and Stop. Android 16+: `ProgressStyle` with the milestones as points, promoted to a Live Update (`POST_PROMOTED_NOTIFICATIONS`); below, `BigTextStyle` and a progress bar. Updated as the day's form is (screen on, every 5 s at most), plus once at each milestone.
- **Channel `sessions`** (default importance, no sound, no vibration of its own): an outing's goal reached, with "Keep going" for 15 minutes; an outing ended by a long stillness, with "Resume" for as long. The milestones on the way are Passo's own vibration patterns, played only while this channel is on.
- **Channel `goals`** (default importance, opt-in): goal reached once per day, the evening reminder (with "Walk now": an outing for the rest of the day), the weekly summary.
  - Goal reached rides on the service's samples. The reminder is an inexact `setAndAllowWhileIdle` with a wakeup, the summary an inexact `RTC` alarm without one; both armed again at every start of the process, every change of what they depend on, every clock or zone change, and every firing. No exact alarm permission (Phase 6, §15).
  - Each alerts when posted (no "only alert once": under a fixed id it silenced today's while yesterday's was still shown). Goal reached and the reminder go by themselves at the end of their day (`setTimeoutAfter`); the reminder also when its "Walk now" is touched or the goal is reached. No reminder during an outing, and no reminder alarm armed while the goals' notifications cannot show (armed again when they can: the app's return, the system's block-state broadcasts) (2 Nov 2026, §15).
- **Channel `ways`** (default importance, Phase 11): a stage reached on the way under way, and its end. Told by the days being written (`WayNotifier`), never by a timer; touching it opens that way's page, on its journey, where the new stamp is (Phase 23; until then, the Ways page).
- **Every touch names the page it opens** (Phase 23, `AppDoors`; ADR 0008 decision 8, amended): the launch intent alone brings the `singleTask` task back on whichever page it was left. The counting notification, the tile, the widgets, goal reached and the evening reminder open Today; while they show an outing, its page, over Today; the weekly summary its week in History; a stage its way, over Today. Each door has its own request code (`DoorRequest`), and an intent handed back from Recents is not a touch.
- If `POST_NOTIFICATIONS` is denied, the foreground service still runs; its notification only shows in the system's task manager. Explain this in onboarding; don't block on it.
- **QS tile (`TileService`):** reads today's steps from `onStartListening()` to `onStopListening()`, following the live count meanwhile. It costs nothing when the panel is closed.

---

## 9. Battery rules (non-negotiable)

1. No accelerometer. No continuous `TYPE_STEP_DETECTOR` unless measurements prove it's cheap.
2. No wakelocks held by the app, except inside `goAsync()` for the shutdown flush, and the one of §9.7: an outing with signals on a phone whose step counter cannot wake it.
3. No exact alarms, no `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, no periodic workers for tracking. The one periodic job is the automatic copy's (`docs/adr/0017-automatic-copy.md`): once a day, only while the phone charges, queued only while the reader has it on.
4. Nothing runs on a timer while the screen is off. All screen-on tickers are coroutines tied to the screen state.
5. Database writes are batched (§4.5).
6. Each phase that touches the service ends with a battery check:
   - `adb shell dumpsys batterystats --charged <pkg>`
   - `adb shell dumpsys sensorservice` (confirm batching is active)
   - Doze simulation: `adb shell dumpsys deviceidle force-idle`
   - Battery Historian for the longer field tests
7. **The one exception (Phase 10, `docs/adr/0009-sessions.md`):** while an outing the reader started is counting, the wake-up step counter (if the phone has one besides the usual one) reports within 30 s, and 2 s in the 40 s before a change of an interval outing (Phase 13, `docs/adr/0013-interval-walks.md`), so its signals reach a phone in a pocket on time: about two brief wakes a minute while walking, a few more in each of an interval outing's last 40 s before a change, none while still, no wake lock or timer of the app's own. Paused, over or with no outing, the registration is the usual one. An outing ends by itself (goal, 15 min still, 1 h paused, 4 h), noticed at a step or a screen-on, never by a timer.
   *Amended 4 Oct 2026 (owner, after the first interval walk; `docs/adr/0013-interval-walks.md`):* on a phone with **no** wake-up step counter, an outing that tells its signals (vibration or voice, and the outings' channel on) holds a partial wake lock while it counts, so the counter's steps arrive as they are taken and every signal with them; the screen stays off; let go at a pause, the end or the service's, bounded at 4 h 10 min; logged when taken and let go. No timer: the signals still ride on the steps. An outing with no signal, a paused one, and every phone with a wake-up counter never hold it. About 1 to 3% of a battery an hour, an estimate, not measured on its own: on the owner's phone (a Samsung Galaxy S24 Ultra, the phone of 4 and 5 Oct, owner, 9 Dec 2026: its step counter has no wake-up variant, so its outings hold this wake lock) outings with signals and GPS together, the wake lock included, came to 1 to 2% of a battery an hour, the signals told over music in the headphones, and no wake-lock problem was seen (owner, 9 Dec 2026; `docs/battery/2026-12-09-outings-with-gps.md`). No signal's delay was read from the log.
   *Amended 2 Nov 2026 (owner, after a review):* that wake lock is also let go once the outing has been still for 15 minutes (`SignalWake.letGoAt`), when it is over and has nothing left to tell on time; it is closed at the next step or look, as on every phone. A forgotten outing had kept the processor awake until the screen came on, up to the 4 h 10 min bound. The moment is kept by a timer in the service, the one timer that runs with the screen off, and only while the wake lock already keeps the processor awake: it shortens a wake and never makes one.
8. OEM task killers: onboarding shows a battery tip, with a button to the app's own settings page, only when `Build.MANUFACTURER` is on a known list (`OemTips`). Samsung is not on it (§15).

9. **The second exception (Phase 15, `docs/adr/0016-location.md` decisions 5, 10 and 14):** the satellite receiver, for an outing the reader started with «Measure with GPS» on. On while it counts and the reader walks (a fix a second; with the screen off the fixes are held up to 60 s and asked for by each step batch, in the wake that batch already made); asleep 2 minutes after the last step, awake at the next (`GpsDuty`); off at a pause and at the end; for at most 15 minutes after an end that can be taken back, steered the same way, and off when the card is put away. Never for the day's count, never with no outing, never by a timer or a geofence; every part rides on a step batch, a batch of fixes, a touch or the screen. Its cost, measured on the owner's phone (a Samsung Galaxy S24 Ultra; outings of 30 minutes, 1 hour and 2 hours, with signals): **about 1 to 2% of a battery an hour** (owner, 9 Dec 2026; `docs/battery/2026-12-09-outings-with-gps.md`). The outing editor says it under the switch.
   *Rule 7, amended with it (18 Nov 2026):* its wake lock is also held by an outing with GPS, with signals or without, on a phone with no wake-up step counter: there the steps steer the receiver, and nothing else could bring the step that wakes it. Its bound is ten minutes past the outing's own cap, which «Keep going» moves, no longer 4 h 10 min from when it is taken.

---

## 10. Permissions and manifest

| Permission / element | Type | Why |
|---|---|---|
| `ACTIVITY_RECOGNITION` | Runtime | Read the step counter; prerequisite for the `health` foreground service |
| `POST_NOTIFICATIONS` | Runtime | Show the tracking and goal notifications (optional) |
| `FOREGROUND_SERVICE` | Normal | Foreground service |
| `FOREGROUND_SERVICE_HEALTH` | Normal | Foreground service of type `health` |
| `RECEIVE_BOOT_COMPLETED` | Normal | Restart tracking after boot |
| `VIBRATE` | Normal | An outing's signals, in their own patterns (Phase 10) |
| `POST_PROMOTED_NOTIFICATIONS` | Normal | The outing under way as a Live Update on Android 16+ (Phase 10) |
| `<queries>` for `TTS_SERVICE` | Manifest | Lets Android 11+ show Passo the text-to-speech engine, for the outings' voice (ADR 0010). Not a permission |
| `WAKE_LOCK` | Normal | An outing's signals on a phone whose step counter cannot wake it: the processor kept awake while the outing counts (§9.7, ADR 0013). Also brought by WorkManager, held by the job while a widget card is drawn |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Runtime | An outing the reader started with «Measure with GPS» on: the satellites, read from its start to its pause or end (Phase 15, ADR 0016). Asked together, in context, the first time such an outing starts; approximate alone measures no walk, and the outing then counts from the steps |
| `FOREGROUND_SERVICE_LOCATION` | Normal | The service's second type, `location`, added while such an outing counts and dropped at its pause or end |
| `<uses-feature android:name="android.hardware.location.gps" android:required="false"/>` | Feature | So that a phone with no receiver is not filtered out on a future listing: there the switch is absent |
| `ACCESS_NETWORK_STATE` | Normal | Brought by WorkManager, which Glance runs its widget sessions on (Phase 4) and the automatic copy its daily job (ADR 0017), with no network asked for: it lets nothing leave the phone without `INTERNET`. Passo's own code does not use it |
| `android:allowBackup="true"` + `dataExtractionRules` | Manifest | Android's backup and device transfer carry the step history, the profile and the settings, an allowlist (`docs/adr/0007-backup.md`). No permission: Android sends the copy, not Passo |
| `<uses-feature android:name="android.hardware.sensor.stepcounter" android:required="true"/>` | Feature | Documents the requirement; filters devices on a future Play listing. It does not block APK installs, so the app also checks the sensor at runtime |

**Forbidden, by name:** `INTERNET`, `ACCESS_BACKGROUND_LOCATION`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`, `HIGH_SAMPLING_RATE_SENSORS`, `BODY_SENSORS`.

**An allowlist** (since Phase 15, 18 Nov 2026; `docs/adr/0016-location.md` decision 2). A CI task checks each variant's merged manifest and fails unless it requests exactly the permissions above, written in `build-logic` (`AllowedPermissions`): one more fails the build, a forbidden one by name, and so does one on the list that nothing requests any longer. Letting location in made the gate stricter than the list of forbidden names it was. A library that adds a permission must be removed or patched with `tools:node="remove"`. Beside the table, the list holds the one permission AndroidX declares for the app itself, named after the application id (`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).

---

## 11. Delivery phases

Each phase ends with a merged PR, green CI and its acceptance criteria met.
Phases 1 and 4 need **field testing on a physical device**; an emulator is not enough for sensors or batching.

The phases done, with their acceptance and their boxes as they stood, are frozen in the archive:
0 to 8, 10, 11, 13 and 14 in [`docs/planning/01-phases-0-14.md`](docs/planning/01-phases-0-14.md),
12 in [`docs/planning/03-towards-1.1.0.md`](docs/planning/03-towards-1.1.0.md), 15, 16, 17, 21 and
23 in [`docs/planning/05-phases-15-17-21-23.md`](docs/planning/05-phases-15-17-21-23.md); the boxes
they left open are in «Open» above. Here stay the phases not done yet.

### Phase 9 — Google Play (optional, later)

Kept open, not planned yet. Notes to avoid closing the door:

- [ ] Enroll in Play App Signing **with the existing release key** (upload your own key during enrollment), so builds from GitHub and from Play share the same signature and users can move between them without reinstalling
- [ ] Build an AAB in addition to the APK
- [ ] Privacy policy (e.g. on GitHub Pages): no data collected or shared
- [ ] Play Console:
  - foreground service permission declaration (`health` use case, with a demo video)
  - health apps declaration, if required
  - Data safety form
  - content rating
- [ ] Store listing in Italian and English, with screenshots and a feature graphic
- [ ] Internal test track, then closed testing (check the current tester requirements for personal developer accounts), then production

### Phases 15 to 20 — Location, for an outing that asks for it

Asked for and approved by the owner on 18 Nov 2026 (archive 04, «Location, for an outing that asks for
it»). The decisions, with their reasons and the platform's rules, are in
`docs/adr/0016-location.md`: **read it whole before any of these phases**; the sections below
say what to build and in what order, not why.

In one paragraph: location is a measuring tape, never a tracker. It is read only inside an
outing the reader started with «Measure with GPS» on; the day's count, the widgets and every
screen are untouched for a reader who never turns it on. `INTERNET` and
`ACCESS_BACKGROUND_LOCATION` stay forbidden. The steps and the fixes are fused (the steps say
when the reader moves, the fixes how far); routes live in a database of their own that Android's
cloud backup never carries; the day's distance stays the steps'.

| Phase | Name | Brings | Needs |
|---|---|---|---|
| 15 | The measured outing («Uscita misurata») | Permissions and the gate, the receiver, the fusion, the storage, the switch, the numbers | nothing before it |
| 16 | The outing's page | The route drawn, splits, climb, GPX and image, Your data | 15 |
| 17 | The step that learns («Il passo che impara») | The step length by cadence, from the outings with GPS | 15 |
| 18 | City walks measured with GPS («Passeggiate misurate») | A city walk's distance measured on the reader's own streets, and their real route kept; the walk stays imaginary | 15, 16 |
| 19 | Dropped (owner, 19 Nov 2026) | Was «On the spot: the ways»; the first Phase 18, «On the spot: the cities», went with it | |
| 20 | Dropped (owner, 22 Nov 2026) | Was «Your usual round» | |

**Done**, and checked on a phone (21 Nov 2026): 15, 16 and 17, with 21 and 23 beside them, in
archive 05 (21 and 23 are not location phases, but were planned beside these). Left: 18, to be
weighed first (State, above). Phase 22, the walk already begun, is later, when the owner asks.
«The bar» below holds for 22 as for these.

**One phase, one session.** Each section is written to be enough for a session that has read
CLAUDE.md, ADR 0016 and that section: it names the files to read first, the steps in order, the
acceptance, the edge cases (each a test) and what only the owner's phone can check. A session
starts in plan mode on its section, builds on a branch, and ends by ticking its boxes here,
writing its entry at the end of §15's log (what was built, what was decided on the way, what was
checked) and opening its device box in «Open». A decision that departs from ADR 0016 is written
there as an amendment, with its date and reason, before the code that needs it.

**Releases.** Phases 15 and 16 are released together or not at all (ADR 0016, consequences);
17 and 18 may each follow in a release of their own; 18, being small, may go out with 17. 21
and 23 may go out with 15 to 17, or in a release of their own before 18.

**The bar** (owner, 18 Nov 2026: "precise work, premium quality as this app is; no compromises,
no shortcuts, complete and feasible features, premium in the code and in the design and
UI/UX"). It holds for every step below and is part of each phase's acceptance:

- *Code.* The logic is pure Kotlin in `:core:domain`, written with its tests: every row of a
  phase's edge-case table is a test that says so in its name. The service stays the one writer;
  a page's ViewModel is a `stateIn(WhileSubscribed)` and collects nothing in `init`. Constants
  carry their reason and, where there is one, their source. No `!!`, no `TODO`, no stub, no
  switch or row for something not built yet, no new dependency. `spotlessCheck`, `test`,
  `:app:lintDebug` and the permission check are green before the phase is called done.
- *Design.* Passo's own language (`docs/adr/0004-design-language.md`): one sentence before any
  number, every number with the line that says what it means, colour, type and shape as roles,
  icons from `PassoIcons`, maps and charts in Canvas, every animation a fade under reduced
  motion. Every state is designed, not only the happy one: nothing yet, waiting for the
  satellites, refused, turned off on the phone, under way, lost and found again, done. The
  screenshots of each new or changed screen are looked at in both themes and both dresses
  before the phase ends, and the README's are regenerated where one changed.
- *Reach.* `assertAccessible()` on every state drawn, `walkPage()` at twice the text size and on
  an open foldable, `pageGutter()` on each side, a sentence for TalkBack for every map and
  chart, the vibrations felt before they are chosen (the editor's "Try them").
- *Words.* Every string a resource in English and Italian, plurals where a count appears.
  «Measured» / «misurati» only for a distance at least nine tenths from fixes (ADR 0016
  decision 6); an estimate still says it is one. A refusal is told once, with what it costs and
  the way back, and never asked again by itself. Nothing that describes the Ways names a faith
  (CLAUDE.md, «The Ways' words»). The sister apps are never named in code or strings.
- *The record.* CHANGELOG's `[Unreleased]`, the guide's chapter, VISION and this file kept true
  in the same change; a README screenshot where the phase brings something worth showing.

### Phase 18 — City walks measured with GPS («Passeggiate misurate»)

A city walk stays imaginary: the city on its map, its places told by the distance the reader
walks wherever they are. With «Measure with GPS» on, that distance is measured instead of
estimated, and the outing keeps the reader's real route, as every outing with GPS does: one walk
gives the story and the measure, where today the reader must choose one of the two (owner,
19 Nov 2026; ADR 0016 decision 13, amended). It replaces «On the spot: the cities», dropped with
Phase 19 the same day (archive 05, «The places on the spot dropped, the city walk measured»).

**Read first:** ADR 0016 (decisions 2, 5 and 13, with their amendments),
`docs/adr/0015-city-walks.md`; here Phase 15 (the switch, the one door, `GpsReadiness`) and
Phase 16 (the outing's page). In the code: `WalkScreen.kt`, `WaysViewModel.kt`,
`SessionControl.kt` (`startWalk`), `StepTrackingService.startWalk`, `SessionPlans.startWalk`,
`OutingStarter.kt`, `GpsStart.kt`, `GpsSwitchNote`, `PlanEditorScreen.kt` (the switch and its
note, to reuse, not to copy), `SessionTracker.kt` (`placesPassed`), `WalkPlaces.kt`, `WalkDays`,
`SessionCard.kt`, `OutingScreen.kt`.

- [ ] **The switch** (`:feature:ways`, `WalkScreen`). «Measure with GPS» beside Start on a
  walk's page, the outing editor's own switch and note (`GpsSwitchNote`: what it gives and
  costs, when Android asks, what holds after a refusal): off by default, one choice for every
  city walk, remembered (`walkGps` in DataStore, beside `walkVoice`; in the JSON backup with the
  other settings, an added field). Shown only where GPS can be used on this phone (Phase 15's
  readiness). One line says what changes: the city stays on its map, the distance is measured
  on the reader's own streets, and their route is kept as an outing's.
- [ ] **The start, through the one door** (`OutingStarter`, `:app`). A walk with the switch on
  starts through the door every outing with GPS goes through, never a second way to ask: asked
  in context the first time, a refusal remembered, approximate alone answered as for a plan,
  location off on the phone said with the way to the system's switch; in each of those the walk
  starts on the steps and its card says so once. `SessionControl.startWalk`,
  `StepTrackingService.startWalk` and `SessionPlans.startWalk` gain `gps`; the service's
  `location` type and `GpsDuty` then do for a walk what they do for any outing.
  - **The walk's page and its card.** On a walk's page, the card of the walk under way has no
    `onGps` today (`WalkScreen` draws it, with the `SessionCardActions` that `WayScreen` builds).
    That is harmless while a walk is never
    measured. Once it is, the GPS line's way out («Resume GPS», the permission, location's
    switch) must work there as it does on Today. `onOpen` comes with Phase 21.1 (the doors'
    review, archive 05, «The open outing's plan reviewed»).
- [ ] **The walk measured.** Nothing new to measure: in an outing with GPS the outing's
  distance is the fused one (ADR 0016 decision 5), and `placesPassed`, `WalkPlaces` and
  `WalkDays` read that distance, so the places are told by the measured kilometres and the walk
  goes on from where it stands, measured or not. Proven by tests, not assumed. The walk's page
  and its map stay the walk's (the city, the place ahead, and the reader's point on the walk
  set by the distance walked, as from home, the measured distance now; never their real
  position: owner, 19 Nov 2026, the sentence made plain); the
  outing's card shows «measured», the pace and the receiver's line as any outing with GPS does;
  the outing's page is Phase 16's (the reader's real route, on their own city's map where Passo
  carries it, on plain ground elsewhere), with one line naming the walk it moved on («From the
  Duomo to the Navigli: 3.2 km of it, measured on your streets»).
- [ ] **The words.** The Ways' sentence «No location, only your steps» stays true of every way
  and of a city walk with the switch off; where a page says it of a city walk, it says what
  holds with the switch on. «Measured» only as Phase 15 allows (nine tenths from fixes). Never
  the reader's real position on the city's map, nor a word that places them in the city: the
  city is imaginary, the measure is real. A reader who is in that very city with the switch on
  sees their point move by the distance, not by the street they take: following the streets
  was «On the spot», dropped; their real route is on the outing's page.
- [ ] **Tests.** The tracker's (a walk replayed with fixes: each place at its measured
  distance; no fix at all: the steps, as today; a walk measured and then continued from home,
  and the reverse, adding up), the start through the door (each answer), `WalkScreen`'s UI
  tests with the switch in each state, Italian on a small phone, the backup's round trip with
  `walkGps`.
- [ ] Strings in English and Italian; CHANGELOG; the guide («City walks», «With GPS»); README:
  the city walks' line if it changes.
- [ ] On a device (owner): a city walk with the switch on, walked in the reader's own streets:
  the places told as the measured kilometres pass, the outing's page with the real route
  afterwards, the walk going on from there the next day with the switch off.

**Acceptance:** a city walk with GPS on tells its places by the measured distance and leaves an
outing with the reader's real route; with the switch off nothing changes; the city's map shows
the reader's point on the walk by the distance walked, never their real position.

**Edge cases** (`SessionTrackerTest`, the door's tests, `WalkScreenTest`):

| Case | Expected behavior |
|---|---|
| The permission refused, or approximate alone | The walk starts on the steps, said once on its card, as any outing with GPS |
| Location off on the phone | The same, with the way to the system's switch |
| No fix in the whole walk | The places told by the steps; the outing's page says the satellites never answered |
| A walk measured, continued from home the next day | Goes on from the place reached; the places ahead told by the steps |
| The measured share under nine tenths | Not called measured; the places told by the fused distance as it is |
| The walk's last place reached | Its goal, as today; the receiver follows Phase 15's rules for an end that can be taken back |

### Phase 19 — Dropped («On the spot: the ways»)

Dropped by the owner on 19 Nov 2026, with the first Phase 18 (archive 05, «The places on the
spot dropped, the city walk measured»): a way walked from home goes on by the day's steps, which
Phase 17 makes truer, and a way walked in person is not built. The number stays, so that the
documents that cite the phases keep their names. The text of both dropped phases is
in `git show b842547:PLANNING.md`.

### Phase 20 — Dropped («Your usual round»)

Dropped by the owner on 22 Nov 2026, once built (archive 06, «Phase 20 dropped»): a walk repeated,
known and compared with its usual, cost the app and its code far more than it gave a step
counter. Its number stays, as 19's does. The text of the phase is in `git show 1aca37f:PLANNING.md`.

### Phase 22 — The walk already begun («La camminata già iniziata»), later

Asked by the owner on 20 Nov 2026 as a phase of its own, not to be built with Phase 21: "later,
in a phase apart". It is not planned in detail. The session that takes it up starts in plan mode
on this sketch, with the owner.

The known apps credit the walking done before the start (Apple's reminder, Samsung's walk
recorded from the tenth minute). Passo would do it without detecting anything live:
- **At a start**, the minutes just before are read. If they say the reader was already walking
  (a walk as `WalkDetector` finds one, still under way), the start offers «Count from 10:04,
  when you began» beside «From now».
- **The minutes before** come from `minute_steps`. Their time in motion is the minutes', not
  the steps' gaps. Their distance and energy are priced as the day prices them.
- **With GPS,** the route begins at the start. The minutes before have no fixes, and the page
  says so.
- **Nothing runs to find it:** it is read at the start, from what is stored. §9 is untouched.

To settle when it is taken up:
- every outing, or the open one only;
- with a goal, whether the minutes before count towards it;
- how many minutes make a walk already begun;
- the start's form: a second button, or a line on the card after the start («Walking since
  10:04? Count those minutes»);
- a walk with a pause in it.

---

## 12. Testing strategy

- **Unit (JVM):** `StepAccountant`, calculators, streaks and records, formatting. Use a fake clock and system snapshot. This is where most of the test effort goes.
- **Robolectric:** Room DAOs and transactions, receivers, the notification builder.
- **Compose UI tests:** onboarding, Today, Settings (with its data rows), the step calibration, History, Insights, the Outings page and its editor. Each state they draw also passes `assertAccessible()` (`:core:testing`), and each screen is walked at twice the text size on a 360dp phone and on an open foldable (Phase 7, `docs/adr/0012-foldables-and-accessibility.md`).
- **Contrast:** `ContrastTest`, every text ink on every ground, both dresses and themes, at 4.5:1.
- **Glance:** unit tests for the layout chosen at each size.
- **Manual device protocol** (`docs/testing/device-protocol.md`):
  - reboot
  - full shutdown overnight
  - Doze
  - time-zone change
  - revoking the permission
  - stopping the app from the system's task manager
  - app update
  - low battery
- **Battery:** the §9 checks at the end of Phases 1, 4 and 6, with the numbers logged in `docs/battery/`.

---

## 13. Working with Claude Code

### `CLAUDE.md` (create in Phase 0; keep it short)

Include:

- A one-paragraph project summary and links to `VISION.md` and `PLANNING.md`.
- Commands:
  - `./gradlew assembleDebug`
  - `./gradlew test`
  - `./gradlew lint`
  - `./gradlew spotlessApply`
  - the forbidden-permission check task
- The module map and dependency rules (§2).
- **Invariants:**
  - Never add `INTERNET`, location or other forbidden permissions (§10).
  - Business logic goes in `core:domain`, with unit tests.
  - Never poll or run timers while the screen is off.
  - Don't change the tracking engine without updating the tests for the §4.6 edge cases.
  - All user-facing strings go in resources, in both English and Italian.
  - No new third-party dependency without approval; its license must be GPL-3.0-compatible. Charts are custom Compose `Canvas` code, never a chart library.
- Code style: Kotlin official style, no `!!`, `Flow` over `LiveData`, immutable UI state.

### Workflow

1. One phase at a time. Start each session in **plan mode**, pointing to the phase section: *"Read PLANNING.md §11 Phase 1 and §4, propose a plan."*
2. Use one branch and PR per coherent chunk (e.g. `phase-1/accountant`, `phase-1/service`). Keep PRs small.
3. Write tests first for `core:domain` logic, and ask Claude Code to run them before finishing.
4. After each merge, tick the checkboxes in this file and record decisions as ADRs in `docs/adr/`.
5. Field-test the device-dependent phases yourself; paste the diagnostics logs back to Claude Code when something is off.

---

## 14. Risks and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| OEM task killers stop the service | Steps lost if a reboot happens while the service is stopped | Onboarding guidance; paused state in the widget and UI; the counter is cumulative, so no loss without a reboot |
| Buggy sensor timestamps on some devices | Wrong minute or day attribution | Timestamp validation and fallback to the arrival time; diagnostics log |
| Small or zero FIFO on low-end devices | Coarser minute attribution | Totals stay correct; the gap distribution heuristic |
| Lost or leaked release signing key | Users can't update without uninstalling (and losing data); a future Play listing can't reuse the key | Keystore created in Phase 0, kept outside the repo with an offline backup, stored only in GitHub Actions secrets |
| Play policy review of the `health` foreground service (only if Phase 9 happens) | Delay of a Play release | Continuous step tracking is the documented use case; prepare the declaration and video early |
| Users dislike the persistent notification | Uninstalls | Low-importance, useful content (live steps); explain why in onboarding; the user can minimize the channel |
| Abrupt power loss | Steps since the last batch are lost | Bounded by the latency window (10 min with the screen off), and only for steps the processor has not been awake for since; the wake-up variant was weighed and rejected (`docs/adr/0002-sensor-reporting.md`) |
| The wake-up step counter during an outing costs more than planned, or a phone lacks it | Battery, or late signals | Only while an outing counts, two wakes a minute at most while walking, ending by itself; without the sensor the page says signals can be late. To measure on a device (§9) |
| Android 17 RemoteViews bitmap cap | Widget crash | One ring bitmap per card, capped at 416 px a side (0.7 MB); the bars are boxes; test on API 37 |

---

## 15. Decisions log and open questions

### Decided

The decisions up to 1 Nov 2026, from Phase 0 on, are in
[`docs/planning/02-decisions-to-1-nov-2026.md`](docs/planning/02-decisions-to-1-nov-2026.md),
those of 2 Nov 2026 (the review, Your year on foot, 1.1.0 prepared) in
[`docs/planning/03-towards-1.1.0.md`](docs/planning/03-towards-1.1.0.md), those from 1.1.0's
tag to 18 Nov 2026 (the family's circle and icon, the reviews of the pages, location: ADR 0016,
Phases 15 and 16 as built) in
[`docs/planning/04-decisions-2-to-18-nov-2026.md`](docs/planning/04-decisions-2-to-18-nov-2026.md),
those from Phase 16 built to 21 Nov 2026 (Phase 17, the open outing and the doors planned
and built, the phone checks up to Phase 23), with Phases 15, 16, 17, 21 and 23 themselves, in
[`docs/planning/05-phases-15-17-21-23.md`](docs/planning/05-phases-15-17-21-23.md), and those
from 21 Nov to 9 Dec 2026 (Phase 20 dropped, the widgets' finish, the figures of the two
measures, 1.2.0 prepared) in
[`docs/planning/06-towards-1.2.0.md`](docs/planning/06-towards-1.2.0.md), all frozen (the
index, [`docs/planning/README.md`](docs/planning/README.md), lists each by its title).

This log starts after 1.2.0's preparation (9 Dec 2026); its entries are written below.

- **9 Dec 2026.** **1.2.0 released** (owner, 9 Dec 2026: "tagga tu i repo"). `v1.2.0` tagged on
  `main` at the merge of PR #82; `release.yml` green in every step, and the published APK checked:
  its `.sha256` matches, `versionCode` 10200 and `versionName` 1.2.0, signed by the release key
  (`CN=callbackdev`, the fingerprint in the README), no `INTERNET` permission, location the only
  one added; the release's page is `CHANGELOG.md`'s section, every link absolute. Two answers of
  the owner's the same day: **the S24 Ultra of the GPS measure is the phone of 4 and 5 Oct**,
  with no wake-up step counter, so the 1 to 2% an hour includes §9.7's wake lock
  (`docs/battery/2026-12-09-outings-with-gps.md` and §9's rule 7 say it); and **the update from
  1.1.0 to 1.2.0 needs no box on a phone**: the data kept was seen in the debug builds through
  the work, and the database's road from schema 6 to 11 is tested
  (`UpgradeFromFirstReleaseTest`). The box archive 06 had opened for it is gone from «Open».

- **10 Dec 2026.** **CI runs that fail and pass on a re-run** (owner, 10 Dec 2026: "in questi 5 repo
  capita ogni tanto che la CI generi questo errore ma che se riavvio tutto termina con successo […]
  vorrei risolverlo una volta per tutte"; the five are the family's, this is Passo's part). The logs
  read: the two runs re-run and then green (18 Nov, 1 Dec 2026) and two left red (2 and 19 Nov) all
  failed on a download from Maven Central, answered 429 or not answered: two on the Android image
  Robolectric fetches by itself, two on a jar of Robolectric's that Gradle resolves
  (`nativeruntime-dist-compat`), which Gradle's own cache and the mirror cover. Since CI resolves
  through Google's mirror (1 Dec 2026) it has not happened again, in ten days. Robolectric downloads
  the Android image its tests run on while they run, into `~/.m2`, outside Gradle's cache, so every
  run fetched it again. The workflows now keep that folder between runs (`actions/cache`): the copy
  is named after the images it holds, so a new one is written only when the tests asked for an image
  that was missing, and only after tests that passed; a branch reads its own or `main`'s;
  `release.yml` only reads. Without a copy the images are downloaded as before, through the mirror:
  the cache removes nearly every download, the mirror stays underneath. Left as it is:
  `RouteRepositoryTest`'s five-second wait on real threads, never seen to fail. Nothing was compiled
  on the owner's machine, at his word ("non eseguire compilazioni qui […] le proviamo direttamente
  su CI"): the proof is the pull request's run, where the copy must be written, and read back by the
  run after it. The pull request's run (10 Dec 2026) is green and wrote no copy: nothing the tests
  are built from had changed, so every test task came from Gradle's build cache and no image was
  asked for. The first copy is written by the first run whose tests really run. The whole round,
  written and then restored by the next run, was seen the same day on Tetto's pull request, which
  has the same steps.

- **10 Dec 2026.** **The build environment at the day's level** (owner, 10 Dec 2026). The owner
  asked for the five repos of the family "allineati a gradle, file di progetto, sdk e altro
  consigliati da Google alla data attuale", and gave the go to the levels proposed ("Ok, parti con
  questo piano e targetSdk 37 per tutti i repo"; Passo compiles for and targets 37 already). What
  moves: Gradle 9.8.0 to **9.8.2** (the wrapper's jar is that release's, its SHA-256 the one Gradle
  publishes), AGP 9.4.1 to **9.5.3**, Kotlin 2.4.20 to **2.4.21**, KSP 2.3.12 to **2.3.15**, the
  Compose BOM 2026.09.00 to **2026.12.00** (Compose 1.13.1, Material 3 1.5.0), lifecycle 2.11.1,
  Navigation 3 1.2.2, DataStore 1.3.0, Hilt 2.61, kotlinx.serialization 1.13.0, Robolectric 4.18.1,
  Spotless 8.12.0; **compileSdk 37 to 37.2**, Android 17's second minor platform and the newest
  stable one: Compose 1.13 asks for 37.1 at least (the pull request's first run stopped on it, at
  `checkDebugAarMetadata`), and 37.2 is the level AGP 9.5.3 itself names. The target stays 37: a
  target has no minor. Every number was read that day from Google's Maven, Maven Central and
  Gradle's own list. Left where it is, on purpose: **Kotlin 2.5.0** (2 Dec 2026): its own table of
  tested versions stops at AGP 9.4.1 and Gradle 9.8.1, and neither KSP nor Hilt names it yet; it is
  for its first patch. **Gradle 9.9.4**, the newest: AGP 9.5 asks for 9.6.0 and AGP 9.6 will ask for
  9.8.2, which is where this stops. **WorkManager** stays at the version proven on the phone under
  the widgets. **Room 3** is a new package and a migration of its own, not a version. Hilt 2.61
  turns two validations on by default (duplicate keys of a map multibinding, `@AssistedInject`): a
  compile error if the code had one, and the run found none. Nothing was compiled on the owner's
  machine, at his word for this session ("lasciamo che compili sempre la CI"): the pull request's
  run is the proof of the build, the tests and lint. It is not the proof of the app: a new R8 and
  three months of Compose are in the APK, and no run starts it. The README's pictures were drawn on a runner from `main` and from this branch and compared byte for byte: 32 of 32 the same before and after. (`widgets.png` differs from the committed one on both sides alike: a runner's drawing against the machine's that made it, not this work; none is committed again.) Hence the box in «Open».

- **11 Dec 2026.** **After the new build environment: the code checked, and WorkManager 2.12.0**
  (owner, 11 Dec 2026: "un controllo se è necessario intervenire sul codice dopo l'upgrade
  dell'ambiente di sviluppo. Verifica se ci sono upgrade, o altro consigliate da fare"; then, to the
  list: "Ok parti come consigliato da te"). Nothing was compiled on the owner's machine: every
  figure here is a run on a throwaway branch, deleted after. **Nothing had to be fixed**: the code
  compiles with no error, the 1,618 tests pass, lint has no error, and Gradle with
  `--warning-mode all` names no deprecated feature. What the check measured:
  - **the compiler's warnings**: 45 before the new environment, 46 after. Of the 46, 31 are
    `createComposeRule`, which Compose deprecates for its twin in `junit4.v2`; 2 are new, the
    `Slider` overload Material 3 1.5 deprecates (`ValueStepper`, a card's opacity); 3 are lines
    Kotlin sees as needless; the rest are platform fields the tests read on purpose. Passo has
    none of the other things Material 3 1.5 deprecates (no `ListItem`, no bottom sheet, no swipe
    to dismiss);
  - **lint**: 20 warnings and a hint. Five strings nobody reads, five Italian plurals with no
    `many`, five newer versions (Gradle's, WorkManager's and Kotlin's for its three plugins);
  - **the libraries**: every one in the catalog is the newest stable of the day, read from
    Google's Maven and Maven Central, but the four left on purpose on 10 Dec. Kotlin 2.5.0 is
    still at its `.0`, Gradle 9.9.4 and Room 3 stay where that entry left them, for its reasons;
  - **the tests on newer Android images** (they run on Android 15's, `sdk=35`, and the app
    targets 37): on Android 16's and 17's the twelve tests of the outing's notification fail,
    and on Android 17's one more, the widget's short count in Italian. Neither is a fault of the
    app's; both are the third step of this work, and are written in its entry.

  The list the owner agreed to, in order, a pull request each: WorkManager 2.12.0; the cleaning
  that changes nothing on a screen (the three warnings, the two sliders, the strings nobody
  reads, the tests' rules v2); the tests on Android 17's image.

  **WorkManager 2.10.5 to 2.12.0**, the first. It changes one thing the 10 Dec entry had left: the
  pin was the version proven under Glance on the owner's phone (ADR 0005, decision 11), and 2.12.0
  is not proven there yet. Tried alone before it entered: the permissions' gate (the merged
  manifest asks for exactly the allowlist, so 2.12.0 brings no permission and drops none), the
  tests, lint and the minified APK all green; the APK is 17 KB lighter (7,838,464 bytes against
  7,855,400 for `main`'s run). Passo's own code names WorkManager nowhere: Glance runs its
  sessions on it, so what could change is how a card is drawn and redrawn, which no run sees.
  Hence the box in «Open», beside the one of 10 Dec.

- **11 Dec 2026.** **The cleaning after the new build environment** (owner, 11 Dec 2026, the second
  of the list above). One rule kept it narrow: **only what changes nothing of what the reader sees
  or does**.
  - **The tests' Compose rule, v2.** Compose deprecates `createComposeRule` for its twin in
    `androidx.compose.ui.test.junit4.v2`, which runs the composition on a
    `StandardTestDispatcher`: a coroutine is queued, not started at once, as in `runTest`.
    Thirty-one test files change one line, the import. The risk was a test that leaned, unsaid,
    on a coroutine started at once: measured on a throwaway run before this, **all 1,618 tests
    green at the first go**, none touched, and the README's 32 pictures drawn on the new rule
    **the same, pixel for pixel**, as those drawn on the old one by the same runner.
  - **The two sliders** (`ValueStepper`, a card's opacity) move to the form with a `SliderState`,
    with the body the deprecated function had inside it, read in Material 3 1.5.0's source: the
    state remembered on the range and the steps, the value told to it at every composition. The
    thumb still stands where the caller says, not where the finger left it.
  - **The three lines Kotlin sees as needless**: a safe call on a shape already known not to be
    null (`SessionCard`), `activity != null` asked twice (`PassoRoot`: the first answer is in
    `unasked`), and a `Unit` as the body of the loop that empties the calibration's channel
    (`CalibrationViewModel`), now a block that says why it is empty. None changes what the code
    does.
  - **Five strings nobody reads**, in English and Italian, each searched by name in the whole
    repo first: `today_ring_description_estimates`, `year_months_bar`, `year_way_line`,
    `outing_numbers` (its name lives on as a test tag, not as a string), `outing_at_pace`.

  - **Five Italian plurals given their `many`** (lint's `MissingQuantity`: the outing's shape, in
    minutes and pauses), the same words as their `other`, as the file's other plurals have it.
    Italian uses that form from a million on, and without it Android falls back to `other`: the
    same words either way.

  **Left as it is, and why.** The fields the tests read on purpose (a scheduled alarm's `type`
  and `addResolveInfoForIntent` in Robolectric's shadows, and its `ShadowSensor`, which 4.18
  deprecates with no other way yet to build the sensor) and the one in the app,
  `KEY_FEATURE_NETWORK_SYNTHESIS`, set to refuse the speech engine's network voice. Lint's
  `UseKtx`, `ModifierParameter` and the hint on the shortcuts: style, not a fault. Lint's two
  `LocalContextResourcesRead` in `YearPages` are worth a look of their own, with the page in
  front: not here, where nothing a reader sees may change.

  **The compiler's warnings after this step** are read from the pull request's run, not
  computed: of the 46, the 31 of the rule, the 2 sliders and the 3 lines should be gone.

- **11 Dec 2026.** **The tests on Android 17's image** (owner, 11 Dec 2026, the third of the list
  above; of the Italian count he keeps what the phone's own rules say). Robolectric's tests ran
  on Android 15's image (`sdk=35`) while the app targets 37 and the owner's phone has Android 17:
  they now run on Android 17's (`sdk=37` in the fifteen `robolectric.properties`). Tried first on
  throwaway runs, image by image: on Android 16's twelve tests failed, on Android 17's thirteen.
  None was a fault of the app's.
  - **The outing's notification has two builds, and the tests saw one.** From Android 16
    `SessionNotifications.ongoing` gives the system's own bar (its segments, a point at each
    signal, the walker riding it) and puts its lines in the notification's text, where a style
    takes the place of a big text; up to Android 15, a big text over the plain bar. The tests
    read the big text, so on Android 15's image they never ran the build a phone of today shows:
    the twelve failures. `SessionNotificationsTest` now runs on both images (`sdk = [35, 37]`),
    reads the lines where each build puts them, and a new test says what each build is: on
    Android 17's the bar filled to 600 of 1,000 at 12 minutes of 20, its one point at the half
    (500), the walker's icon and no big text; on Android 15's the plain bar's maximum and the
    lines in the big text. Twenty-seven tests, each on the two images. Nothing in the app
    changed: both builds did what their tests now say.
  - **The widget's short count in Italian.** «7855» on Android 15's and 16's images, «7,9K» on
    Android 17's. It is not Passo's doing: the one-cell card asks the phone for the language's
    own short form (`CompactDecimalFormat`), and the rule changed. Read in CLDR's own files
    (`common/main/it.xml`): the short pattern for a thousand is «0» up to release 47 and «0K» in
    release 48, which Android 17 carries. The owner keeps it: the locale's own rule, not an
    abbreviation invented here, and the same card says «7.9K» in English already. The test names
    both answers, each on its image, and `compactCount`'s comment says the same. Drawn by
    `WidgetGalleryTest` on both images, «7,9K» fits the ring as «7855» did; on a phone it is a
    box in «Open».
  - **The README's 32 pictures drawn again**, by a runner, on Android 17's image. The text sits
    a little taller: between 2% and 11% of a picture's pixels change, nothing is cut and nothing
    moves that a reader would name (each one looked at). `widgets.png` is drawn again with the
    rest, which changes the entry of 10 Dec («none is committed again»): all 32 now come from
    one image and one machine.
  - **A touch leaves its ripple.** On Android 17's image a `performClick` leaves the platform's
    ripple half faded in the picture taken after it, and not the same at every run: the «Start
    this way» button of `way-start.png` came out a lighter blue. That picture is now opened by
    the button's semantics action, which presses nothing (`CLAUDE.md` has the rule). Two runs on
    Android 17's image after it, compared picture by picture: 32 of 32 the same.

  **The run**, with no cache, on this branch with the cleaning under it: formatting, 1,647 tests
  and none failed (1,618 before: the notification's twenty-seven and the Italian count, each on a
  second image). **The compiler's warnings are 10, from 46**: the ten the cleaning's entry left
  on purpose (the alarm's `type` four times, `addResolveInfoForIntent` three, `ShadowSensor` and
  its `newInstance`, `KEY_FEATURE_NETWORK_SYNTHESIS`), and no other.

- **11 Dec 2026.** **Lint's three hints of style, done after all** (owner, 11 Dec 2026, asked what
  of the things left he would do now: "Si aggiungile"). It changes «Left as it is» in the
  cleaning's entry above, which had kept them out. Three lines, none of which a reader sees:
  - `YearPages` reads the outings' names from `LocalResources.current`, as every other composable
    of the repo does, and no longer from `LocalContext.current.resources`. The entry above wanted
    a look with the page in front: read in the code, there was no stale word to find, because
    the same function calls `stringResource` and is composed again at every change of
    configuration anyway. It is the repo's one way of reading resources, kept.
  - `StepCurveChart`'s `modifier` is its first optional parameter (Compose's own rule); its one
    caller names every argument.
  - `ShareImage` makes its bitmap with core-ktx's `createBitmap`, whose default is the same
    `ARGB_8888`.

  Tried on a throwaway run first: formatting, the 1,647 tests, and **lint at 5 warnings and a
  hint, from 20 and a hint** before the three pull requests of the day. What is left is left on
  purpose: the newer versions (Kotlin 2.5.0 for its three plugins, Gradle 9.9.4), read again that
  day and where the 10 Dec entry left them, for its reasons (Kotlin still at its `.0`, KSP and
  Hilt unchanged, AGP 9.5.3 still the newest); `Typos` on «spostato via via che il castello
  cresceva», which is Italian as it is written; and the hint to tell the launcher when a
  shortcut is used, a small feature and not a cleaning, of little use with four fixed shortcuts.
- **22 Dec 2026.** **The widgets' grounds without bands** (owner, 22 Dec 2026).

  **The request.** On the owner's phone the Glass finish showed bands ("mi sembra che la sfumatura
  non sia omogenea ma si vedano delle bande"), seen first on Saldo's card; the code is the family's,
  and he asked for the correction here too.

  **Two causes, both in the shared code.** Glass had four stops joined by straight runs, the second
  paler than the ones around it: a greyish stripe a third of the way down. And every ground was
  painted at a quarter of the card's pixels with the platform's dither, whose pattern came out as
  rows once enlarged.

  **Built** (ADR 0005, decision 16, «No bands»): one curve for Glass, a smooth fall for the washes
  of Glow and Aurora, the ground at the card's own pixels with grain. Changes the painting decided
  on 30 Nov 2026 (archive 06, «Decided»). The grounds of an update share 3 MB (`groundScale`), since
  Android crashes an app whose update weighs too much and Glance sends every size of a card at once.

  **The cost.** A finished four-by-two card carries about 1.8 MB where it carried 110 KB, at each
  redraw. When a card is redrawn does not change, and a flat card is as before. Passo's cards are
  redrawn at most once a minute, and only with the screen on (§7).

  **Verified here**: the tests of `:widget` and `:core:designsystem`, the gallery of the finishes
  looked at, `widget-settings.png` drawn again: its three tiles change, nothing else.
  `GroundPainterTest` has three new measures: no stripe down a pane, every row of the painted card
  at its own colour in all three channels at 100% and at 60%, and the weight the sizes of an update
  share. The whole suite, lint and the minified build are CI's run on the branch.

  **Not seen here**: a phone. A box in Open.

- **23 Dec 2026.** **The whole code reviewed, and the first round of corrections** (owner, 23 Dec
  2026: "Fai una review di tutto il codice dell'app", then "parti così e lascia i minori ad un
  secondo giro").

  **The review.** Every module read, its findings traced in the code; none seen on a phone.
  Twenty-eight, in two rounds: the twelve that matter and the words here, the minor ones after.

  **Corrected**, each with a test unless it says otherwise:
  - **The sensor's flush** (§4.6, a new row): one that timed out was waited for by every later one,
    the shutdown's included, since registering the sensor again drops the answers on their way.
    `SharedFlush` forgets it. Found by reading; whether it ever happened, the log's «flush timed
    out» would say.
  - **Your year on foot**: a way finished in another year was read as already arrived at each
    year's end, its whole length walked. Each year reads the journey as it stood that day.
  - **«The rest of the day»** was of the day the Outings page was first opened: the view model lives
    as long as the activity, and its day is now a flow.
  - **The outing editor** (a rotation lost the draft) and **the step's calibration** (the draft of
    the last visit came back, saved or not, on the wrong step): a draft is one visit's to the
    page, kept with it (`rememberSaveable`) through a rotation and a stopped process. A second
    touch on Save does nothing.
  - **An outing taken back after its cap** has a new one (ADR 0016, decision 14, amended).
  - **An outing's page over another's** was emptied by the one leaving.
  - **The step that learns** took a batch in which the line had not moved a grain as the end of the
    stretch, so a counter that reports one step at a time taught nothing. The run now waits for the
    grain, no longer than a stroll takes to cross one.
  - **The first run's profile**, skipped, gone back to and gone through, was not stored.
  - **A file saved** (a GPX, a page of the year) is opened to be replaced, as the backup's was.
  - **A switch's row** says whether it is on (`toggleable`).
  - **The words**: six Italian texts said «Cronologia» for the Storico page; «conta finché la fermi»
    said the opposite; the year's closing line spoke of half the year where it counts the days
    counted; Insights said «0% more».
  - **Italian articles before a number** («il 80%», «dal 8 dic»): some thirty-five texts, so one
    rule (`elided()`, `Elision.kt`) and not a second string for each. The three that already had
    their «elided» string keep it.

  **Test-only**: Room and DataStore, already the app's, on the test classpath of `:feature:onboarding`,
  `:feature:settings` and `:feature:sessions`, for their view models' tests.

  **The second round**: the entry below.
- **23 Dec 2026.** **The review's second round, the minor corrections** (owner, 23 Dec 2026, after the
  first round's pull request, #91: "Poi puoi partire con la correzione dei bug minori").

  **With a test**: the route's points of one batch in the order they were found (`RouteMeter`); an
  open plan's mark, one of the things that tell two plans apart in an import; a goal of whole
  quarter miles reading as them; the clock set back during an outing, which goes on from now, its
  cap moved with it and its line cut (`SessionTracker.clockSetTo`; under five seconds it is the
  network's own touch, and nothing is done); Your outings by the reader's day, then the start, so no
  month comes twice; a city walk walked to its end saying so from every door, its voice still to be
  chosen for the next; the goal met, which moves the evening reminder and no longer the weekly
  summary; the note under a widget's preview, of the panel chosen and at the reader's text size.

  **With none**, seen in the code only: Today after an import (`TrackingRepository.imported`); the
  year's image drawn again after the phone is turned in the picker; the outing's map keeping its
  zoom; the preview's seven days and the bars' ink in the widget's settings; a card's inks at a
  change of theme; a paused outing's minutes (`cardClock`, by the minute while the card is shown);
  the note of the step measured; the dialogs' values; the GPS page with no outing behind it; the
  guide's first day of the week.

  **Decided** (owner, 23 Dec 2026: "Si, aggiungila alla seconda PR"): **History follows the day.** Left
  on the latest page, it is on today after midnight, and on the new week, month or year once one
  begins; left on an earlier page, it stays there, since the reader went back to it. A page asked
  for from outside (the weekly summary's week) is that page. Four tests, one of them the page
  brought back on another day.

  **To weigh, not bugs** (owner, 23 Dec 2026: noted here on purpose and not in Open, so that a
  session closing bugs does not take them up; each needs a measure or a decision first):
  - *The import of a very long history.* `BackupCodec.decode` holds the whole file in memory. A rough
    estimate, never measured, puts the trouble at some ten years of days. Worth work only after a
    file of that size has been tried on a phone and has failed.
  - *One city walk under way on two phones.* `WalkDays.of` counts every outing on the walk since the
    journey began, so an import can move this phone's walk forward by the other's outings. They were
    walked, and which of the two readings is right is a choice, not a fault.

  **Left as it is**: a clock set *forward* by more than a quarter of an hour ends an outing as a
  stillness would, and «Resume» takes it back: from a step alone the two look the same.
- **23 Dec 2026.** **A shortcut whose outing is gone** (owner, 23 Dec 2026: "Correggi il punto 3"). A
  shortcut pinned to the home screen outlives its plan. Touched, it started nothing, and took away
  the «Keep going» of an outing just ended. Now a deleted plan's pinned shortcut is switched off, and
  the launcher says why at a touch (`SessionShortcuts`, at every write of the list, so one pinned
  before this is mended at the service's next start); and a start that comes to nothing (the plan
  gone, the day's goal already met) leaves the ended outing as it was. The first has a test.
- **23 Dec 2026.** **The tall circle on a card narrower than its floor** (owner, 23 Dec 2026, after a
  crash found in Saldo). Under 72 dp of width `tallCircle` asked for a size between 44 dp and less
  than 44, which throws. No card of Passo reached it: under 120 dp «At a glance» is the ring alone
  (`dotRingSize`), and «In words» draws no circle. The function now keeps its floor at any width, so
  it no longer rests on that threshold; no card changes. With a test.
- **24 Dec 2026.** **Today reviewed again: eight touches, no redesign** (owner, 24 Dec 2026: "Fai una
  review del design e UI/UX della schermata principale", then "Procedi con tutti e otto i ritocchi").
  The page was read whole, in Italian, in both themes, at dawn, on the first day and on a small
  phone. Its frame stays: the ring, the sentence, the three amounts, the chart, the order of the
  cards. What changed:
  - **Behind a usual day, what is left comes first** (`TodayOverview.of`): «Ne mancano 1.591: circa 16
    minuti a passo svelto», the comparison under it. In large there was the half that helps less.
    Ahead or on pace, as before. The widgets' sentence is the same headline and changes with it.
  - **The date, the streak and the gear stay**, as History's and Insights' header does: they were the
    list's first item, and the page scrolled under the phone's clock (read in the code). The gear
    is where the other two tabs have it (4dp lower than it was).
  - **A plain walk goes unnamed in its row** (`WalkRow`, History's day too): the list's title says it.
    A run and a mix keep their name, an outing its own. The violet disc stays: it is a walk's
    colour in History's chart.
  - **One line under the three amounts, one under the chart.** «Stime con il tuo passo di 74 cm»: what
    an active minute and a calorie are was already in the guide, and in what TalkBack reads.
    «Di solito: i giovedì delle ultime 4 settimane», by its weekday. How to read an hour is said
    only while there is no usual line yet, in the first weeks, and in the guide. This shortens the
    line decided on 10 Nov 2026 (archive 04, «Today reviewed for a premium first screen»).
  - **The streak is a door** to Insights: a pill beside a button was touched as one.
  - **«Start an outing» on the cards' own ground**, its colour in its mark's disc: filled, in the dark
    it was the heaviest thing on the page. This changes the same entry of archive 04.
  - **`MetricTrack` from edge to edge** of its text (it stood 6dp in), with a disc only on a ramp,
    where the value is a place on a scale. History's week and the guide too.
  - **No «usual 0»** above the chart before anyone's first steps: the line is empty, its room kept.

  **The streak's mark is one colour in the two pages** (owner, the same day: "passiamo
  all'incoerenza dell'icona della serie"): blue on Today, green in Insights. Now the ring's rule on
  both: the primary while today has still to join, the goal's green once it has.

  **Found on the way, and fixed**: an outing begun with the page scrolled down stayed out of view
  where the hero fills the screen (a small phone, a large text size): the page went back to its top
  and stopped there. `reveal` now goes on to the card's own place. The test that was there failed
  as soon as the header left the list.

  **Verified here**: every module's unit tests, new ones for each change of behaviour, the pages
  looked at in both themes and at twice the text size. README's pictures of Today, the open outing
  and Insights drawn again. **Not seen here**: a phone. A box in Open.

  **The other pages were read too**: the entry below.
- **24 Dec 2026.** **The other pages kept of a piece with Today, and the guide read against the app**
  (owner, 24 Dec 2026: "la review delle altre schermate (mantenendo omogeneità con quella
  principale)", then "Applica tutte e nove", and "guarda i contenuti della Guida in app per vedere se
  sono aggiornati"). No redesign here either: three faults, and what Today's review had made uneven.

  **Faults**: an outing's page cut «Tempo in movi…» on a 360dp phone (now «In movimento», with «47
  min» as every reading's unit is set); «≈ 1,75 / km» broke between number and unit on the Outings
  page; the strip of an outing's card kept an empty line under its labels. The last was
  `StatStrip`'s row measured to its least height for the rules between, a pixel narrower than it
  was drawn: the rules are now drawn behind the row.

  **Of a piece with Today**:
  - **A day of History is set as Today**: the sentence, the three amounts (`DayAmounts`, one component
    for the two), the chart, the walks, then the brisk minutes on a day's share of the WHO's week,
    where there were four tiles. This changes archive 04, «History reviewed, after Today and the
    Outings», for the day alone: a week, a month and a year keep their tiles.
  - **A chart untouched reads its best bar** (the best day, the best month), as a day's reads its
    busiest hour. «Tocca una barra per leggerla» is the line under it, not in the numbers' place.
  - **One look for a door that stands by itself** (`DoorCard`): an outing on Today, the guide in
    Settings, a year in History (it was an amber button), the ways in Insights.
  - **The fixed notes shortened**: under History's walks (gone: the guide says it), Insights'
    averages and years, the tiles of an outing's page.
  - **Three details**: an outing's sentence in the other pages' style; the first run's picked chips in
    Material's secondary, as every picked thing in the app (tabs, segments, the editor's chips);
    no dot at the far end of a way's bar, which no other bar has.

  **The guide**, each claim read against the code. Right as they were: the count, the outings' times,
  signals and ends, GPS and routes, the ways, the backup. Corrected: its example still showed the
  tiles Today lost on 10 Nov 2026 (now `DayAmounts`); it said green was the met goal's «e per
  nient'altro», where a way walked, a route and the fastest kilometre are green too. Added, because
  the app had them and the guide did not: Intensity, the three notices (off until asked for), the
  length a walk is listed from, reading a page of History, what an average counts (it left the
  screen for here), **Your year on foot**, and the widgets' finish and seven days.

  **Verified here**: the whole suite, lint, the permissions, the pages looked at in Italian, in the
  dark and at twice the text size; README's pictures drawn again. **Not seen here**: a phone.

**Settings, shorter: the privacy, About, the credits** (owner, 25 Dec 2026). Asked for a review of the
family's settings pages, «soprattutto il testo della privacy che è troppo lungo», and taken as proposed.

- **The privacy statement is a row that opens** (`DisclosureRow`): the promise and one line on it stand,
  Android's backup, the location and the routes are a touch away. It was 88 words, always open, on the
  scheme's second colour: the loudest thing on the page, and it asks for nothing. Every claim is still
  there (ADR 0007's copy, ADR 0016's two facts on the location and the routes).
- **About is three rows**: the version with who wrote Passo, the code with its license, the credits. There
  were five, and the GPL was named twice.
- **The credits are a page** (`CreditsScreen`, `CreditsKey`), with the same three entries and links.
- **What leaves Passo wears an arrow** (`PassoIcons.Outward`, `ValueRow`'s `leaves`); the chevron is for a
  page of Passo's own. Both were the chevron.
- **The rows' notes** say the one thing the row is about. What they lost is in the guide: why a notice can
  come late, that finding the walks costs nothing, what the usual day's line is drawn on.

Checked: the module's tests, `CreditsScreen` and the open row among them, and the page looked at in Italian
at 360 dp. The guide, half as long and in chapters, is the next step, with its own pictures before it.

**The guide in chapters, at half its length** (owner, 25 Dec 2026, on four before-and-after boards).

- **It opens on the map of the screens and eight titles**, each a touch from what it says (`Chapter`,
  `GuideChapter`), on the ground of the settings' groups. Several may be open; a screen reader hears a
  heading, its state and the way to change it. It was one scroll of some thirty screens.
- **From 3,600 words to 1,800**, the longest paragraph from 222 to 74. What left is how a page is laid out
  and which button does what, which the guide's own rule had always barred. What stays is what no screen
  says: why the count jumps, what an estimate rests on, when an outing closes, what GPS reads and costs,
  what is never sent.
- **Outings has eight entries, from thirteen.** Time in motion is in the chapter's opening; Your outings is
  in An outing's own page; what is kept is in Your route; how Passo walks the interval walk is in the
  interval walk; where outings start is in the map's note.
- *This changes* the entry of 24 Dec 2026 that brought the guide up to date (its new entries stay, shorter).

Checked: the module's tests, two new (a chapter opened and closed by its actions with the others as they
were; the closed page at twice the text size, in Italian), and the pages looked at in both themes.

**Android's cloud copy, only encrypted, and what it may skip** (owner, 26 Dec 2026). Asked whether Saldo's
place in Android's backup should be brought to the family, and to check each app's privacy text. The backup
was here already (ADR 0007).

- **Only encrypted** (`disableIfNoEncryptionCapabilities`, ADR 0007 decision 5): Settings and the guide said
  the copy is encrypted, which without a screen lock it was not sure to be.
- **It may be skipped**: Android passes over an app with a foreground service, and Passo's runs all day.
  ADR 0007 knew it and the reader did not: Settings' open row and the guide's «Your data» now say it, and
  send to the automatic copy (the next entry).
- **«Your data stays on the phone»**, the privacy row's line, left: it is not so with the backup on, and
  `CLAUDE.md` bars it. It now says what Passo does: it sends the data to no one.

Checked: the module's tests and the open row looked at in Italian at 360 dp; the rules' test names the
encryption. **Not seen here**: a backup on a phone.

**The automatic copy** (owner, 26 Dec 2026: "Implementa la copia automatica in cartella in Passo […] prendendo
spunto da Saldo"). `docs/adr/0017-automatic-copy.md` has the decisions and their reasons.

- **What it is**: Settings, Your data: a switch that asks for a folder, then the last copy's date and the
  folder. The export's own file, once a day while the phone charges, three days and three months kept.
- **What it takes from Saldo**: a new file each time, read back before the old ones go; only its own files
  deleted; a folder of the phone's said for what it is; a failure told and not only drawn.
- **What differs**, for Passo's rules: only while charging; fewer copies, because each holds the whole
  history; no passphrase, as the export has none; never the routes; a failure told again after thirty days
  and not seven; no offer on Today, which stays the day's.
- **Nothing new in the manifest**: the allowlist is as it was, and WorkManager was there with Glance.

Checked: the module's tests, new ones on a real document provider over files, on a real database, on the
daily job as WorkManager holds it and on the notification; the rows looked at in Italian at 360 dp, off, on
and stopped; README's picture drawn again. **Not seen here**: a phone, a cloud's folder, the job run by
Android.

### Open

- [x] **The review's second round** («Decided», 23 Dec 2026, «The whole code reviewed»), the minor
  findings. Done the same day («The review's second round, the minor corrections»).

- [ ] **On a device (owner): the review's first round** («Decided», 23 Dec 2026): TalkBack on a
  switch in Settings; the outing editor turned with a change not saved; «Measure your step» left
  halfway and opened again; an outing's notification touched from another outing's page; the log
  after some days, for «flush timed out».

- [ ] **On a device (owner): the review's second round** («Decided», 23 Dec 2026): the phone turned
  in the picker while a page of the year is saved; an outing with GPS, its map zoomed while it
  counts; a widget's settings on «The last 7 days», and with the app's theme other than the phone's;
  a backup with today's steps brought in, and Today; History left on today overnight.

- [x] **On a device (owner): a card's settings reaching the card** (archive 06, 1 Dec 2026, «A card's
  settings: carried out by the process»): a choice, then «Done» at once; a choice, then back;
  the opacity dragged, then the home gesture; several choices in a row. Each time the card on
  the home screen is the one the settings showed last, within a few seconds, with no screen
  off and on. A resize is not changed by this work: how it behaves is worth a word. Done by the
  owner on 1 Dec 2026 (archive 06, «The card's settings on the phone, and the work reread»): "not
  instant, but better than before"; of a resize nothing was said.

- [x] **On a device (owner): the widgets' finishes** (archive 06, 30 Nov 2026): each finish on a
  four-by-one and a two-by-two, on a colour, on Light and Dark, and at 60% opacity; the glass's
  thread following the launcher's corner (on the Samsung too, whose corner is its own); the
  ring's notch, a gap and not a patch; a repaint after the screen comes on, no slower than a flat
  card's. After the review of 1 Dec 2026: the aurora on green, terracotta and ochre, told from
  Glow at a glance; the glass's thread with no seam where its three pieces meet; a card under
  50% opacity, the same finish, thinner; the tiles in one row. Done by the owner on 1 Dec 2026
  (archive 06, «The finishes checked on the phone»).

- [x] **On a device (owner): the shortcuts after an update** (archive 04, 15 Nov 2026, «The shortcuts
  written again at every start of the service»): install the build over the old one, then a long
  press on the icon: four outings, the Japanese walk with its slow and fast line, a run with its
  bolt, the other walks with the flag, without starting or saving a plan first. On the tablet the
  marks are right (owner, 15 Nov 2026); the fourth shortcut and the phone remain. Done by the
  owner (confirmed on 21 Nov 2026).

- [x] **On a device (owner): Today's premium review** (archive 04, «Today reviewed for a premium first
  screen»): the ring, the row of three, the streak by the date, the chart and the Intensity card,
  in the light and the dark, at a large text size and with TalkBack. Done by the owner (confirmed
  on 21 Nov 2026).

- [x] **On a device (owner): History's review** (archive 04, «History reviewed, after Today and the
  Outings»): the four scales in Italian, a bar's reading and «Open», the tiles' quiet marks (in
  Insights too), a day's walks on two lines, in the light and the dark, at a large text size and
  with TalkBack. Done by the owner (confirmed on 21 Nov 2026).

- [x] **On a device (owner): Insights' and the year's review** (archive 04, «Insights and Your year on
  foot reviewed, after Today, the Outings and History»): Insights with and without a streak, a way
  under way, the averages' strip and the tiles in Italian, in the light and the dark and at a
  large text size; Your year on foot page by page, a page shared and one saved (the image without
  the hint, the snackbar); a way kept on the Ways page; TalkBack on the averages and on a page.
  Done by the owner (confirmed on 21 Nov 2026).

- [x] **On a device (owner): the build after the new build environment** («Decided», 10 Dec 2026,
  «The build environment at the day's level»): the release APK of CI's run on `main`, installed over
  the one in use, before the next tag. The pages open and scroll, the widgets redraw, a card's
  settings reach the card, nothing is lost of what was saved. What to look for is a crash only the
  minified build has (R8 is AGP 9.5's) and a Material component that changed its look (Material 3
  1.5.0). Done by the owner on 11 Dec 2026, with the three pull requests of that day merged: "Ho
  installato l'apk release e funziona. I widget si ridisegnano. Conteggio funziona."

- [ ] **On a device (owner): the widgets on WorkManager 2.12.0** («Decided», 11 Dec 2026, «After
  the new build environment: the code checked, and WorkManager 2.12.0»): with the same release
  APK as the box above, once this is on `main`. A card added to the home screen draws and never
  stays on the loading spinner (what 2.7.1 did on this phone, ADR 0005); it follows the count
  while the screen is on, and is right after a night; a card's settings reach the card; the two
  forms, after a restart of the phone. Seen by the owner on 11 Dec 2026, the day it was
  installed: the cards redraw and the count is right. Still to see, and the box stays open for
  them: a card after a night, and the two forms after a restart of the phone.

- [x] **On a device (owner): the one-cell card in Italian on Android 17** («Decided», 11 Dec 2026,
  «The tests on Android 17's image»): on the phone with Android 17, in Italian, the one-cell «At a
  glance» card past a thousand steps reads «7,9K» where it read «7855», inside its ring and not
  cut, and past ten thousand its short form too. If the short form reads worse than the figure did,
  that is a decision to take again, with the card in front. Done by the owner on 11 Dec 2026: the
  short form is there, in the one-cell card ("Cella con x.xK si vede in widget 1x1").

- [ ] **On a device (owner): the finishes without bands** («Decided», 22 Dec 2026, «The widgets'
  grounds without bands»): Glass on a four-by-two, on a colour and on Dark, at 100% and at 60%: no
  stripe and no steps; Glow and Aurora the same; the card still there after a redraw and after
  turning the phone.

- [ ] **On a device (owner): Today's eight touches** («Decided», 24 Dec 2026): the header still while
  the page scrolls, clear of the phone's clock; the streak's touch; the sentence behind a usual
  day, on Today and on a widget; an outing started from the launcher with the page scrolled down;
  both themes, a large text size, TalkBack on the streak.

- [ ] **On a device (owner): the other pages after Today** («Decided», 24 Dec 2026, «The other pages
  kept of a piece with Today»): a day, a week and a year of History; an outing's page and its card
  under way; the four doors in the dark; the guide from top to bottom, in Italian.

- [ ] **On a device (owner): Settings, shorter** («Decided», 25 Dec 2026): the privacy row open and closed,
  with TalkBack too; the credits' page and its links; the arrow on what leaves Passo.

- [ ] **On a device (owner): the guide in chapters** («Decided», 25 Dec 2026): read once from top to bottom, in
  Italian; if something you looked for is gone, that is a line to put back.

- [ ] **On a device (owner): Android's backup while Passo counts** («Decided», 26 Dec 2026): after a few
  nights on charge, whether the phone's backup lists Passo, and how old its copy is.

- [ ] **On a device (owner): the automatic copy** («Decided», 26 Dec 2026): turned on with a folder; a new
  file the morning after a night on charge, Passo not opened; the folder deleted, then the notification the
  next day and the card in Settings; a copy imported on another phone. And which cloud apps the folder
  picker offers.
