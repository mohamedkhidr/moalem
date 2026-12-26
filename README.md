# Moalim

Kotlin Multiplatform + Compose Multiplatform starter targeting **Android**, **iOS**, and **Desktop (JVM)**.

## Stack
- **UI:** Compose Multiplatform (Material 3, Compose Resources)
- **Architecture:** Multiplatform ViewModel + `StateFlow`
- **Navigation:** Type-safe Navigation Compose (`@Serializable` routes)
- **DI:** Koin (`koin-core`, `koin-compose-viewmodel`, `koin-android`)
- **Networking & Serialization:** Ktor Client (`OkHttp` on Android/JVM, `Darwin` on iOS) + `kotlinx.serialization`
- **Async:** `kotlinx.coroutines`

## Project Structure
- `composeApp/src/commonMain` — Shared Compose UI, ViewModels, DI, networking, and navigation
- `composeApp/src/androidMain` — Android entry point (`MoalimApplication`, `MainActivity`) and Android platform implementations
- `composeApp/src/iosMain` — iOS entry point (`MainViewController`) and iOS platform implementations
- `composeApp/src/jvmMain` — Desktop entry point (`main.kt`) and JVM platform implementations
- `iosApp/` — Xcode project embedding the `ComposeApp` framework

## Running the App

> Requires JDK 17+.

### Desktop (JVM)
```powershell
.\gradlew.bat :composeApp:run
```

### Android
Build a debug APK:
```powershell
.\gradlew.bat :composeApp:assembleDebug
```
Or open the project in Android Studio / IntelliJ IDEA and run the `composeApp` configuration.

### iOS (macOS + Xcode required)
Open `iosApp/iosApp.xcodeproj` in Xcode (or run the iOS run configuration from Android Studio / Fleet on macOS).

### Tests
```powershell
.\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest
```
