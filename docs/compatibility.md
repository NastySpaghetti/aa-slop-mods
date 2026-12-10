# Compatibility and evidence

Candidate: 0.2-rc1, local branch only. This table describes observed behavior, not a blanket claim that every feature works on every head unit.

## Accepted artifacts

| Android Auto | Base APK SHA-256 | Scope |
| --- | --- | --- |
| 18.2.664624-release / 182664624 | `978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934` | Frozen latest stable target identified at kickoff; ARM64, Android 12L+ |
| 17.6.663454-release / 176663454 | `fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc` | Retained legacy artifact; regression work recorded separately |
| Any other digest | Rejected | No speculative obfuscated hooks |

## AA 18.2 runtime coverage

Primary runtime: rooted API 36 Google APIs x86_64 VM with ARM64 translation, Magisk 29, Vector 2.2-3080, DHU 2.0. Local screenshots and raw logs are excluded from Git; sanitized contracts and observations are tracked. Earlier checkpoints in testing.md are chronological and may be superseded by later observations.

| Feature | Evidence | Remaining limit |
| --- | --- | --- |
| Exact identity and flag overrides | Five accessors register across five AA processes; Boolean/Long/Double callbacks execute | Arbitrary user overrides and all flag names not exhaustively tested |
| Phone Apps / launcher tabs | Tab appears, games move into optimized grid, Clock launches | Broader app categories and layouts |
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

## Release status

Ten JVM tests pass and both debug and unsigned release assemblies build. Runtime evidence is stronger for the cases explicitly listed above than for registration-only cases. A completed full acceptance run, legacy regression, unknown-build runtime rejection and additional stability measurements are still required before broad distribution. See [testing](testing.md), [mapping contracts](research/mapping-findings.md), [lab reproduction](research/virtual-lab.md) and [release policy](release.md).
