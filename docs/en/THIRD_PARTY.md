# Third-party components

🇬🇧 **English** · 🇷🇺 [Русский](../ru/THIRD_PARTY.md)

The app uses open-source libraries. Their copyright and licenses remain with their authors; the contributor rules in CONTRIBUTING.md do not apply to these libraries.

| Component | Author | License |
|---|---|---|
| Kotlin and Kotlin Coroutines | JetBrains | Apache-2.0 |
| Android Jetpack: Compose, Activity, Lifecycle, Core | Google / AOSP | Apache-2.0 |
| Stream WebRTC Android 1.1.1 (`io.getstream:stream-webrtc-android`, a build of Google WebRTC) | GetStream, Google and WebRTC authors | Apache-2.0 (Stream wrapper), BSD-3-Clause (WebRTC) |
| ZXing core 3.5.3 | ZXing authors | Apache-2.0 |
| zxing-android-embedded 4.3.0 | JourneyApps | Apache-2.0 |

Versions (from `gradle/libs.versions.toml`): Android Gradle Plugin 9.5.3, Kotlin 2.2.10, Compose BOM 2026.02.01, Activity Compose 1.13.0, Core KTX 1.19.1, Lifecycle Runtime KTX 2.6.1. The WebRTC and ZXing libraries are declared directly in `app/build.gradle.kts`.

## Build tools
- Gradle 9.6.0 (Gradle Wrapper, Apache-2.0)
- Foojay Toolchains resolver plugin 1.0.0 (downloads the JDK for the Gradle daemon)

## External services
- Public STUN server `stun.l.google.com:19302` (default) — used only to learn the external address. The address can be replaced in settings.
