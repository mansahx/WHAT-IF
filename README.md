# WHAT IF — App The Possibility Engine

> *"The future is not predicted. It is explored."*
> **"The future is not predicted. It is explored."**

**WHAT IF** is an experimental, **100% offline-first** native Android application built with Kotlin, Jetpack Compose, Material 3, Clean Architecture, Hilt, Room, and Kotlin Coroutines/Flow. It is designed to let users model hypothetical worlds (*Infinite Worlds*) and conditional personal decisions (*Personal Possibilities*) locally on-device—with zero cloud AI, zero LLM dependencies, zero API keys, and zero network permissions.
![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-4D94FF?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20Architecture%20%2B%20MVVM-9B7BFF?style=flat-square)
![Offline](https://img.shields.io/badge/Network-100%25%20Offline%20(Zero%20INTERNET)-2DD4BF?style=flat-square)
![Stage](https://img.shields.io/badge/Build-0.3.0--stageC%20(Variables%20%2B%20Rules)-9B7BFF?style=flat-square)

**WHAT IF — The Possibility Engine** is an experimental, **100% offline-first native Android application** for modeling hypothetical worlds and exploring conditional personal decisions using explicit variables, structured rules, discrete events, branching timelines, and reproducible on-device Monte Carlo simulations.

Unlike black-box cloud AI text generators, WHAT IF has **zero LLM dependencies, zero cloud servers, zero API keys, and zero `INTERNET` permission** in its Android manifest. Every calculation runs locally on-device, is deterministically reproducible from explicit 64-bit seeds, and is designed to be auditable down to individual rules and assumptions.

---

## Current Build Status (`0.1.0-stageA`)
## Table of Contents

1. [Product Philosophy & Core Modes](#1-product-philosophy--core-modes)
2. [Curated Offline Scenario Blueprints](#2-curated-offline-scenario-blueprints)
3. [System Architecture & 16-Module Structure](#3-system-architecture--16-module-structure)
4. [Simulation Core & Deterministic Math Design](#4-simulation-core--deterministic-math-design)
5. [Visual Identity & Laboratory Design System](#5-visual-identity--laboratory-design-system)
6. [Technology Stack](#6-technology-stack)
7. [Implementation Roadmap & Current Status](#7-implementation-roadmap--current-status)
8. [Build, Test & Signing Instructions](#8-build-test--signing-instructions)
9. [Verified Quality Metrics](#9-verified-quality-metrics)

---

## 1. Product Philosophy & Core Modes

Human intuition struggles with compounding feedback loops, nonlinear thresholds, delayed effects, and probabilistic shocks. WHAT IF unifies a transparent discrete-time simulation engine under two distinct experiential modes:

### A. Infinite Worlds *(Speculative & Systems Sandbox)*
Model macro, scientific, societal, historical, or fictional premises by defining custom variables, rules, thresholds, and shocks over decades or centuries:
- *What if average human lifespan doubled to 200 years?*
- *What if Earth's surface gravity shifted by ±15%?*
- *What if the global internet had never existed?*
- *What if algorithmic governance managed national fiscal policy?*

### B. Personal Possibilities *(Conditional Decision Exploration)*
Explore high-stakes personal crossroads privately on-device under explicit, self-authored assumptions and uncertainty ranges:
- *What if I pursued a 2-year Master's degree abroad?*
- *What if I took an 18-month startup leap?*
- *What if I pivoted to a new career domain?*
- *What if I relocated internationally?*

> **Mandatory Epistemic Boundary:** *Personal Possibilities* scenarios are strictly framed as **conditional consequence exploration based solely on user-defined assumptions**—never as real-world forecasts, financial advice, or predictive scoring.

### Non-Negotiable Engineering Principles
- **100% Offline-First:** Zero `INTERNET` or `ACCESS_NETWORK_STATE` permission declared in `AndroidManifest.xml`.
- **Deterministic Reproducibility:** Given an identical scenario snapshot and 64-bit seed, the engine yields bit-for-bit identical outcomes across runs and devices.
- **Full Causal Traceability:** Every change to a variable at tick $t$ traces back to the exact rule, event, state transition, or math guard that caused it.
- **Framework-Independent Core:** Simulation math lives in pure Kotlin JVM modules with zero Android SDK dependencies.

---

## 2. Curated Offline Scenario Blueprints

To eliminate blank-canvas paralysis, WHAT IF bundles **8 offline scenario blueprints** (4 *Infinite Worlds* + 4 *Personal Possibilities*) with transparent assumptions and model notes:

| Mode | Blueprint | Horizon | Complexity | Sample Tracked Variables |
|---|---|---|---|---|
| **Infinite Worlds** | **200-Year Human Lifespan** | 100 Years | Intermediate | Population, Pension Strain %, Housing Index, Knowledge Stock |
| **Infinite Worlds** | **Gravity Shift (+15% / -15%)** | 50 Years | Beginner | Surface Gravity (g), Energy Cost Index, Infrastructure Health % |
| **Infinite Worlds** | **World Without the Internet** | 60 Years | Intermediate | Information Velocity, Local Commerce %, Privacy Index |
| **Infinite Worlds** | **Algorithmic Governance State** | 50 Years | Advanced | Fiscal Efficiency %, Public Trust %, Inequality Index, Regime State |
| **Personal Possibilities** | **Master's Degree Abroad** | 60 Months | Beginner | Liquid Savings, Debt Balance, Skill Capital, Career Stage |
| **Personal Possibilities** | **18-Month Startup Leap** | 36 Months | Intermediate | Personal Runway, Monthly Revenue, Burnout Risk %, Venture State |
| **Personal Possibilities** | **Career Pivot Trajectory** | 48 Months | Beginner | Monthly Income, Domain Mastery %, Job Satisfaction % |
| **Personal Possibilities** | **International Relocation** | 60 Months | Intermediate | Net Savings, Living Cost Index, Local Network %, Visa Status |

---

## 3. System Architecture & 16-Module Structure

WHAT IF follows **Clean Architecture + MVVM (Unidirectional Data Flow)** across **16 Gradle modules**, strictly isolating pure computational logic from Android UI and storage frameworks:

```mermaid
flowchart TD
    APP[":app<br/>Composition Root, MainActivity, NavHost, Hilt Wiring"]

    subgraph FEATURES ["Presentation Feature Modules (Jetpack Compose + Hilt ViewModels)"]
        F_HOME[":feature:home<br/>Onboarding, Home, Explore, Templates"]
        F_SCEN[":feature:scenario<br/>Create & Config"]
        F_VAR[":feature:variables<br/>Typed Variable Editor"]
        F_RULE[":feature:rules<br/>Visual Rule & FSM Builder"]
        F_SIM[":feature:simulation<br/>Runner, Results, Trace, History"]
        F_TIME[":feature:timeline<br/>Branch Tree & Parallel Worlds"]
        F_COMP[":feature:comparison<br/>World Comparison Studio"]
        F_SET[":feature:settings<br/>Theme, Defaults, Privacy"]
    end

    DESIGN[":core:design<br/>Material 3 Laboratory Theme & Canvas Primitives"]
    COMMON[":core:common<br/>Dispatchers, AppResult, MetricFormatter"]
    DOMAIN[":domain (Pure Kotlin JVM)<br/>Use Cases & Repository Interfaces"]
    SIM[":core:simulation (Pure Kotlin JVM)<br/>PRNG, MathSafetyGuard, Simulation Engines"]
    MODEL[":core:model (Pure Kotlin JVM)<br/>Immutable Models & Typed Rule/Event AST"]
    DATA[":data<br/>Repositories, Template Catalog, SAF JSON Codec"]
    DB[":core:database<br/>Room SQLite, Converters, Migrations"]

    APP --> FEATURES
    APP --> DATA
    APP --> DOMAIN
    APP --> SIM
    APP --> DESIGN

    FEATURES --> DESIGN
    FEATURES --> DOMAIN
    FEATURES --> COMMON
    FEATURES --> MODEL

    DESIGN --> MODEL
    DOMAIN --> SIM
    DOMAIN --> MODEL
    SIM --> MODEL

    DATA --> DOMAIN
    DATA --> DB
    DATA --> COMMON
    DATA --> MODEL
    DB --> MODEL
```

### Module Breakdown

| Module | Type | Responsibility |
|---|---|---|
| `:core:model` | Pure Kotlin JVM | Immutable models (`Scenario`, `VariableDef`, `RuleDef`, `EventDef`, `AppSettings`, typed AST sealed classes) |
| `:core:simulation` | Pure Kotlin JVM | Framework-independent simulation core: `RandomizationEngine`, `MathSafetyGuard`, `SimulationKernel`, and staged engines |
| `:domain` | Pure Kotlin JVM | Repository contracts and single-responsibility Use Cases |
| `:core:common` | Android Library | Hilt-injected `@IoDispatcher` / `@DefaultDispatcher` / `@MainDispatcher`, `AppResult`, `MetricFormatter` |
| `:core:database` | Android Library | Room SQLite configuration, `kotlinx.serialization` JSON TypeConverters, schema export (`schemas/`), and Stage B entities/DAOs |
| `:core:design` | Android Compose | Laboratory Dark & Daylight Light Material 3 theme, Okabe-Ito visualization palette, tabular numerics, `BifurcationEmblem`, reusable cards/banners/dialogs |
| `:data` | Android Library | Local persisted `LocalSettingsRepository`, `OfflineTemplateCatalogRepository`, Hilt `DataModule`, and future Room/SAF repositories |
| `:feature:*` | Android Compose | 8 isolated feature modules (`home`, `scenario`, `variables`, `rules`, `simulation`, `timeline`, `comparison`, `settings`) with zero cross-feature imports |
| `:app` | Android Application | `@HiltAndroidApp`, edge-to-edge `MainActivity`, type-safe `@Serializable` `WhatIfNavHost`, adaptive launcher icon |

---

## 4. Simulation Core & Deterministic Math Design

### Platform-Independent Reproducible PRNG (`:core:simulation`)
Rather than relying on `java.util.Random` (which can vary across runtimes) or shared mutable RNG state across threads, WHAT IF implements a self-contained pure-Kotlin **`SplitMix64` + `Xoshiro256**`** generator in `RandomizationEngine`:
- **Hierarchical Sub-Seeding:** Each Monte Carlo iteration $i$ derives its own deterministic independent seed from `(masterSeed, branchIdHash, i)`, ensuring parallel coroutine execution produces **identical results regardless of CPU core scheduling**.
- **Built-in Distribution Samplers:** `Uniform(min, max)`, `Triangular(min, mode, max)` (inverse-CDF), and `Normal(mean, stdDev)` (Box-Muller transform).

### Numerical Safety (`MathSafetyGuard`)
User-defined exponential rules or zero denominators must never crash the app or corrupt Canvas chart scaling. Every numeric operation passes through `MathSafetyGuard`:
- Intercepts division by zero ($|\text{divisor}| < 10^{-12}$) and preserves the prior valid value with a `DIVIDE_BY_ZERO` warning.
- Guards against `NaN` / `Infinity` and caps runaway values at $\pm 10^{15}$ (`OVERFLOW_CAPPED`).
- Enforces optional variable `[minBound, maxBound]` clamping (`CLAMPED_MIN` / `CLAMPED_MAX`).

### Typed Rule & Event AST (`:core:model`)
Rules are modeled as strongly typed, serializable Kotlin sealed classes (`ConditionGroup`, `Predicate`, `ActionNode`, `OperandRef`, `StateTransitionConfig`) instead of unsafe dynamic script `eval()`. This guarantees compile-time validation, zero code-injection risk on imported files, and safe variable renaming.

### Extensibility for Agent-Based Modeling (`V2.0`)
`SimulationKernel` abstracts the execution paradigm (`DISCRETE_RULES_V1`, `AGENT_GRID_V2`) so future spatial Agent-Based Modeling attaches cleanly without rewriting persistence, timelines, or UI orchestration.

---

## 5. Visual Identity & Laboratory Design System

Designed as a **futuristic scientific laboratory instrument** rather than a generic chatbot:
- **Dark-First Tonal Hierarchy:** Stepped deep-navy/obsidian surfaces (`#070A12` → `#0D1322` → `#131C31` → `#1B2640`) separated by crisp `1dp` hairline borders instead of heavy drop shadows or excessive neon glow.
- **Purposeful Accents:** Electric Blue (`#4D94FF`) for primary controls and baseline trajectories; Scientific Violet (`#9B7BFF`) for timeline forks and divergent worlds; Probe Cyan (`#2DD4BF`) for live scrubbers and Personal mode accents.
- **Colorblind-Safe Visualization Palette:** 6 Okabe-Ito-inspired series colors (`VizBlue`, `VizAmber`, `VizViolet`, `VizTeal`, `VizCoral`, `VizLime`) paired with secondary dash/marker encodings.
- **Zero-Jitter Tabular Numerics:** Monospace telemetry (`fontFeatureSettings = "tnum"`) ensures live tick counters, metrics, deltas, and seeds never shift horizontally during updates.
- **Adaptive Android Layouts:** Automatically switches between Material 3 `NavigationBar` (`< 600dp` phones) and `NavigationRail` (`≥ 600dp` tablets/foldables), with optional Daylight Light theme, Android 12+ Material You Dynamic Color, and `Reduce Motion` support.

---

## 6. Technology Stack

| Layer | Technology | Version |
|---|---|---|
| **Language** | Kotlin (JVM 17 bytecode target) | `2.2.21` |
| **Build System** | Gradle Kotlin DSL + Version Catalog (`libs.versions.toml`) | `8.14.3` |
| **Android Plugin** | Android Gradle Plugin (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`) | `8.13.0` |
| **UI Framework** | Jetpack Compose BOM + Material 3 + Material Icons Extended | `2025.05.00` |
| **Navigation** | Navigation Compose (Type-Safe `@Serializable` Routes) | `2.9.0` |
| **Dependency Injection** | Dagger Hilt + Hilt Navigation Compose | `2.57.2` / `1.2.0` |
| **Local Persistence** | AndroidX Room (SQLite + KSP) + Local SharedPreferences (Settings) | `2.8.5` |
| **Async & Reactive** | Kotlin Coroutines & `Flow` / `StateFlow` | `1.10.2` |
| **Serialization** | `kotlinx.serialization` (reflection-free JSON) | `1.9.0` |
| **Annotation Processing** | KSP2 | `2.3.6` |
| **Unit Testing** | JUnit 4 + `kotlinx-coroutines-test` | `4.13.2` / `1.10.2` |

---

## 7. Implementation Roadmap & Current Status

Development follows a disciplined, staged vertical-slice plan where every stage is compiled and unit-tested before advancing:

| Stage | Scope | Status |
|---|---|---|
| **Stage A — Foundation** | 16-module Clean Architecture scaffold, Laboratory Design System, Hilt DI, adaptive type-safe Navigation, Pure-JVM PRNG & MathSafetyGuard, Onboarding, Home, Explore, 8 Offline Template Blueprints, persisted Settings, adaptive vector app icon, Debug & R8 Release APKs | **Completed & Verified** |
| **Stage B — Scenario Management** | Room Database (8 entities + 6 DAOs + exported v1 schema), transactional `RoomScenarioRepository`, Create/Edit/Duplicate/Delete scenarios, 1-tap cloning of all 8 starter template bundles into Room, domain/data/ViewModel tests | **Completed & Verified** |
| **Stage C — Variable & Rule System** | `VariableEngine` (Tarjan SCC feedback-loop graph, bounds, safe deletion impact), `RuleValidator` AST validator, `RuleSummaryFormatter`, Room Variable/Rule/Event repos, typed Variable Editor (5 types + Monte Carlo distributions), visual Rule & State Transition Builder | **Completed & Verified** |
| **Stage D — Simulation Engine** | Full `ScenarioEngine`, `VariableEngine`, `RuleEngine`, `EventEngine`, `StateTransitionEngine`, `SimulationController` (play/pause/resume/step/reset), tick state & causal trace recording | Planned |
| **Stage E — Branching System** | Multi-level timeline forking at any tick with immutable parent checkpoints, fork overrides, parallel world batch execution | Planned |
| **Stage F — Visualization** | Custom Jetpack Compose `Canvas` charts (Time-Series Line, Event Marker Track, Category Regime Strip, Interactive Branching Tree, Results & Trace Inspector) | Planned |
| **Stage G — Advanced Simulation** | Parallel seeded Monte Carlo ensembles (`10..500` runs) with P10/P25/P50/P75/P90 fan charts, compact Room aggregation, World Comparison Studio & performance benchmarks | Planned |

> **Honest Pre-Release Notice:** Build `0.3.0-stageC` delivers Stages A–C (Clean Architecture foundation, Room 8-entity database, scenario management, 8 cloneable templates, typed variable editor, and visual rule/state-transition builder). Full simulation stepping, branching timelines, Canvas charts, and Monte Carlo ensembles follow in Stages D–G.

---

## 8. Build, Test & Signing Instructions

See [BUILD_INSTRUCTIONS.md](./BUILD_INSTRUCTIONS.md) for complete setup details, Disk `D:` environment variables, and release signing steps.

### Quick Commands
```bash
# 1. Run all JVM & Android unit tests + Android Lint
./gradlew test testDebugUnitTest :app:lintDebug

# 2. Assemble Debug APK
./gradlew :app:assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk

# 3. Assemble R8-Minified & Resource-Shrunk Release APK
./gradlew :app:assembleRelease
# -> app/build/outputs/apk/release/app-release-unsigned.apk (or app-release.apk when keystore.properties is provided)
```

### Installing via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.whatif.app/.MainActivity
```

---

## 9. Verified Quality Metrics (`0.3.0-stageC`)

| Verification Gate | Result |
|---|---|
| **Full Gradle Build (`:app:assembleDebug` + `:app:lintDebug` + Unit Tests)** | `BUILD SUCCESSFUL` (16 modules + Room v1 schema export) |
| **Unit Tests (11 suites across `:core:simulation`, `:domain`, `:core:common`, `:data`, `:feature:scenario`, `:feature:variables`, `:feature:rules`, `:feature:settings`)** | **26 / 26 passed** (0 failures, 0 errors) |
| **Android Lint (`:app:lintDebug`)** | **0 Errors / 0 Fatal** |
| **Room Schema Export (`WhatIfDatabase` v1)** | Verified (`28,724` bytes, 8 entities, 12 indexes) |
| **Debug APK Size** | **18.66 MB** (`18,659,339` bytes) |
| **Merged Manifest Network Permissions** | **0** (`INTERNET` & `ACCESS_NETWORK_STATE` absent) |

---

## Release History

See [RELEASE_NOTES.md](./RELEASE_NOTES.md) for detailed stage-by-stage release notes and known limitations.
