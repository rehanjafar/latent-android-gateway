# Architecture

The Android screen depends on a pure Kotlin focus-session reducer and a local snapshot store. The reducer is independent of Android and receives elapsed monotonic time from the UI. The Android app stores a versioned snapshot atomically in app-private storage. Leaving the screen pauses the timer; after an abrupt termination, the next launch restores the last saved duration paused rather than inferring unobserved time. The active duration is checkpointed every five seconds.

A typed integration boundary advertises availability without accepting account credentials. The disconnected adapter performs no work and never invents data. Future adapters must be versioned to documented provider capabilities, starting at signed-in profile and a read-only shared activity feed. APIs should be directly accessed by the Android client if the provider supports a public mobile client. Server-side secrets, if a partner pilot requires them, must never ship in the APK; a gateway is not part of this milestone.

No emulator, Apple device, scheduled background worker, network permission, or paid infrastructure is used by the current app.
