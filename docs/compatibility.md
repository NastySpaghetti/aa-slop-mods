# Compatibility and evidence

The published prerelease is the clean archived **0.2-rc9 / code 11** at `3aae746`. See [the release assessment](release-assessment.md), [exact rc9 runtime validation](rc9-runtime-validation.md), and [acceptance audit](acceptance-audit.md). Core H/V/controller/glyph/no-Back/reconnect checks pass on all three exact supported artifacts. Current-framework host-GPU stable/beta startup and the bounded current-byte media/notification/game cases are recorded separately. Native game rotation-only Back access, intentional initialization-abort failures, remaining optional combinations and hardware-dependent behavior remain open.

The following rc6 checkpoint and most per-feature observations are historical. They retain their original source identities; current rc9 rows are explicitly labeled. Earlier software-rendered failures remain evidence, while later host-GPU successes do not establish that graphics alone caused those failures. No universal cold-start, audio or hardware certification is claimed.

Historical checkpoint: **0.2-rc6 / 8**, frozen source `51fb05b`. Its clean-checkout build passes 37 JVM tests, both assemblies and release vital lint; 32 evidence/glyph fixtures and actionlint pass separately. Exact archived-byte horizontal/vertical rail, rendered glyphs, controller activation, independent setup placement and immediate reconnect pass on all three profiles. Beta also passes a fifteen-minute observation and post-soak reconnect. See [current candidate validation](candidate-validation.md) for precise identities, no-Back navigation, mixed-framework qualifications and retained startup/GNSS failures.

The per-feature table below includes earlier source checkpoints. Their observations retain their own identities in testing.md; they are not automatically repeated rc6 behavior or a claim that every optional feature works on every head unit. API 34 snapshot rendering recovers, but its placement subcheck lacks independent WM evidence. API 36 snapshot and clean unattended startup remain unverified.

## Development 0.3.0 profile boundary

The development selector retains the exact 17.6 and 18.2 artifacts below and replaces the daily beta with **18.3.665004-release / 183665004**, base SHA-256 `9f05c25427842b0aed6527fd5059a87e44e7dff07b25e0fe642d21e37f631b3a`. The beta digest is rejected by this development build. The new compatibility regression covers that boundary; bounded local release runtime checks have passed with the qualifications in the current validation record. Do not apply historical beta results to the new release. See the [release comparison and current trial](research/aa-18.3-release-comparison.md).

## Published rc9 accepted artifacts

| Android Auto | Base APK SHA-256 | Scope |
| --- | --- | --- |
| 18.2.664624-release / 182664624 | `978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934` | Frozen latest stable target identified at kickoff; ARM64, Android 12L+ |
| 17.6.663454-release / 176663454 | `fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc` | Retained legacy artifact; regression work recorded separately |
| 18.3.165004-release.daily / 183165004 | `b74c3ca57ef47814d9d5f8206a4b5c2eba1603e39b4745e389c87b95cfb2b86e` | User-supplied ARM64 / Android 12L+ beta; independent mappings and runtime evidence |
| Any other digest | Rejected | No speculative obfuscated hooks |

## AA 18.2 runtime coverage

Primary runtime: rooted API 36 Google APIs x86_64 VM with ARM64 translation, Magisk 29, Vector 2.2-3080, DHU 2.0. Local screenshots and raw logs are excluded from Git; sanitized contracts and observations are tracked. Earlier checkpoints in testing.md are chronological and may be superseded by later observations.

| Feature | Evidence | Remaining limit |
| --- | --- | --- |
| Exact identity and flag overrides | Five accessors register across five AA processes; Boolean/Long/Double callbacks execute | Arbitrary user overrides and all flag names not exhaustively tested |
| Phone Apps / launcher tabs | Phone Apps appears and Clock launches | Current-source API 36 repeat retains all three tabs, with GameSnacks in Entertainment and Clock/Chrome in Phone Apps; more installed apps remain untested |
| Native rail / sizing / pins | Clock renders with rail; 130% gives 260 dpi; Clock/Chrome pin order visible | Toggle-off and additional apps |
| Car app declarations | Declared media fixture appears in optimized grid; undeclared counterpart absent | More declarations/categories; negative result is fixture-specific |
| Startup / autoplay | Direct launcher startup and opt-out callbacks observed | All restored-session cases |
| Open apps / recents | Empty and populated screens, newest-first order, switching, single close and close-all observed | Media reconnect cases |
| Phone head unit | Local socket, pinned TLS, rendered dashboard, touch, repeated start/stop | Physical USB, audio and long-duration stability |
| Shutdown race | Exact observed worker NPE handled without terminating projection; two classifier tests pass | Other failures remain visible |
| Frame-rate cap | Exact rc9 stable, same60fps DHU offering: Lighter OFF configures CCodec60fps; restored ON invokes cap and configures30fps. Only lighter differs in saved preferences | Actual encoded-frame cadence, power/thermal response and physical decoder throughput remain unmeasured |
| Resolution preference | Picker persists 480p; adapters preflight/register | Developer type-3 path bypasses native preference read; documented DHU supplies one size per display. See resolution-negotiation.md in research; actual cap remains unverified |
| Driving restrictions | Sensor conversion and fusion callbacks execute in stationary VM | Sensor/moderator scenarios; no physical driving test |
| Required Google apps | Exact rc9 stable: Maps/Google/Speech disabled-user together, package/assistant override callbacks execute and three-tab launcher renders; original enabled/default states restored | Uninstalled packages, option OFF contrast and assistant functionality while Google is disabled remain unverified |
| Assistant tiles | Exact rc9 stable: producer removes one synthetic shortcut while the real News launcher app and three native tabs remain visible; independent service query identifies NewsMediaBrowserService. Earlier synthetic Weather analysis retains its own source identity | Full toggle contrast and additional tile layouts remain unverified |
| Custom web tile / UX Prototype | Exact rc9 stable: native launcher entry opens own data-URL HTML; Boolean/String overrides execute and touch changes button text. Original preferences restored exactly | Full-screen native prototype has no rail in this case; controller exit, real network pages and beta/legacy runtime remain unverified |
| Default apps | Exact rc9 stable: original YouTube Music dashboard contrasts with selected Declared fixture track; persisted choice and override callback verified, original preferences restored | Full navigation/media choice matrix; a preceding startup stall remains retained separately |
| Notification muting | Exact rc9 stable: synthetic MESSAGING suppressed when enabled and visible when disabled; local emulator incoming/ongoing call categories allowed, with AA Answer/end and Telecom state verification | Audible calls and MEDIA/NAVIGATION category positives remain unverified; older rows retain their source scope |
| Telemetry | Denied telemetry binds and typed sampling overrides observed | No comprehensive network-traffic proof |
| microG | Exact rc9 stable fresh-framework boot36 routes to MicroG-RE7.6.0. After disabling GMS post-boot, before/after package states stay disabled3 and main GMS PID sample is absent; actual DHU negotiates/renders launcher | GMS was enabled after the first boot attempt, retained separately. No GMS-uninstalled/microG-only firmware, account/all-API/audio certification; restoration boot37 clears microG startup configuration; final GMS runtime/persisted default state independently restored after reboot |

