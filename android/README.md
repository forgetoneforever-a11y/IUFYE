# IUFYE Android

Native Android client built with Kotlin and Jetpack Compose.

## Requirements

- Android Studio (current stable)
- JDK 17
- Android SDK 35

## Open and run

Open the `android/` directory in Android Studio, allow Gradle sync, then run the `app` configuration on an emulator or Android device.

## Current status: 0.1.0 foundation

- Native Android Gradle project
- Jetpack Compose dark Telegram-inspired shell
- Chat list with local demo entries
- Local chat search
- Placeholder contacts and settings tabs
- Conversation screen shell

## Not connected yet

The current UI uses local demonstration data. It does not yet authenticate users, send network messages, upload media, or receive push notifications. Those features will be implemented against the existing IUFYE Express + Socket.IO + PostgreSQL backend. Never put database passwords, service-role keys, or private API secrets in the Android app.

## Planned implementation order

1. Backend schema, authentication, and authorization.
2. Android sign-up/login and session persistence.
3. Conversations and persistent message history.
4. Socket.IO real-time delivery and read receipts.
5. Media uploads and voice messages.
6. Push notifications, groups, privacy controls, and hardening.
