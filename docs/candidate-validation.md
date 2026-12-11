# Current local candidate validation

## Current rc9 — clean archive and source-specific runtime evidence

Frozen source `3aae746e1fbce8b000316d3698ed84489b2b9968`, version 0.2-rc9/code 11, module build `244b296d9cec11250e14a8fea5b227a30b321b2f9c4c3f63974af138d1f3cc16`. A new attached clean checkout passes 46 JVM tests, both assemblies and release vital lint in 1m53s; 42 source-only fixtures and actionlint also pass. The 18-file archive contains logs, 11 test reports, signatures and provenance. Debug SHA-256 `1b2dd55206720991dacfcbb7f7621ed30ffbec86c0ebc65dd3d82cb59f3b9b3f`; unsigned release SHA-256 `9a4e61946c1a27ff1a8a464bc307680b0acc63735c1971ca916a0a0c53c26745`.

[Current rc9 runtime validation](rc9-runtime-validation.md) records all-profile core H/V/controller/glyph/no-Back/reconnect, current-framework stable/beta host-GPU startup, beta newer tabs/Clock/restricted gameplay and stable synthetic media/notification/call tests. Diagnostics UI and independently saved beta report pass. Four deterministic view-ownership regressions cover the same-fragment callback gap; separate trial evidence remains labeled separately. Older-framework qualifications still apply to the earlier core H/V runs; later fresh-framework runs have their own narrower scope.

Acceptance is open: native game rotation-only Back access is unverified (directional Up/controller click passes at title and active gameplay), intentional startup-abort native failures remain, optional combinations and hardware-dependent behaviors are not all verified, and the requested hardware-limit decision is pending. The rc8 stable 15-minute monitor remains an rc8 result. No old test is relabeled rc9 and no feature is removed to avoid testing. Historical candidate records follow.

## Replacement rc8 — clean build archived; core runtime checks pass on all three profiles

[Exact archived rc8 runtime evidence](rc8-runtime-validation.md) now passes H/V rail geometry, glyphs, ordered controller activation, representative native return and actual reconnect on all three exact supported profiles. Legacy additionally passes active phone handoff/touch; stable passes empty-client cleanup and actual recovered input. Framework hooks remain from earlier frozen candidates; cold startup and full acceptance remain open. Trial evidence is not substituted.

Source7010277/version0.2-rc8/code10 builds in a new clean attached checkout in2m24s:42 JVM tests across10 suites, zero failures/errors, debug/release assembly and release vital lint pass. Separately42 source-only fixtures and actionlint pass. Build ID `87386b85c3530cbd10aff5bf02820310f43e2e63d18ac57937d8b2c59f1f34c7`; debug SHA256 `4dd60534ca668e34ce9f4cf87f5bd7fb0a0c507e647ec1647ff900a4c01a6310`; unsigned release SHA256 `033348c42b50ecd6060fe3af80b0069cf3d43a076cd964c7791168b74118cf0b`. Archive artifacts/release-candidates/0.2-rc8-7010277 contains17 immutable files. Debugv2 signing verifies; release remains unsigned.

The production delta from rc7 is rail-owner lifetime/attachment guarding plus version metadata. [Rail refinement runtime evidence](rail-ownership-validation.md) covers the changed path across all three exact profiles, but remains separate trial bytes. The exact rc8 core checks above are complete; broader runtime and final acceptance remain open. The native cold initialization crash and VM failures are not claimed fixed. Earlier rc7/rc6 sections below remain historical.

## Replacement rc7 — clean build passed, runtime acceptance in progress

Exact archived rc7 now has beta and legacy horizontal/vertical rail, controller and no-hardware-Back observations; beta native apps/game input and a completed15-minute monitor; and interrupted-client recovery and active phone handoff on both profiles. Stable18.2 also passes both rail/controller layouts and populated-list activation/return, but its later Clock case is interrupted by a system-server GNSS HAL stop watchdog, followed by AA DeadSystemException. Stable final-byte recovery/handoff and a healthy completed run remain pending. See [the current rc7 runtime checkpoint](rc7-runtime-validation.md) for precise evidence, excluded transitional captures and limits. These attempts retain older rc6 framework hooks; a fully restarted Android runtime is the next verification, not an already achieved fresh rc7 framework pass.

