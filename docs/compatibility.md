# Compatibility and evidence

Current build checkpoint: 0.2-rc5 / 7, source `040b9f4`, local branch only. The clean-checkout build passes 34 JVM tests, both APK assemblies and release vital lint; fifteen evidence-runner checks and seven rendered-glyph fixture checks pass separately. Exact-byte runtime acceptance is in progress. This table includes earlier development checkpoints, whose observations retain their own identities in testing.md; it does not reattribute all historical behavior to rc5 or claim every feature works on every head unit.

Exact archived rc5 initial checks now verify the installed APK hash, five current process reports, no enabled unavailable groups, rendered phone projection and completed cleanup on legacy/stable. Later beta/cold-boot acceptance is tracked in testing.md. Development reconnect repair tests on all three profiles, plus a synthetic timeout/recovery control, retain build f23056b0... and are not exact-rc5 evidence.

## Accepted artifacts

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
| Frame-rate cap | Callback and AA's 30 fps limit observed | Encoded-stream measurement |
| Resolution preference | Picker persists 480p; adapters preflight/register | No negotiation override callback observed with default DHU offering; not a behavioral pass |
| Driving restrictions | Sensor conversion and fusion callbacks execute in stationary VM | Sensor/moderator scenarios; no physical driving test |
| Required Google apps | Package-status/assistant callbacks execute | Missing-app scenarios |
| Assistant tiles | Synthetic Weather removal observed; real Google News media service intentionally remains | Additional layout/toggle checks |
| Default apps | Selected YouTube Music callback executes | Full navigation/media choice matrix |
| Notification muting | Synthetic MESSAGING suppressed when enabled; normal visible message when disabled | Calls, media, navigation need suitable fixtures |
| Telemetry | Denied telemetry binds and typed sampling overrides observed | No comprehensive network-traffic proof |
| microG | Renamed MicroG-RE 7.6.0 routing, system-server exact-profile gate, location/signature callbacks and rendered DHU launcher | Stock GMS coexists; no microG-only ROM certification; early-boot provider wait observed |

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

The immutable rc4 archive records source/build/signing hashes and clean build results. Exact-byte startup/render/cleanup checks cover legacy/stable; beta has fresh geometry, controller activation and rendered-glyph checks, and a completed 15-minute process/crash soak. A later explicit-hybrid headless DHU reconnect retains the same process, passes horizontal controller round-trip/geometry checks and renders Recents after controller activation. Those bounded successes do not erase the earlier separate native-only TCP stall. The earlier beta long-session reconnect failure remains under investigation; the accepted-connection teardown repair passes one active-client handoff on each exact profile at its development checkpoint. Unknown-build runtime rejection was observed before adding the beta profile, including framework unhooking after package replacement. Registration-only cases, uninstalled-app environments, microG-only firmware, audible output, physical USB/head-unit behavior, broader setting combinations and sustained/repeated reconnects remain explicit limits. See [testing](testing.md), [mapping contracts](research/mapping-findings.md), [lab reproduction](research/virtual-lab.md), [rail regression gate](rail-regression-test.md) and [release policy](release.md).
