# Native Android study companion

An independent Android project exploring **authorized** compatibility with Weaive's Latent study app. This is not an official Latent client. The current Android build is a local focus timer, not a social-network replica. It has no Apple hardware, emulator, account, network, or server dependency.

| Capability | Status |
| --- | --- |
| Native focus timer, pause, resume and local history | Implemented; see verification in PROGRESS.md |
| Latent sign-in, profile and real friend activity | Blocked: no verified authorized developer interface |
| Cloud session writes, media and bidirectional sync | Blocked: no verified write/upload contract |
| On-device timelapse | Not implemented |

## Build and test

Use JDK 17, Android SDK Platform 35, Android SDK Build-Tools 34.0.0 (AGP default), and Gradle 8.9. Set ANDROID_HOME to your installed SDK, and run from the repository root:

    ./gradlew --no-daemon :core:test :android:lintDebug :android:assembleDebug

For an already configured Gradle install, the equivalent is `gradle` with the same flags. The test suite runs on the JVM. No emulator is needed. To smoke-test on a physical Android device, install `android/build/outputs/apk/debug/android-debug.apk`. Start a session, pause/resume, close and reopen the app, then finish and check history. The debug APK is for local testing. See [physical smoke test instructions](docs/android-smoke-test.md).

[Interoperability matrix](research/interoperability.md) · [Architecture](ARCHITECTURE.md) · [Security](SECURITY.md) · [Progress](PROGRESS.md)
