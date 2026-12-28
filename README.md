# RetroDroid iOS v0.1 (Android Studio project)

Independent Android app prototype for researching older iOS firmware. Supports a version selector (iOS 15 or 16), Android device info, and Android system file picker for a local IPSW. It **does not** run iOS, unpack firmware, or flash anything.

## Build
Open this folder in Android Studio with Android SDK 35 and JDK 17, sync Gradle, then Build > Build APK(s). The resulting debug APK is typically under `app/build/outputs/apk/debug/`. No Gradle wrapper or Android SDK binaries are bundled.

## Future integration
Study https://github.com/tiann/iDroid and its architecture, licensing, and firmware preparation. Actual older iOS support requires a compatible runtime, firmware preparation, and extensive testing. Do not redistribute Apple firmware. If adapting iDroid code, comply with GPL-3.0-or-later and use a different name/icon as required by its trademark terms.

This project has not been compiled or tested on an Android device.
