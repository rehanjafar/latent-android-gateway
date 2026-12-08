# Latent interoperability evidence

Reviewed December 7, 2026 (Toronto). Scope: official public sources. No requests were made to private APIs, no app traffic was intercepted, and no accounts or credentials were used.

## Verified sources

- [Latent product site](https://trylatent.co/): only an iPhone app is advertised; no Android client is available per the FAQ. Public descriptions cover cloud session history, visibility, group activity, tags, statistics and recordings.
- [Official App Store listing](https://apps.apple.com/us/app/latent-focus-timelapse/id6788947658): release notes describe email one-time codes, invite links, group and direct messages, reactions, comments, edit tools and app notifications. A first-party sign-in flow is not evidence that it supports third-party clients.
- [Privacy policy](https://trylatent.co/privacy): describes cloud storage/use and explicitly names Firebase for optional phone verification used in friend discovery. It does not document a third-party login grant or a public API. Cloud stack, API host, Supabase data/auth usage, Cloudflare media usage, third-party Google or Apple OAuth, application identifier restrictions, and device attestation remain **unverified**. Platform-agnostic vendors do not imply project access.
- [Terms](https://trylatent.co/terms), sections 3 and 15: describe limited use, restrict reverse engineering and unauthorized access, and specify Apple device constraints for the App Store app. Do not treat terms for the official client as a developer agreement or attempt to reproduce private client protocols.

## Feature matrix

“Blocked” means no authorized interface was verified in the sources checked. It does not mean a partner API cannot exist.

| Capability | Public product evidence | Requirement for legitimate Android integration | Decision |
| --- | --- | --- | --- |
| Existing account sign-in | Email code; optional Firebase phone verification separately | Developer-issued Android client registration and documented mobile grant; refresh/revoke contract | Blocked |
| Account profile and settings | Profile, edit settings, discoverability | Authenticated self-profile read and scoped updates | Blocked |
| Friend relationships and invites | Friends, contact matching, invite links | Documented relationship listing/acceptance and invite flow; preserve opt-outs | Blocked |
| Live activity and friend feed | Feed, live session status, shared clips | Scoped, paginated feed with server-side visibility rules | Blocked |
| Groups and group activity | Groups and weekly group statistics | Read scopes and role-aware membership contract | Blocked |
| Study timer and local history | Timer, tags, pause and tracking | None for standalone local functionality; no equivalence to server rules claimed | Implemented locally |
| Session write, edit and delete | Cloud session history and share controls | Documented create including idempotency, explicit visibility, deletion and conflict handling | Blocked |
| Record and edit timelapse | Camera, cloud timelapses and editors | None for standalone camera and export; media access and upload API for interoperability | Local capture planned; sync blocked |
| Download/view friends’ media | Friends' visible sessions and clips | Authorized short-lived media URLs, audience enforcement, expiry and retention | Blocked |
| Comments, reactions and nudges | Kudos, comments and nudges | Documented write scopes, rate controls and safety/report flows | Blocked |
| Direct and group messages | In-app messaging | Scoped read/write, pagination, block and delete semantics | Blocked |
| Push and live updates | Native notifications and live activity | Official registration and event feed; Android push channel support | Blocked |
| Statistics, streaks and leaderboards | Activity history, streaks and group totals | Server definitions, timezone and sharing rules; local stats can be computed independently | Remote blocked; local stats planned |
| Cross-device bidirectional sync | First-party cloud history | Authorized test tenant and read/write contracts; provider must verify official-client visibility if no iPhone test | Blocked |

## First integration gate

Request written authorization and documentation from Weaive for a test client. Start with read-only test accounts: sign in through the approved flow, read self profile, then retrieve one mutually authorized friend's actual activity. Verify that authorization filters hide a non-shared session. Capture only redacted test logs. Defer remote writes and media until separate scoped contracts exist.

No backend emulation, app impersonation, private endpoint guessing, or synthetic friend data in the application. A gateway server cannot manufacture authorization.

## Vendor capabilities are not service authorization

- [Supabase Auth](https://supabase.com/docs/guides/auth) supports multiple sign-in methods; even if used by the product, it does not authorize a third-party application against an existing project.
- [Firebase Android phone auth](https://firebase.google.com/docs/auth/android/phone-auth) documents Android-specific setup and app verification. This does not establish how Latent handles account sign-in or prove it uses any particular integrity check.
- [Cloudflare R2 presigned URLs](https://developers.cloudflare.com/r2/api/s3/presigned-urls/) are a potential partner-issued media design, not evidence that Latent uses R2 or permits third-party access.
- [Android Credential Manager](https://developer.android.com/identity/sign-in/credential-manager) illustrates Android sign-in support. A provider-supported client and callback are still needed; do not reuse another application's credentials or identifiers.
