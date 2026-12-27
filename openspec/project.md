# مُعلّم (Moallem) — Project Specification & Architecture

`openspec/project.md` is the single source of truth for the architecture, tech stack, design system, domain invariants, and OpenSpec workflow for **مُعلّم (Moallem)**.

---

## 1. Overview
**مُعلّم (Moallem)** is an RTL Arabic, dark-first teacher management platform built with **Kotlin Multiplatform + Compose Multiplatform**, targeting **Android**, **iOS**, and **Desktop (JVM)** from a shared Kotlin codebase. It covers weekly class scheduling, class state & QR/manual attendance tracking, group management, student enrollment with QR cards, exceptional/makeup classes, financial/payment tracking, and teacher analytics.

---

## 2. Tech Stack & Modules
- **Language:** Kotlin Multiplatform (`2.3.20`)
- **UI Framework:** Compose Multiplatform (`1.10.3`) + Material 3 (`1.9.0`) + Compose Resources
  - Shared UI, navigation, ViewModels, DI, and data layer in `composeApp/src/commonMain`
  - Android entry point in `composeApp/src/androidMain` (`MoalimApplication`, `MainActivity`)
  - Desktop (JVM) entry point in `composeApp/src/jvmMain` (`main.kt`)
  - iOS entry point in `composeApp/src/iosMain` (`MainViewController.kt`) + SwiftUI host in `iosApp/`
- **Architecture:** MVVM with Multiplatform `androidx.lifecycle.ViewModel` + immutable `StateFlow<UiState>` (`collectAsStateWithLifecycle`)
- **Dependency Injection:** Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`, `koin-compose-viewmodel-navigation`, `koin-android`)
- **Local Persistence:**
  - Room KMP + `BundledSQLiteDriver` (`androidx.sqlite:sqlite-bundled`) + KSP for structured offline entities (groups, students, classes, attendance records, payments)
  - Persistent key-value storage (`expect`/`actual`) for `moallem_theme` (`"dark"` default, `"light"` override) and user preferences
- **Networking & Serialization:** Ktor Client (`OkHttp` on Android & Desktop JVM, `Darwin` on iOS) + `ContentNegotiation` + `kotlinx-serialization-json`
- **Navigation & Utilities:** JetBrains `navigation-compose` (type-safe `@Serializable` routes), `kotlinx-coroutines`, `kotlinx-datetime`
- **Testing:** `kotlin-test`, `kotlinx-coroutines-test` in `composeApp/src/commonTest`
- **Build System:** Gradle `8.14.3` (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`)

---

## 3. Repository Structure
```text
moalim/
├── openspec/
│   ├── config.yaml                  # OpenSpec 2.3+ spec-driven configuration
│   ├── project.md                   # Single source of truth (this file)
│   ├── specs/                       # Accepted living specifications
│   └── changes/                     # Active feature changes + archive/
├── composeApp/
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/              # Shared Compose UI, ViewModels, DI, data, navigation, resources
│       ├── commonTest/              # Multiplatform unit tests
│       ├── androidMain/             # Android entry points & platform actuals
│       ├── iosMain/                 # iOS ComposeUIViewController & platform actuals
│       └── jvmMain/                 # Desktop Window entry point & platform actuals
├── iosApp/                          # Xcode project & SwiftUI host embedding ComposeApp framework
├── gradle/libs.versions.toml        # Centralized dependency & plugin versions
└── github_issues_for_ai_agents.md   # 10 dependency-ordered feature issues (#1–#10)
```

---

## 4. Design System — "مُعلّم (Moallem)" (Dark-First RTL Arabic)
Do **not** deviate from these design tokens without an approved spec change:

### Dark Theme (Default)
| Token | Value | Usage |
|---|---|---|
| `Background` | `#0B1120` | Primary screen canvas |
| `SurfaceContainerLowest` | `#111827` | Cards, panels, navigation bars |
| `SurfaceContainerLow` | `#1E293B` | Elevated containers, inputs, chips |
| `Primary` | `#60A5FA` | Primary actions, active indicators |
| `OnPrimary` | `#0B1120` | Text/icons on primary |
| `OnSurface` | `#F8FAFC` | Headlines & primary body copy |
| `OnSurfaceVariant` | `#CBD5E1` | Secondary labels & metadata |
| `Outline` | `#94A3B8` | Borders & dividers |