## AA 17.6 legacy coverage

Exact artifact on rooted API 34 with ARM64 translation: archived rc4 device hash matches the clean-build archive and its source identity is reported. Actual on-phone projection renders the native launcher and exits with closed listener, surviving projection PID and unchanged crash buffer. Earlier native-control development source passes horizontal/vertical measured geometry, visible Recents controller focus and activation, plus active-DHU-to-phone handoff with forwarding completion before replacement startup. Those development checks must not be relabeled as rc4 repetitions.

An rc4 scenario with Maps, Google app and Speech Services disabled-user together renders with No required Google apps both on and off. This proves that configured disabled-app case works, but supplies no on/off necessity contrast and does not cover uninstalled packages. Packages and the original setting were restored. API 34 does not supply the newer API-35+ native Phone Apps offering; its absence is not a removed beta feature. Broader setting combinations, full legacy per-feature behavior and hardware/audio remain qualified.

## AA 18.3 beta runtime coverage

The beta has an independent exact profile. Source contracts, REA Evidence IDs and the typed cache correction are in [beta analysis](research/android-auto-18.3-beta.md). No unknown APK is treated as a nearby supported version.

| Check | Observed result | Remaining limit |
| --- | --- | --- |
| Exact identity, preflight and typed flags | Five AA process reports accept the exact digest; Boolean/Long/Double overrides execute; no enabled-group failures observed | Final candidate repetition after remaining changes |
| Native tabs | Car Optimized Apps, Entertainment Apps and Phone Apps coexist; GameSnacks remains in Entertainment | More installed entertainment apps |
| Phone Apps, rail, scale and pins | Clock renders with its control rail; density adapter executes, resulting display 172 dpi in this beta offering; Clock/Chrome pin order retained | Absolute DPI differs from the stable build's base calculation |
| Recents and closing | Clock closes; declared media fixture closes, stays stopped over a 20-second observation, and explicitly reopens with a new PID and rendered media screen | Paused synthetic media only; active playback, broader services and long-duration reconnect cases remain |
| Native layout coexistence | With Open apps layout and startup override off, native Maps/media dashboard and stock shortcuts remain alongside working recents | More head-unit sizes/layouts |
| Always parked / rear-passenger entertainment | Explicit sensor restrictions block GameSnacks when off; with it on, library opens and Diamond Rush renders a live board, responds to input and scores under simulated restrictions | One short game session; not every game, audible output, network resilience or physical rear display |
| Notifications | With mute enabled, exact rc2 allows simulated PENDING_CALL/ONGOING_CALL, renders incoming/active cards and handles Answer/end; synthetic MESSAGING is suppressed in the same session | Audible call output, media/navigation category positives and beta mute-off visual repeat |
| microG and frame-rate control | Exact framework profile accepted; provider/service/location and pinned signature adapters execute; rendered projection and 30 fps cap callback observed | No microG-only ROM or encoded-stream measurement |
| Startup | Direct launcher startup and autoplay opt-out execute with the new tokenless provider ABI | Other restored-session cases |
| Phone head unit and shutdown | Archived rc3 passes beta DHU-to-local handoff, rendered native dashboard, launcher touch and listener cleanup with the same surviving projection PID and empty crash buffer; legacy/stable rc3 owned-server checks also render and stop | Archived rc2 has a recorded handoff crash and is superseded. Audio, physical USB, broader transitions and long-duration stability remain unverified |

See [restriction controls](research/restriction-controls.md) and [active requirements](plans/current-goal.md) for the distinction between preserving new native features and retaining the old mod's freedom. The Open apps layout switch preserves legacy behavior by default and offers native-layout coexistence; Phone Apps and Always parked remain available.

## Outstanding release checks

The current rc9 archive and source-specific runtime checks are summarized in [candidate validation](candidate-validation.md) and [the acceptance audit](acceptance-audit.md). Prior failures and per-feature source identities remain retained. Optional settings/dependencies, physical USB/audio/calls, microG-only firmware and resolution negotiation on an eligible transport are not blanket passes. The user decision about hardware limits remains pending. See [mapping contracts](research/mapping-findings.md), [lab reproduction](research/virtual-lab.md), [mandatory rail regression](rail-regression-test.md) and [release policy](release.md).
