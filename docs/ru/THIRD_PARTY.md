# Сторонние компоненты

🇬🇧 [English](../en/THIRD_PARTY.md) · 🇷🇺 **Русский**

Приложение использует открытые библиотеки. Их авторские права и лицензии остаются за их авторами; правила для участников из CONTRIBUTING.md на эти библиотеки не распространяются.

| Компонент | Автор | Лицензия |
|---|---|---|
| Kotlin и Kotlin Coroutines | JetBrains | Apache-2.0 |
| Android Jetpack: Compose, Activity, Lifecycle, Core | Google / AOSP | Apache-2.0 |
| Stream WebRTC Android 1.1.1 (`io.getstream:stream-webrtc-android`, сборка Google WebRTC) | GetStream, Google и авторы WebRTC | Apache-2.0 (обёртка Stream), BSD-3-Clause (WebRTC) |
| ZXing core 3.5.3 | ZXing authors | Apache-2.0 |
| zxing-android-embedded 4.3.0 | JourneyApps | Apache-2.0 |

Версии (из `gradle/libs.versions.toml`): Android Gradle Plugin 9.5.3, Kotlin 2.2.10, Compose BOM 2026.02.01, Activity Compose 1.13.0, Core KTX 1.19.1, Lifecycle Runtime KTX 2.6.1. Библиотеки WebRTC и ZXing объявлены прямо в `app/build.gradle.kts`.

## Инструменты сборки
- Gradle 9.6.0 (Gradle Wrapper, Apache-2.0)
- Плагин Foojay Toolchains resolver 1.0.0 (скачивает JDK для службы Gradle)

## Внешние сервисы
- Публичный STUN-сервер `stun.l.google.com:19302` (по умолчанию) — используется только для определения внешнего адреса. Адрес можно заменить в настройках.
