# Design: RTL Shell & Dark-First Design System

## Context

See `proposal.md` (Why & Scope) and `specs/design-system/spec.md`, `specs/app-shell/spec.md` for behavioral requirements.

Currently `composeApp` has a minimal green LTR starter theme (`ui/theme/Theme.kt`), sample `HomeRoute`/`DetailsRoute` navigation (`navigation/Routes.kt`), and a basic `AppModule.kt` without persistent preferences, bundled Arabic fonts, or adaptive navigation chrome. This design establishes the foundational theme, persistence bridge, and responsive shell that Issues #2–#10 will plug into directly.

## Goals / Non-Goals

**Goals:**
- Provide a single `MoallemTheme` wrapper that enforces `LayoutDirection.Rtl`, applies the exact Dark/Light Material 3 color schemes and extended tokens, and loads bundled `Cairo` + `IBM Plex Sans Arabic` fonts.
- Load `moallem_theme` synchronously before the first Compose frame on Android, iOS, and Desktop to eliminate startup theme flash.
- Expose a testable `ThemeViewModel` (`StateFlow<ThemeUiState>`) injected via Koin so any screen (top bar, mobile header, or Issue #10 Settings) toggles and observes the same reactive theme state.
- Implement an adaptive `MoallemShell` with a single `NavHost` that seamlessly switches between Desktop top tabs (`>= 840.dp`) and Mobile bottom navigation (`< 840.dp`) without losing navigation state.
- Provide a reusable `MoallemDropdown` RTL selector composable for forms in Issues #2–#10.

**Non-Goals:**
- Implementing Room KMP database entities or DAOs (deferred until domain data models arrive in Issues #3–#7).
- Implementing Splash/Onboarding/Auth gating (Issue #2 will wrap or prepend routes ahead of `MoallemShell`).
- Implementing full feature content inside Schedule, Groups, Students, Payments, Statistics, or Settings (clean Arabic placeholder views will stand in until Issues #3–#10).

## Decisions

### 1. Color System & Extended Tokens (`ui/theme/Color.kt`, `ui/theme/Theme.kt`)
- **Decision**: Define exact `DarkColorScheme` and `LightColorScheme` Material 3 palettes alongside a `MoallemExtendedColors` data class supplied via `LocalMoallemColors = staticCompositionLocalOf { ... }`.
  - **Dark (`#0B1120` default)**:
    - `background = #0B1120`, `surface = #111827`, `surfaceContainerLowest = #111827`, `surfaceContainerLow = #1E293B`
    - `primary = #60A5FA`, `onPrimary = #0B1120`
    - `onBackground = #F8FAFC`, `onSurface = #F8FAFC`, `onSurfaceVariant = #CBD5E1`, `outline = #94A3B8`
  - **Light (`#F6F8FB`)**:
    - `background = #F6F8FB`, `surface = #FFFFFF`, `surfaceContainerLowest = #FFFFFF`, `surfaceContainerLow = #F1F5F9`
    - `primary = #2563EB`, `onPrimary = #FFFFFF`
    - `onBackground = #0F172A`, `onSurface = #0F172A`, `onSurfaceVariant = #475569`, `outline = #CBD5E1`
  - **Extended Tokens (`MoallemExtendedColors`)**:
    - `gradeOne = #2563EB` (`الأول الثانوي`)
    - `gradeTwo = #16A34A` (`الثاني الثانوي`)
    - `gradeThree = #EA580C` (`الثالث الثانوي`)
    - `livePillContainer` / `livePillContent` with WCAG AA contrast in both themes.
- **Rationale**: Material 3's `ColorScheme` does not have semantic slots for grade accents; pairing standard M3 roles with a typed `CompositionLocal` (`MoallemTheme.colors`) keeps screens clean and strictly compliant with the palette.
- **Alternative considered**: Hardcoding hex colors inside feature screens — rejected because it breaks theme consistency and makes contrast auditing error-prone.

### 2. Bundled Arabic Fonts & Material Icons (`composeResources/font/`, `ui/theme/Type.kt`)
- **Decision**: Bundle TTF font files directly in `composeApp/src/commonMain/composeResources/font/`:
  - `cairo_semibold.ttf` (600), `cairo_bold.ttf` (700)
  - `ibm_plex_sans_arabic_regular.ttf` (400), `ibm_plex_sans_arabic_medium.ttf` (500), `ibm_plex_sans_arabic_semibold.ttf` (600)
  Load them via Compose Resources `Font(Res.font.cairo_bold, FontWeight.Bold)` inside a `@Composable fun rememberMoallemTypography(): Typography` helper. Add `org.jetbrains.compose.material:material-icons-extended` to `libs.versions.toml` for crisp Material Symbols/Outlined icons (navigation tabs, theme toggle, live badge dot, `ExpandMore`).
- **Rationale**: Guarantees 100% offline font fidelity across Android, iOS, and Desktop without network latency or missing system Arabic font weights.

### 3. Synchronous `moallem_theme` Persistence (`expect`/`actual` Bridge)
- **Decision**: Introduce a small, zero-extra-dependency `ThemePreferences` interface in `commonMain`:
  ```kotlin
  enum class AppThemeMode(val storageValue: String) {
      DARK("dark"),
      LIGHT("light"),
  }

  interface ThemePreferences {
      fun getThemeMode(): AppThemeMode // defaults to DARK unless stored value == "light"
      fun setThemeMode(mode: AppThemeMode)
  }
  ```
  Provided per target in `platformModule`:
  - **Android (`androidMain`)**: `SharedPreferences` (`"moallem_prefs"`, key `"moallem_theme"`) initialized with `androidContext()` in Koin.
  - **iOS (`iosMain`)**: `NSUserDefaults.standardUserDefaults.stringForKey("moallem_theme")` / `setObject`.
  - **Desktop (`jvmMain`)**: `java.util.prefs.Preferences.userRoot().node("com/moalim/app")` key `"moallem_theme"`.
- **Rationale**: Synchronous read during `ThemeViewModel` initialization ensures `StateFlow<ThemeUiState>` starts with the persisted `AppThemeMode` before frame 1, preventing any dark/light flash while avoiding third-party preference library overhead.
- **Alternative considered**: DataStore Preferences (async suspend read) — rejected for theme boot because async reads risk a 1-frame flash unless blocking startup.

### 4. ViewModel State & Koin Wiring
- **UiState & Actions (`ui/theme/ThemeViewModel.kt`)**:
  ```kotlin
  data class ThemeUiState(
      val themeMode: AppThemeMode = AppThemeMode.DARK,
  ) {
      val isDarkTheme: Boolean get() = themeMode == AppThemeMode.DARK
  }
  ```
  - `ThemeViewModel(private val themePreferences: ThemePreferences) : ViewModel()`
  - Initializes `_uiState` synchronously from `themePreferences.getThemeMode()`.
  - Actions: `toggleTheme()`, `setThemeMode(mode: AppThemeMode)` — persists to `themePreferences` and updates `_uiState` atomically.
- **Koin Modules**:
  - `sharedModule`: Registers `single<Platform>`, `single<HttpClient>`, and `viewModelOf(::ThemeViewModel)` (plus `single<ThemeViewModel>` or shared root `koinViewModel<ThemeViewModel>()` scoped to the app root so Desktop/Mobile chrome and Settings share one instance). Using a single `ThemeController` / `ThemeRepository` singleton holding the `StateFlow<AppThemeMode>` backed by `ThemePreferences`, observed by `ThemeViewModel`, guarantees that future Settings screens (Issue #10) and the root shell always stay 100% in sync!
  - `platformModule` (`androidMain`, `iosMain`, `jvmMain`): Registers `single<ThemePreferences> { PlatformThemePreferences(...) }`.

### 5. Type-Safe Routes & Adaptive Shell (`navigation/Routes.kt`, `ui/shell/MoallemShell.kt`)
- **Routes (`@Serializable`)**:
  - `ScheduleRoute` (`الجدول والحصص` / Mobile `الرئيسية`) — default start destination
  - `GroupsRoute` (`المجموعات`)
  - `StudentsRoute` (`الطلاب`)
  - `PaymentsRoute` (`المالية`)
  - `StatisticsRoute` (`الإحصائيات`)
  - `SettingsRoute` (`الإعدادات`)
- **Adaptive Breakpoint**:
  - Use `BoxWithConstraints` at the shell root: `val isDesktopLayout = maxWidth >= 840.dp`.
  - **Desktop (`isDesktopLayout == true`)**: Top bar (`Surface` on `surfaceContainerLowest` with subtle bottom divider) containing:
    - Start (right in RTL): `مُعلّم` brand mark + 5 horizontal tabs (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`).
    - End (left in RTL): Live class status pill (e.g., `حصة جارية • الآن` indicator stub ready for Issue #3/#4), theme toggle icon button, and clickable teacher badge (`أ. كريم المنصور • رياضيات`) linking to `SettingsRoute`.
  - **Mobile (`isDesktopLayout == false`)**:
    - Compact `TopAppBar` showing `مُعلّم`, teacher compact badge / `الإحصائيات` & `الإعدادات` quick actions, and theme toggle.
    - Fixed `NavigationBar` at the bottom with 4 tabs (`الرئيسية`, `المجموعات`, `الطلاب`, `المالية`).
    - `Scaffold` passes `innerPadding` into the `NavHost` container (plus bottom clearance >= `24.dp` / `96.dp` total clearance from screen bottom via `Scaffold` `bottomBar` insets) so scrollable content never hides under the bar.
- **Tab Switching Behavior**:
  - Navigate with `launchSingleTop = true`, `restoreState = true`, and `popUpTo(navController.graph.findStartDestination().id) { saveState = true }` so tab switches never build duplicate stacks and preserve scroll/screen state.

### 6. Reusable RTL Dropdown (`ui/components/MoallemDropdown.kt`)
- **Decision**: Build a generic `@Composable fun <T> MoallemDropdown(label: String, options: List<T>, selectedOption: T, optionLabel: (T) -> String, onOptionSelected: (T) -> Unit, modifier: Modifier = Modifier)` backed by `ExposedDropdownMenuBox` / styled `Surface` + `DropdownMenu` with a custom `Icons.Outlined.ExpandMore` icon at the trailing edge (left in RTL), matching the dark/light surface container and outline tokens.

### 7. Platform System Bars & Window Polish
- **Android (`MainActivity.kt`)**: Update `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` reactively via `LaunchedEffect(isDarkTheme)` so status/nav bar icons stay legible in both Dark (`#0B1120`) and Light (`#F6F8FB`) modes. Update `strings.xml` app name to `مُعلّم`.
- **Desktop (`main.kt`)**: Set window title to `مُعلّم` and sensible initial window size (`1200.dp x 780.dp`, minimum readable size) so Desktop boots directly into the wide top-bar layout while supporting resizing down below `840.dp` to test compact layout.

## Risks / Trade-offs

- **[Risk] Missing local font TTF files during offline build** → Mitigation: Download the official open-source Google Fonts (`Cairo` 600/700 and `IBM Plex Sans Arabic` 400/500/600) TTF binaries directly into `composeApp/src/commonMain/composeResources/font/` during implementation and commit them to the repository so all future builds are 100% offline-safe.
- **[Risk] `material-icons-extended` artifact version mismatch with Compose Multiplatform `1.10.3`** → Mitigation: Verify exact Maven coordinates (`org.jetbrains.compose.material:material-icons-extended:1.7.3`) during apply; if heavyweight or version-mismatched, keep only required Compose vector icons or verified compatible coordinates.
- **[Risk] Breaking existing starter tests (`ComposeAppCommonTest`)** → Mitigation: Replace the starter counter test with unit tests covering `ThemeRepository`/`ThemeViewModel` (default Dark, toggle to Light, persistence reload, toggle back to Dark) and `AppThemeMode` parsing, plus navigation destination metadata verification.

## Migration Plan

1. Remove placeholder starter files (`GreetingRepository.kt`, `HomeScreen.kt`, `DetailsScreen.kt`) as they are superseded by the real Moallem shell and placeholder sections.
2. Keep `Platform.kt` and `HttpClientFactory.kt` intact in `commonMain` and Koin `sharedModule` for downstream issues (#2, #3, #9).
3. Verify compilation and tests across Desktop and Android (`:composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar`).
