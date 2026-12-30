# New Year Countdown 2027 – The Grand Celebration

A native Android (Kotlin + Jetpack Compose + OpenGL ES 2.0/3.0) offline-first celebration app built with a premium black-and-gold aesthetic, real-time 3D particle fireworks, cylindrical rolling odometer date & countdown drums, and synthesized spatial audio.

## Key Features

- **Live Device-Synchronized Date & Time Engine**: Reads device clock and timezone dynamically, targeting **January 1, 2027 – 00:00:00** in the active `ZoneId` with live `ACTION_TIMEZONE_CHANGED`, `ACTION_TIME_CHANGED`, and `ACTION_DATE_CHANGED` broadcast handling.
- **3D Mechanical Rolling Date Drum**: Independent cylindrical odometer wheels for **DAY | DATE | MONTH | YEAR** (`WED 30 DEC 2026` → `THU 31 DEC 2026` → `FRI 01 JAN 2027`) with perspective `cameraDistance`, curved vignette shading, metallic gold trim, and smooth detent easing.
- **3D Rolling Countdown Odometer**: Black-glass glowing-gold-bordered panel with independent digit drums for **DAYS | HOURS | MINUTES | SECONDS**.
- **Real-Time OpenGL ES Fireworks Engine**: 10 firework types (rocket launches, golden aerials, chrysanthemums, peonies, willows, 3D tilted rings, crackling bursts, multicolor concentric shells, golden ground fountains, and choreographed grand finale) plus drifting smoke, additive bloom, twinkling stars, dynamic sky flash illumination, shimmering water reflections, and tumbling 3D confetti.
- **Automatic Celebration Timeline**: Ambient countdown → Excitement buildup → Final minute → Final 10 seconds with chimes → Automatic midnight Grand Finale transition → Ongoing celebration.
- **Original Offline Audio System**: Synthesized HD WAV assets (`res/raw/`) with separate Master, Music, and Fireworks volumes, individual SFX toggles (rockets, explosions, crackle), smooth fade-in/out, Mute/Unmute, and Android `AudioFocus` handling.
- **3 Complete Screens**:
  - **Home**: Live clock, crown, glowing `2027`, rolling countdown & date drums, architectural skyline with reflections, theme picker sheet, audio mixer sheet, settings shortcut, Share intent, and Celebration launch button.
  - **Celebration**: Fullscreen fireworks, golden fountains, confetti, crimson `Welcome 2027!` ribbon, crowd skyline, Pause/Resume, Replay, Sound On/Off, and immersive Fullscreen mode.
  - **Settings**: Graphics Quality (`LOW` / `MEDIUM` / `HIGH`), Fireworks Palette, full Audio mixer, Screen Orientation, Fullscreen, Keep Screen Awake, Skyline toggle, and live Timezone readout.

## Tech Stack

- **Language**: Kotlin 2.0.21
- **UI**: Jetpack Compose (BOM 2024.10.01) + Material 3
- **3D Graphics**: OpenGL ES 2.0/3.0 (`GLSurfaceView` + custom GLSL shaders)
- **Typography**: Bundled offline Google Fonts (`Great Vibes`, `Cinzel`, `Montserrat`)
- **Compatibility**: Android 10 (API 29) through Android 15 (API 35)
- **Persistence**: Offline-first `SharedPreferences` + `StateFlow`

## Build Instructions

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build signed Release APK & AAB (requires keystore.properties or KEYSTORE_* env vars)
./gradlew assembleRelease bundleRelease

# Verify APK signature
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```

### Release Signing Configuration

Create a `keystore.properties` file in the project root (ignored by git):

```properties
storeFile=/path/to/your/release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```
