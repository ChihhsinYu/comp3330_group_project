# Voice-Guided Walking Mode & Haptic Alerts — Testing Checklist

Tracks what to verify for Navya's module (`feature/navya-voice-haptics`) once the app builds.
Check items off as they're tested in Android Studio. Add new items as new pieces get built.

## Blocked on (team-wide, not module-specific)
- [ ] `google-services.json` added to `app/` (get from whoever set up Firebase)
- [ ] `androidx.core` version conflict resolved in `gradle/libs.versions.toml` (needs compileSdk 37 / AGP 9.1+, or a pinned older `androidx.core` version)

## Piece 1 — SOS Button
Files: `SosHelper.kt`, `LocationTracker.kt`, `EmergencyContactStore.kt`, `SosViewModel.kt`, `SosScreen.kt`, `SosFragment.kt`, `MainActivity.kt`

- [ ] Tapping "SOS" in bottom nav loads the SOS screen (contact field + red SOS button)
- [ ] First SOS tap triggers the location permission dialog
- [ ] Granting permission → SMS app opens, pre-addressed to the entered number
- [ ] SMS body contains a Google Maps link that resolves to the mocked/real location
- [ ] Tapping SOS with an empty contact field shows an inline error, no crash, no intent launched
- [ ] Denying location permission — currently does nothing silently; **decide if this needs a visible message**
- [ ] Closing and reopening the SOS screen keeps the previously saved contact number (SharedPreferences persistence)
- [ ] Rotate device / config change while on SOS screen doesn't lose entered-but-unsaved contact text

## Piece 2 — Voice & Haptic Managers
Files: `VoiceGuidanceManager.kt`, `HapticManager.kt`

Not wired into any screen yet — needs a manual test harness or wiring into Piece 4 to verify on-device.
- [ ] `VoiceGuidanceManager.speak()` reads text aloud via TTS
- [ ] Calling `speak()` before TTS finishes initializing doesn't drop the utterance (tests the pending-queue logic)
- [ ] `shutdown()` doesn't crash if called before TTS ever finished initializing
- [ ] `HapticManager.play()` produces 3 distinguishable vibration patterns (TURN_APPROACHING / ARRIVAL / OBSTACLE_NEARBY) on a real device (emulator vibration is unreliable — test on physical hardware)
- [ ] No crash on a device with no vibrator hardware (`vibrator.hasVibrator()` guard)

## Piece 3 — Alert Mode Setting
Files: `AlertMode.kt`, `AlertModeSettings.kt`, `AlertModeSelector.kt`

**Not wired into a screen yet** — no Settings slot exists in the bottom nav (only Map / Obstacle / SOS).
Needs a decision: add to the SOS screen as a section, or add a new nav tab. Discuss with team.
- [ ] Once placed: selecting a mode updates the UI immediately (persisted via `AlertModeSettings`)
- [ ] Mode persists across app restarts
- [ ] TalkBack announces each option correctly (content descriptions include "selected" state)

## Piece 4 — Walking-Guidance Loop (not started)
Blocked on: `RoutingEngine` only returns `List<LatLng>` (a raw polyline), no per-step instruction
text. Needs the routing owner (per the plan: Bibi) to confirm/provide a step-level data shape
before this can be built against real data — see `RouteStep.kt` placeholder proposal once added.

- [ ] (TBD once step data contract is agreed)
