# Release Notes — WHAT IF: The Possibility Engine

## `v0.3.0-stageC` — Variable & Rule System (2026-12-23)

> **Status:** Stage C Engineering Milestone (Stages D–G pending).

### Added in Stage C
- **Simulation Modeling Core (`:core:simulation`):** `VariableEngine` (type validation, clamping, Tarjan SCC feedback-loop detection, deletion impact scanner), `RuleValidator` (strict AST & State Transition type validation rejecting invalid rules), and `RuleSummaryFormatter` (plain-language previews).
- **Room Authoring Persistence (`:data`, `:domain`):** `RoomVariableRepository`, `RoomRuleRepository`, `RoomEventRepository` with transactional dependent-rule disabling on variable deletion.
- **Typed Variable Editor (`:feature:variables`):** Create/edit/delete `DECIMAL`, `INTEGER`, `PERCENTAGE`, `BOOLEAN`, and `CATEGORY` variables with min/max clamping, Monte Carlo initial distributions (`Fixed`, `Uniform`, `Triangular`, `Normal`), feedback-loop badges, and safe dependency impact confirmation dialogs.
- **Visual Rule & State Transition Builder (`:feature:rules`):** Priority-ordered rule cards (`#01`, `#02`), priority up/down reordering, enable switches, conditional & state-transition AST sheets supporting literal, scaled-variable, and uniform-range operands.
- **Verification:** `26/26` unit tests passed across 11 suites (`0` failures), `0` Lint errors, Debug APK (`18.66 MB`).

---

## `v0.2.0-stageB` — Scenario Management & Room Persistence (2026-12-23)

> **Status:** Stage B Engineering Milestone (Stages C–G pending).

### Added in Stage B
- **Room SQLite Database (`version = 1`, schema exported):** All 8 entities (`ScenarioEntity`, `VariableEntity`, `RuleEntity`, `EventEntity`, `TimelineEntity`, `ScenarioBranchEntity`, `SimulationRunEntity`, `SimulationResultEntity`), foreign-key cascades, 12 indexes, and 6 DAOs.
- **Scenario CRUD & Offline Template Cloning:** Create, edit, duplicate (deep UUID-remapped copy), and delete scenarios transactionally in local Room storage; clone any of the 8 curated offline templates (with starter variables, rules, events, primary timeline, and root branch) into local storage in one tap.
- **New Screens & Room Integration:** `CreateScenarioScreen`, `ScenarioConfigScreen`, Room-backed `HomeScreen` & `ExploreScreen`, and upgraded `TemplatesScreen`.
- **Verification:** `19/19` unit tests passed (`0` failures), `0` Lint errors, Debug APK (`18.46 MB`).

---

## `v0.1.0-stageA` — Foundation Pre-Release (2026-12-20)

> **Status:** Internal Engineering / QA Foundation Build (**Not Production v1.0 Ready** — Stages B–G pending).

### What Is Included in This Build
- **16-Module Clean Architecture Foundation:** Pure-JVM `:core:model`, `:core:simulation`, and `:domain` modules cleanly separated from Android UI/Data layers.
- **Dark-First Scientific Laboratory UI (`:core:design`):**
  - Deep navy/obsidian surfaces (`#070A12`–`#1B2640`) with Electric Blue (`#4D94FF`) and Scientific Violet (`#9B7BFF`) accents.
  - Optional Daylight Light theme + Android 12+ Material You Dynamic Color opt-in.
  - Colorblind-safe Okabe-Ito visualization palette and tabular monospace numeric styles (`tnum`).
  - Adaptive vector app icon (`ic_launcher` / `ic_launcher_round` + Android 13 monochrome support) featuring the WHAT IF bifurcation emblem.
- **Working Offline Screens & Adaptive Navigation:**
  - 3-page Onboarding flow with persisted local completion flag.
  - Home Dashboard, Explore Scenarios (real-time search + mode/difficulty filters), and Scenario Templates catalog (all 8 curated Infinite Worlds & Personal Possibilities blueprints with transparent assumptions inspection sheet).
  - Fully persisted Settings screen (live Theme switching, Reduce Motion, Always Show Data Table Toggle, Monte Carlo & Playback Speed defaults, Reset confirmation dialog, and Zero-Network Privacy verification card).
  - Adaptive `NavigationBar` (`< 600dp`) and `NavigationRail` (`≥ 600dp`) with type-safe Navigation Compose routes.
- **Deterministic Simulation Kernel Foundation (`:core:simulation`):**
  - Platform-independent `SplitMix64` + `Xoshiro256**` PRNG with hierarchical sub-seed derivation and Uniform/Triangular/Normal samplers.
  - `MathSafetyGuard` protecting against divide-by-zero, `NaN`, `Infinity`, overflow, and min/max clamping.
- **Verified Zero-Network Privacy:** `0` internet or external storage permissions in both Debug and Release merged manifests.

### Verified Artifacts
- **Debug APK:** `app/build/outputs/apk/debug/app-debug.apk` (`18.68 MB`)
- **Release APK (R8 Minified & Resource Shrunk, Unsigned):** `app/build/outputs/apk/release/app-release-unsigned.apk` (`1.34 MB`)

### Known Limitations (Pending Stages B–G)
- Scenario CRUD & Room SQLite persistence (`Stage B`) are not yet implemented.
- Custom Variable & Rule Builder editors (`Stage C`) are not yet implemented.
- Full Discrete-Time Simulation execution, Events, Stepping, Pause/Resume (`Stage D`) are not yet implemented.
- Branching Timelines & Parallel Worlds (`Stage E`) are not yet implemented.
- Custom Compose Canvas Charts & Branching Graph (`Stage F`) are not yet implemented.
- Monte Carlo Ensembles & World Comparison (`Stage G`) are not yet implemented.
- Instrumented UI / Room migration tests and live device `adb install` verification are pending.

