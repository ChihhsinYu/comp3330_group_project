# NavEase (`COMP3330_Group_Project`)

**NavEase** is an accessibility-first navigation and obstacle-awareness Android application designed to help users, especially those with mobility or visual impairments, navigate more safely and confidently across Hong Kong.

- **Course:** COMP3330
- **Group:** Group 10
- **Team Members:** Bibi Hajirah (3036193578), Gupta Navya (3036344892), Kumar Tvesha Sanjay (3036065551), Yu Chih-Hsin (3036711447)

---

## Installation & Execution Instructions

### 1. Prerequisites
- **Android Studio:** Latest stable release (with Android SDK Platform **API 36** and Android SDK Build-Tools installed)
- **JDK:** JDK 17
- **Build Configuration:** AGP `8.9.1`, Kotlin `2.0`, Jetpack Compose BOM `2024.10.00`
- **Test / Demo Device:** An Android Emulator (e.g., API 34/36) or a physical Android device with **Location**, **Camera**, and **Internet** access enabled

### 2. Project Setup
1. **Clone or extract the repository** (`COMP3330_Group_Project`) to a local directory and open it in **Android Studio**.
2. **Configure `local.properties`:**
   - Ensure `local.properties` exists in the project root (do not commit machine-specific paths to Git).
   - Set `sdk.dir` to your local Android SDK path (use escaped backslashes or forward slashes on Windows), for example:
     ```properties
     sdk.dir=C\:\\Users\\<YourUsername>\\AppData\\Local\\Android\\Sdk
     ```
3. **Configure Firebase (`google-services.json`):**
   - Place `google-services.json` inside the `app/` directory.
   - Ensure the package name in Firebase matches the app's `applicationId`.
   - In the Firebase Console, enable **Anonymous Authentication** and create **Cloud Firestore** (test mode for development; configure production security rules before public release).
4. **Configure Map / Routing Keys (if applicable):**
   - *[Add any required MapTiler/MapLibre/Google Maps API key, style URL, or `gradle.properties` / environment variable instructions here, or remove this bullet if no key is needed.]*
5. **Verify `gradle.properties`:**
   - Confirm `android.useAndroidX=true` is set, and avoid mixing `alias(...)` and `id(...)` for the same Gradle plugin.

### 3. Build, Run & Test
1. **Sync Gradle:** Click **File > Sync Project with Gradle Files** (or the **Sync** toolbar icon) and wait for sync to finish.
2. **Run on Emulator or Device:** Select the `app` run configuration, choose your emulator or connected Android device, and click **Run (`▶`)**.
3. **Grant Runtime Permissions:** Allow **Camera**, **Location**, and any prompted permissions on first launch (and add/allow `SEND_SMS` if testing SOS SMS functionality).
4. **Run Unit Tests:** Run `./gradlew test` (or `.\gradlew.bat test` on Windows) or run test classes directly in Android Studio (such as `RoutingEngineTest`).

---

## Technical Reference

| Area | What It Does | Key Files | Key Tech | Notes |
|---|---|---|---|---|
| **Module 2: Obstacle Reporting** | Photo → ML Kit auto-tags → user confirms → Firestore upload | `ml/MlKitAnalyzer.kt`, `domain/TagSuggestionEngine.kt`, `ui/report/*`, `data/repository/ObstacleRepository.kt` | ML Kit `ObjectDetector` + `TextRecognizer` (Chinese), CameraX, Firestore | Parallel inference (both ML Kit models run at once). Text hits weighted `3` > object hits `2` for Top-1 accuracy. Retry-with-backoff for `≥98%` upload success. |
| **Module 3: Check-In** | Toggle 3 facilities + optional notes → aggregate across all users | `ui/checkin/*`, `data/model/CheckInRepository.kt` | Firestore, Compose `Switch`, `StateFlow` | Majority-vote (`≥50%`) rejects outliers. Native `Switch` supports TalkBack by default. |
| **Data Models** | Firestore document shapes | `data/model/Obstacle.kt`, `data/model/CheckIn.kt` | Kotlin data classes, `@DocumentId` | `@DocumentId` lets Firestore populate the `id` field automatically on read. |
| **TagSuggestionEngine** | Map ML Kit output → canonical tags | `domain/TagSuggestionEngine.kt` | Rule-based (no ML) | Chinese + English keyword maps. Edit here to add new obstacle types. |
| **Firestore Collections** | `obstacles`, `checkIns` | — | Cloud Firestore | Offline persistence enabled by default. Test mode is for development—add proper security rules before public deployment. |
| **Hilt Wiring** | Dependency injection for repositories, Firestore, and `Context` | `di/AppModule.kt`, `MyApplication.kt` | Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`) | Missing any of these three annotations causes a runtime crash on `hiltViewModel()`. |
| **Permissions** | Camera, location, internet (plus SMS for SOS) | `AndroidManifest.xml` | Runtime permission flow (CameraX for camera; FusedLocationProvider for location) | Add `SEND_SMS` in `AndroidManifest.xml` and request at runtime if using SMS SOS. |
| **Build Config** | AGP `8.9.1`, Kotlin `2.0`, Compose BOM `2024.10.00`, `compileSdk 36`, JDK 17 | `build.gradle.kts` (root + app), `gradle/libs.versions.toml`, `gradle.properties` | Gradle Version Catalogue | `android.useAndroidX=true` in `gradle.properties` is mandatory. Don't mix `alias(...)` and `id(...)` for the same plugin. |
| **Firebase** | Anonymous Auth + Cloud Firestore | `app/google-services.json`, Firebase Console setup | Firebase Auth, Cloud Firestore | Enable Anonymous Auth and Firestore in test mode; ensure `applicationId` matches Firebase config. |
| **Target Metrics** | Precision `≥85%`, Top-1 `≥75%`, upload success `≥98%` | — | — | Precision via curated dictionaries; Top-1 via text-weighted scoring; upload reliability via retry + Firestore offline queue. |
| **Known Gotchas** | Common pitfalls during development | — | — | (1) ML Kit `TextRecognizer` requires proper `InputImage` rotation. (2) Firestore `.get()` calls in coroutines should use `.await()`. (3) Compose `Switch` `onCheckedChange` receives `Boolean` directly. |

---

## App Trailer
Watch the trailer of **NavEase** and see its key features and accessibility workflows in action: https://connecthkuhk-my.sharepoint.com/:v:/g/personal/u3619357_connect_hku_hk/IQDOhZtLnJkaTLwAf0pm3mBEAXUYgXwnOyLOkS4dRhhqcPU?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&e=5FraMl

---

## Credits & Acknowledgements
- **Map Data & Mapping:** Map data © OpenStreetMap contributors / MapTiler / MapLibre
- **On-Device Machine Learning:** Google ML Kit (Object Detection & Text Recognition)
