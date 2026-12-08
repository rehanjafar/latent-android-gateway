# Security and privacy

- The packaged Android manifest requests no Internet, camera, microphone or contact permission. AndroidX contributes an app-scoped signature permission for its non-exported receivers. No telemetry, login form, network clients, credentials or third-party data are included.
- The local snapshot lives in app-private storage; Android backup is disabled. App-private storage is not a claim of cryptographic protection against a rooted device. Future session credentials require a separate Keystore-backed design and expiry/revocation policy.
- Local subject labels are bounded and history is capped. Saving writes a versioned snapshot atomically. If data cannot be read, the app blocks edits rather than silently overwriting it.
- A future partner adapter must enforce least privilege, trust platform TLS validation, avoid writing tokens to logs, and preserve server-side audience rules. Future camera capture must be explicitly enabled and local until sharing is confirmed.
- Please discuss private security reports with the repository owner before sharing them publicly.