Frozen source `f965deb160c38f7ba3eab68eec5805d7667c9a11`, version0.2-rc7/code9, builds from the new clean attached aa-rc7-check checkout in2m6s. All42 JVM tests across10 suites, both assemblies and release vital lint pass. Separately42 source-only fixtures and actionlint pass. Build ID `a681858cfc927a4f9588f80498ed3974b7b37f8db821b73ce2adb855b009bac8`; installable debug SHA256 `aa6848c57b7ad3c14a2e9a88a5c91c6cf07129f8713e3a6a11568fa828615727`; unsigned release SHA256 `7414be53848208c16041585d2945bd54fac6c36ddcc696c201f5ee20157ee700`. Archive: artifacts/release-candidates/0.2-rc7-f965deb. Debugv2 verifies with the existing local certificate; release remains unsigned. Both verification and main worktrees are clean at this checkpoint.

This candidate contains developer-start dispatch plus explicit native-failure propagation. The earlier7cafed9 trial passes interrupted-client recovery and active handoff on all three exact profiles; those results do not replace exact rc7 byte acceptance. Final runtime acceptance remains incomplete. No push/PR/publication is authorized. The rc6 results below remain historical, including its later interrupted-client failure.
## Frozen rc6 identity (historical)

Current candidate: **0.2-rc6 / version code 8**, source `51fb05b593a950c176aff719abe3f5833c1341c1`. Documentation/evidence commits retain this artifact unchanged. A subsequent developer-start dispatch trial changes source separately and is not accepted replacement bytes; see decision 0004. No push, pull request or publication has occurred.

| Identity | Value |
| --- | --- |
| MODULE_BUILD_ID | `b4b206d344c678cc264fe50c9fb7f243e39a5d9b54c52546ae8a2dd4bd8cb2b1` |
| Installable debug APK SHA-256 | `5db70f8c5bc3085163fd893d519836ee50ce462580c73227b91e7469d853bdf8` |
| Unsigned release SHA-256 | `1b086ac3637fd14df49f3dcacfa344eedd0b415e213fc4ccda65b2718eae022f` |
| Immutable lab archive | `artifacts/release-candidates/0.2-rc6-51fb05b/` |

Artifact/raw-evidence paths are relative to the task-local lab outside source Git. The archive includes provenance, build log, nine test XML files and signing verification. Its initial pending runtime field remains historical. Debug v2 signing verifies; the release requires signing. Debug signing is local development identity, not upstream release signing.

## Build and regression gates

The new attached clean checkout passes `testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs` in 2m 45s: **37 JVM tests across nine suites, zero failures/errors**, both assemblies and release vital lint. Separately, ten setup-display evidence fixtures, fifteen rail-evidence fixtures, seven glyph fixtures and actionlint pass. Hosted CI has not run. See [release provenance](release.md).

Every newly supported exact artifact must pass [the regression procedure](rail-regression-test.md): actual projection, measured geometry, rendered glyph review, independent hit targets, ordered controller traversal, visible focus, activation, return navigation and reconnect. Unit tests or hook registration alone cannot satisfy it.

## Exact archived-byte runtime results

Guest module hashes match the frozen debug APK. Tests use rooted Android phone VMs, Vector, ARM64 translation and actual DHU 2.1 hybrid. [Compatibility](compatibility.md) records exact AA hashes and individually qualified historical feature evidence.