### Light Theme (Toggleable via `moallem_theme = "light"`) — Synced with Stitch (`projects/5846856181462907705`)
| Token | Value | Usage |
|---|---|---|
| `Background` | `#F7F8FA` | Primary screen canvas |
| `Primary` | `#0037B0` | Primary actions, active indicators |
| `PrimaryContainer` | `#EFF4FF` | Soft active tab/filter containers |
| `OnPrimaryContainer` | `#1E3A8A` | Active tab/filter text |
| `OnSurface` | `#0F172A` | Headlines & primary body copy |
| `OnSurfaceVariant` | `#475569` | Secondary labels & metadata |
| `Outline` | `#64748B` | Borders & strong dividers |
| `OutlineVariant` | `#E2E8F0` | Subtle card & row dividers |

### Grade Accents & Typography
| Token | Value | Usage |
|---|---|---|
| `GradeOne` | `#2563EB` | `الأول الثانوي` accent & indicator bar |
| `GradeTwo` | `#16A34A` | `الثاني الثانوي` accent & indicator bar |
| `GradeThree` | `#EA580C` | `الثالث الثانوي` accent & indicator bar |
| `HeadlineFont` | `Cairo` (SemiBold 600, Bold 700) | Screen titles, headers, KPI values |
| `BodyFont` | `IBM Plex Sans Arabic` (Regular 400, Medium 500, SemiBold 600) | Body text, form fields, badges |
| `LayoutDirection` | `RTL` (`LayoutDirection.Rtl`) | Strict Arabic RTL across all screens |

### Adaptive Navigation Shell
- **Desktop (`jvmMain` / wide layouts):** Browser-style top tab strip on `surface-container-low` (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية` with overdue count badge, `الإحصائيات`), detailed live class pill, theme toggle, teacher badge (`أ. كريم المنصور • رياضيات`).
- **Mobile (`androidMain` / `iosMain` / compact layouts):** Fixed bottom navigation bar (`الرئيسية`, `المجموعات`, `الطلاب`, `المالية`) with proper bottom content clearance.
- **Stitch Screen Registry:** See [stitch-design-map.md](stitch-design-map.md) for all 33 Stitch screens mapped 1:1 to Issues `#1`–`#10`.

---

## 5. Domain Invariants & Roadmap (`#1`–`#10`)
Features follow the dependency order in [github_issues_for_ai_agents.md](../github_issues_for_ai_agents.md):
1. **#1** Project Setup, RTL Shell & Dark-First Design System
2. **#2** Splash, Onboarding & Auth Flow
3. **#3** Weekly Schedule Dashboard & Side Class List (Sat–Fri RTL calendar, day selection, grade & status filters)
4. **#4** Class States (`قادمة`, `مكتملة`, `فائتة / ملغاة`) & QR/Manual Attendance Tracking
5. **#5** Groups Directory & Group Details (1:1 filter and class state parity with Home Schedule)
6. **#6** Add / Edit Group Form (**optional** name, **Friday included**, **NO** Room/Hall or Max Capacity fields)
7. **#7** Students Directory & Add Student (dynamic group filtering by grade + live QR card preview)
8. **#8** Add Exceptional Class Form (**Exceptional only** — no scheduled/makeup toggles; makeup classes created exclusively from missed/cancelled screens)
9. **#9** Payments & Financial Tracking (monthly KPIs, filters, one-tap mark paid)
10. **#10** Statistics Dashboard & Settings (analytics + persisted Dark/Light toggle synced with `moallem_theme`)

---

## 6. OpenSpec Workflow
1. Propose a change mapped to an issue (`openspec/changes/<issue-slug>/`): `proposal.md`, `specs/`, `design.md`, `tasks.md`.
2. Validate with `openspec validate <change-name>`.
3. Implement step-by-step across `commonMain`, `commonTest`, and platform targets, checking off `- [x]` in `tasks.md`.
4. Verify unit tests and Android/Desktop builds with JDK 17+:
   ```powershell
   $env:JAVA_HOME = "C:\Users\medo_\.jdks\corretto-17.0.7"
   .\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar
   ```
5. Archive with `openspec archive <change-name>` once verified.
