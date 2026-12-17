# IUFYE Android

Native Android client for the existing IUFYE project. This is the Android app module, not a separate web wrapper.

## Open locally

1. Install Android Studio and JDK 17.
2. Open the `android/` folder in Android Studio.
3. Let Android Studio install the Android SDK 35 platform and sync Gradle.
4. Run the `app` configuration on an emulator or a connected Android phone.

## Local-first milestone

The current app is a native Kotlin + Jetpack Compose prototype. It now includes:

- Telegram-inspired dark chat list and bottom navigation.
- Local search through chat names.
- Opening a conversation and composing messages.
- Local message history and chat list persisted on the device with Android SharedPreferences.
- Creating a new local conversation.
- A contacts preview that can start a local conversation.
- Settings screen and basic local notification preference control.

All chats and messages created in this milestone stay on the same device. They are not delivered to another person, synchronized, encrypted end-to-end, or backed up to the IUFYE server.

## Not implemented yet

- Registration, login, account recovery, and server-side sessions.
- Real contact/user search.
- Network message delivery and synchronization.
- Group membership and server-managed groups.
- Media/file/voice uploads.
- Calls and push notifications.
- End-to-end encryption.

These features will be integrated with the existing IUFYE Express + Socket.IO + PostgreSQL backend. The Android app must never contain database credentials, private signing secrets, or server service-role keys.

## Build status

The source has been updated in the `feature/android-native` branch. A successful Android/Gradle build has not yet been verified in this environment. Verify Gradle sync and build in Android Studio before treating an APK as installable.
