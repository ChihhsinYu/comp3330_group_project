# COMP3330_Group_Project

Hi, quick reference from Tvesha; (please add/edit as per your parts before submission)

# NavEase — Technical Reference

| Area | What It Does | Key Files | Key Tech | Notes |
|---|---|---|---|---|
| **Module 2: Obstacle Reporting** | Photo → ML Kit auto-tags → user confirms → Firestore upload | `ml/MlKitAnalyzer.kt`, `domain/TagSuggestionEngine.kt`, `ui/report/*`, `data/repository/ObstacleRepository.kt` | ML Kit ObjectDetector + TextRecognizer (Chinese), CameraX, Firestore | Parallel inference (both ML Kit models run at once). Text hits weighted 3 > object hits 2 for Top-1 accuracy. Retry-3-backoff for ≥98% upload success |
| **Module 3: Check-In** | Toggle 3 facilities + optional notes → aggregate across all users | `ui/checkin/*`, `data/model/CheckInRepository.kt` | Firestore, Compose Switch, StateFlow | Majority-vote (≥50%) rejects outliers. Native Switch = TalkBack by default |
| **Data Models** | Firestore document shapes | `data/model/Obstacle.kt`, `data/model/CheckIn.kt` | Kotlin data classes, `@DocumentId` | `@DocumentId` lets Firestore populate the id field automatically on read |
| **TagSuggestionEngine** | Map ML Kit output → canonical tags | `domain/TagSuggestionEngine.kt` | Rule-based (no ML) | Chinese + English keyword maps. Edit here to add new obstacle types |
| **Firestore Collections** | `obstacles`, `checkIns` | — | Firestore | Offline persistence enabled by default. Test mode for development — must write rules before public deploy |
| **Hilt Wiring** | DI for repositories, Firestore, Context | `di/AppModule.kt`, `MyApplication.kt` | Hilt `@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel` | Missing any of these three annotations = runtime crash on `hiltViewModel()` |
| **Permissions** | Camera, location, internet | `AndroidManifest.xml` | Runtime permission flow (CameraX requests camera; FusedLocationProvider requests location) | Add `SEND_SMS` for SOS feature |
| **Build Config** | AGP 8.9.1, Kotlin 2.0, Compose BOM 2024.10.00, compileSdk 36, JDK 17 | `build.gradle.kts` (root + app), `gradle/libs.versions.toml`, `gradle.properties` | Version catalogue | `android.useAndroidX=true` in `gradle.properties` is mandatory. Don't mix `alias(...)` and `id(...)` for the same plugin |
| **Firebase** | Auth (anonymous) + Firestore | `google-services.json` in `app/`, Firebase Console setup | — | Must enable Anonymous Auth AND create Firestore in test mode. Package name in Firebase must match `applicationId` |
| **Metrics to Hit** | Precision ≥85%, Top-1 ≥75%, upload ≥98% | — | — | Precision = curated dictionaries. Top-1 = text-weighted scoring. Upload = retry + Firestore offline queue |
| **Known Gotchas** | — | — | — | (1) ML Kit TextRecognizer needs `InputImage` rotation. (2) Firestore queries with `.get()` need `.await()` inside coroutines. (3) `Switch` `onCheckedChange` passes `Boolean`, not the new value directly |
