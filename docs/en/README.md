# QRchat

🇬🇧 **English** · 🇷🇺 [Русский](../ru/README.md)

**Version: 0.1**

An Android messenger that works **without its own server**. You meet a person by showing each other QR codes, and after that you talk **directly phone ↔ phone** (WebRTC). Your conversations are stored only on your devices.

> Status: work in progress. This repository contains the Android app. Contribution terms are in [CONTRIBUTING.md](CONTRIBUTING.md).

## A note from the author
QRchat is **my first project**. I am learning as I go, so you may find mistakes, rough edges and unusual solutions in the code. Feedback, bug reports and ideas are very welcome — please be kind.

## Features
- Connect with a QR code (camera) or a text code — no registration, no accounts
- Text formatting: hidden text (spoiler), bold, italic, monospace, strikethrough, underline, quote, link, colour
- Replies, edit and delete messages, forwarding, pinning, reactions
- Scheduled messages (send at a chosen time)
- "Saved messages" with tags
- Profile: name, surname, nickname, tag, bio, birth date, links, several avatars (photo, GIF, short video), avatar viewer with zoom
- Emoji status and a background emoji for the profile
- Chat wallpapers (colour or your own picture), themes and per-element colours
- App password, auto-delete of messages, block list
- Backup and restore
- New Year decoration: garland and falling snow (switched on separately)

## How it works
1. Phone A shows a QR code containing short connection data (session keys and network addresses).
2. Phone B scans it and shows its own reply QR code.
3. Phone A scans the reply. A direct WebRTC DataChannel connection is established and the chat opens.
4. From then on messages go directly between the phones. There is no relay server for messages.

A public **STUN server** helps the phones learn their external addresses (default `stun:stun.l.google.com:19302`, can be changed in settings). Messages never pass through STUN; it only tells a phone its external address. Format details: [docs/PROTOCOL.md](PROTOCOL.md).

## What is used

| Component | Purpose | License |
|---|---|---|
| Kotlin | app language | Apache-2.0 |
| Jetpack Compose (UI, Foundation, Animation, Material 3) | the whole interface | Apache-2.0 |
| AndroidX Activity / Lifecycle / Core | lifecycle, window, system features | Apache-2.0 |
| Kotlin Coroutines | background tasks | Apache-2.0 |
| Stream WebRTC Android 1.1.1 (`io.getstream:stream-webrtc-android`, package `org.webrtc`) | direct connection and data channel | Apache-2.0 (Stream wrapper) / BSD-3-Clause (WebRTC) |
| ZXing core 3.5.3 (`com.google.zxing:core`) | QR code generation | Apache-2.0 |
| zxing-android-embedded 4.3.0 (`com.journeyapps`) | camera QR scanning | Apache-2.0 |
| Public STUN server (Google by default) | learn the phone's external address | third-party service |

All versions are in `app/build.gradle.kts` and `gradle/libs.versions.toml`. Core tools and libraries: `gradle/libs.versions.toml` (Android Gradle Plugin 9.5.3, Kotlin 2.2.10, Compose BOM 2026.02.01, Activity Compose 1.13.0, Core KTX 1.19.1, Lifecycle 2.6.1); the rest are in `app/build.gradle.kts`. Full list: [THIRD_PARTY.md](THIRD_PARTY.md).

## Data and privacy
- All data (chats, profile, avatars, wallpapers, settings) is stored **only on the device**, in the app's private folder.
- The project has no server and no accounts. Messages are sent directly and encrypted by WebRTC (DTLS).
- The only outside requests go to the STUN server (your IP address is visible to it).
- Backups are created manually by the user and contain their chats: keep them as safe as the chats themselves.

## Android permissions
- `CAMERA` — scanning QR codes (requested on first scan); the camera is optional, the app also works with text codes
- `INTERNET` and `ACCESS_NETWORK_STATE` — connection and network-change detection
- Photos for avatars are picked through the system picker; no separate gallery permission is needed

See `AndroidManifest.xml` for the full list.

## Code structure
```
app/src/main/java/com/example/qrchat/
├── MainActivity.kt   # UI (Jetpack Compose): screens, dialogs, styling
└── P2PManager.kt     # WebRTC connection, protocol, chat and settings storage
```

## Build
1. Install the latest stable **Android Studio**. Gradle 9.6.0 (via the wrapper) and JDK 25 for the Gradle daemon are downloaded automatically on the first sync, so internet access is required.
2. Open the project folder in Android Studio and wait for Gradle sync.
3. Run the `app` configuration on a device or emulator. Or build from the command line: `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`).
4. To test a connection you need two devices with internet access.

Minimum Android version: **8.0 (API 26)**; compile and target SDK: 37. Set in `app/build.gradle.kts`.

## What is (and is not) in the repository
In the repository: source code, resources, Gradle files, documentation. **Not** stored: personal Android Studio settings, build folders, ready APK/AAB files, signing keys and any passwords (see `.gitignore`).

## Developers
See [CONTRIBUTORS.md](../../CONTRIBUTORS.md). Contributors add their own names there.

## Contributing
Before sending a Pull Request read [CONTRIBUTING.md](CONTRIBUTING.md): it sets out the terms for transferring rights to the code you contribute.

## License
All rights reserved. Rights to the code belong to the project owner; see the [LICENSE](../../LICENSE) file. Contributions are accepted on the terms of [CONTRIBUTING.md](CONTRIBUTING.md).
