# Physical Android smoke test

Use Android 8.0 (API 26) or newer. No emulator, iOS device, account or network is needed.

1. Check the development APK hash against the supplied SHA-256 before opening it. With USB debugging already enabled on a trusted Android device, run `adb install android/build/outputs/apk/debug/android-debug.apk`. Do not grant camera, microphone or contacts; the app should not request them.
2. Open Focus Companion in airplane mode. It should show no history and state that no Latent connection is configured.
3. Start a session tagged **Calculus**. Let it run for at least five seconds, then pause. Verify time stops; resume and verify paused time was not added.
4. Leave the app. On return, check that the session is paused and the clock did not include time in the background.
5. Make another checkpoint, stop the application, and reopen it. The recovered session should remain paused with the last stored duration. After abrupt termination, up to five seconds since the last checkpoint may be missing.
6. Finish the session. Check that the tag, duration, and date appear exactly once in local history after reopening.
7. Use system dark mode, a large font setting, and TalkBack to review startup, controls, confirmation and history. Do not describe these checks as passed until performed on hardware.

Uninstalling removes local sessions. This test does not exercise Latent sign-in, friend data, camera capture or any external synchronization.