| Scenario | 17.6.663454 / API 34 | 18.2.664624 / API 36 | 18.3.165004 daily / API 36 |
| --- | --- | --- | --- |
| Fresh AA process diagnostics | Five current rc6 reports; no enabled unavailable groups | Same | Same |
| H 800×480 and V 1920×1080 rail | Geometry, ordered microphone → Recents → launcher → Recents traversal, visible native Recents ring, all three glyph checks and dial activation pass | Same | Same |
| Immediate H → V reconnect | Protocol 1.7 / TLS 1.2, independent display-0 placement and rendering; PID 12561 retained | Same; PID 22733 retained | Same; PID 31645 retained |
| Native layout coexistence | Legacy layout offering retained | Open apps layout off; dashboard/Recents coexist; rc5's failing reconnect now renders | Open apps layout off; dashboard/Recents coexist |
| Open apps return without hardware Back | Empty list → launcher by dial; populated Maps list → launcher by dial, Maps process retained | Populated list → dashboard → three-tab launcher by dial; empty return by touch | Populated return by touch; rebooted empty-list return by dial, described below |
| Native app Back control | Maps Search visible Back arrow selected by dial, click returns to map | No universal app Back claim | Diamond Rush visible Back arrow selected by dial, click returns to GameSnacks |
| Native tabs and passenger apps | Phone Apps requires API 35+, not offered here | Three tabs retained; Phone Apps → Clock on virtual display 135 | Three tabs retained; Clock on virtual display 99; Diamond Rush touch changes current score 0→200 with `restrict all` / `speed 100` |
| Active DHU → phone handoff | Separate warm phone projection/cleanup; equivalent active handoff not repeated | Shutdown, display-0 setup, phone dashboard rendering and touch/cleanup pass; PID 22733 retained | Same; PID 31645 retained |
| Fifteen-minute process observation | Not repeated on rc6 | Not repeated on rc6 | 31 passing samples, unchanged PID/DHU generation/crash digest/ANR inventory; touch and V → H reconnect/rail activation pass afterward |
| Cold boot and recovery | Boot 14 lacks fresh AA injection and fails startup; boot 15 restores injection, first attempt encounters System UI ANR; separate warm projection passes | Boot27 fresh rc6 framework/AA injection; first interactive protocol/TLS and placement pass, System UI ANR requires Wait before settled dashboard and touch Recents. No clean unattended pass | Boot 25 freshly loads rc6 into system_server and AA; setup/protocol and dashboard render. Earlier framework/GNSS failure retained |
| Configured snapshot restore | Save/load configured-rc6-17_6, root/APK/PID retained, fresh launcher renders and cleanup passes. Placement subcheck fails: retained log lacks independent WM OPEN event | No accepted API 36 snapshot result | No accepted API 36 snapshot result |

API 36 boot-23 results use current rc6 AA processes with microG routing off, but system_server still had earlier rc5 framework hooks loaded. They are not fresh-rc6 framework or pristine stock-OS controls. Legacy boot 15 and beta boot 25 explicitly load rc6 into system_server. Persistent permission grants are not erased by changing the microG preference.

## Beta empty-list failure and controlled retry

The first beta empty-list return reaches a visibly selected native launcher control, then loses projection during a system-server watchdog. Its foreground thread is blocked in the emulator GNSS measurement HAL close call. The trace identifies the blocked operation, not its ultimate cause or proof that the module is unrelated. That attempt **fails**.

The subsequent framework restart leaves healthy Vector CLI configuration but no fresh AA/system-server injection. The module warning is retained; that runtime is rejected as a hook test. Full guest reboot restores fresh rc6 injection in boot 25 with microG off. Initial protocol/TLS and independent display-0 placement pass; the dashboard renders. The retry shows No open apps → microphone → Recents → native launcher control, each with a visible ring, then dial click → dashboard and another click → three-tab launcher. No hardware Back is sent; Close all only prepares the empty fixture beforehand.

The associated 120-second monitor completes PASS at 2026-12-10T21:04:28.97659Z, with projection PID 3853, unchanged DHU generation, empty crash buffer and unchanged historical ANR inventory. This bounded retry passes; the earlier failure remains acceptance evidence. It does not prove a universal GNSS or cold-start repair.

## Separate physical field result


## Limits and completion status

Registration establishes mapping state, not behavior. Focus establishes selection, not activation. Glyph gates inspect measured image regions, not icon semantics or every theme. Monitoring samples process/crash/ANR state, not continuous frame responsiveness. The [evidence index](research/evidence-index.json) identifies immutable local files; its verifier checks hashes rather than independently certifying compatibility.

Physical USB, audible media/calls, microG-only firmware, uninstalled-core-app environments and broad real head-unit coverage remain unverified. Resolution negotiation is not a behavior pass; settings startup is not projection latency. Optional settings and original features have individually qualified coverage in the compatibility matrix. No clean unattended startup or API 36 snapshot claim is made. Exact rc6 beta readable diagnostics scroll through all five processes and document export saves a verified 5,311-byte current-installation JSON. Opening settings first required Wait on a System UI ANR, retained separately. The goal remains active while that audit and required local checks remain open.

Detailed earlier rc5, development-trial and rc6 checkpoints are preserved in [candidate validation history](candidate-validation-history.md) and [testing](testing.md). Older pending/current wording describes those checkpoints; this page is the current summary. Historical successes/failures retain their original identities.

## Replacement rc7 work in progress

The branch now freezes version0.2-rc7/code9 with decision0004's developer-start dispatch and explicit native-failure propagation. Clean-checkout build now passes as identified above; exact-byte acceptance remains pending. The rc6 identity/results above remain a historical immutable checkpoint, not a result for rc7. See developer-start-trial-validation.md for independently identified cross-profile development results; the failure-path refinement has42 passing JVM tests but was not installed during those earlier runtime checks.
