# New Year Countdown 2027 – The Grand Celebration (v1.1.0)

A native Android (Kotlin + Jetpack Compose + OpenGL ES 2.0/3.0 true 3D perspective engine) offline-first celebration app with **real studio-recorded fireworks audio & orchestral/piano music**, an **emotional Farewell 2026 tribute with interactive 3D Memory Lanterns**, and **smooth 40 / 60 FPS real 3D animations**.

## What's New in v1.1.0

- **100% Real Recorded Audio & Music (44.1 kHz Stereo)**: Replaced all synthesized placeholder sounds with real, loudness-normalized recordings:
  - **Fireworks & Bells SFX**: Rocket whistles, whooshes, deep multi-burst aerial booms, golden bangs, finale barrage, crackling pops, shimmering countdown chime, deep cathedral midnight bell, and magic lantern sparkle glitter (Mixkit royalty-free).
  - **3 Real Selectable Music Soundtracks**:
    - *Auto Mood* — Emotional piano for Home & Farewell 2026, seamlessly crossfading into triumphant orchestral score on Celebration/Midnight.
    - *Piano Reflections (2026)* — Real studio emotional piano & strings (Mixkit).
    - *Dreaming Big (2027)* — Real triumphant orchestral film score (Mixkit).
    - *Auld Lang Syne (Live Band)* — Real Public Domain recording by the **U.S. Army Band** (Wikimedia Commons).
- **Emotional Farewell 2026 Tribute & 3D Memory Lanterns**:
  - Dedicated **Farewell 2026** screen with 4 heartfelt chapters (English / Hinglish / Both) about gratitude, people who stayed, letting go, and welcoming 2027.
  - Rotating emotional whispers right on the Home screen and `"Thank you, 2026..."` during the final 10 seconds.
  - **Release a 2026 Memory Lantern**: Write a personal thank-you or prayer (or tap a preset), play the real sparkle glitter chime, and launch a warm glowing **3D golden sky lantern** into the 2027 night sky. Saved offline!
- **True 3D OpenGL ES Perspective Engine & 40 / 60 FPS Pacing**:
  - Real `Matrix.frustumM` + `Matrix.setLookAtM` 3D perspective camera with gentle breathing orbital parallax.
  - New true 3D firework geometries: **3D Parametric Heart**, **3D Double-Helix Spiral**, **3D Golden 5-Point Star**, and **Dual Orthogonal Tilted Saturn Rings**.
  - **3D Glowing Paper Sky Lanterns** with custom candle-core shader and drifting golden embers.
  - **3D Orbiting Golden Crown Halo** ring around `2027` in Celebration mode + 3D gentle parallax breathing on the hero UI.
  - Selectable **40 FPS / 60 FPS** target frame rate (`Surface.setFrameRate` + nanosecond frame pacing) and optional **Live FPS counter badge**.

## Audio Credits

- Fireworks, rocket whistles, crackle, countdown chime, midnight church bell, sparkle glitter, *Piano Reflections*, and *Dreaming Big*: **Mixkit** (Free Sound Effects / Free Stock Music License).
- *Auld Lang Syne*: Performed by the **United States Army Band**, sourced from Wikimedia Commons (**Public Domain**).

## Build Instructions

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug assembleRelease bundleRelease
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```
