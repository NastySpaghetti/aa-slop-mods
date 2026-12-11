# rc9 local release assessment

Current source freeze: **0.2-rc9/code11**, commit3aae746e1fbce8b000316d3698ed84489b2b9968, build `244b296d9cec11250e14a8fea5b227a30b321b2f9c4c3f63974af138d1f3cc16`. Clean attached checkout passes46 JVM tests across11 suites, debug/release assembly and release vital lint in1m53s;42 source-only fixtures and actionlint pass. Archive `artifacts/release-candidates/0.2-rc9-3aae746` contains18 immutable files. Debug SHA256 `1b2dd55206720991dacfcbb7f7621ed30ffbec86c0ebc65dd3d82cb59f3b9b3f`, existing local debug signing verifies; unsigned release SHA256 `9a4e61946c1a27ff1a8a464bc307680b0acc63735c1971ca916a0a0c53c26745`.

The change fixes same-fragment replacement-view callback ownership, with four deterministic JVM regressions and separate all-profile development runtime evidence. [Exact archived rc9 core H/V/controller/glyph/no-Back/reconnect checks](rc9-runtime-validation.md) now pass on all three supported profiles; beta newer tabs and restricted-sensor Phone Apps/Clock rendering also pass. Broader runtime acceptance remains open. Earlier rc8 now additionally has a completed host-GPU stable15-minute monitor and post-monitor Recents/reconnect evidence with current framework hooks; see [rc8 record](rc8-runtime-validation.md). Those results remain rc8-specific. Native early-abort, optional-feature, resolution and hardware/signing limits remain open. No feature removal, push, PR or publication.

Current rc9 additionally passes a full host-GPU API36 beta boot with fresh framework loading, restricted-sensor Diamond Rush input and touch return to its library. A later current-byte beta run passes directional Up/native Back focus/controller click return from both title and active gameplay. Rotation-only access remains unverified; see [the precise record](rc9-runtime-validation.md).

Later exact rc9 results in the same runtime record cover all-profile interrupted empty-client recovery, stable active DHU-to-phone handoff/cleanup, notification on/off with simulated-call preservation, default-media dashboard contrast, disabled Google-app projection,60/30 encoder configuration contrast, real News preservation with synthetic tile filtering, and local custom web-tile JavaScript/touch. Fresh-framework microG routing also projects with stock GMS disabled after boot; it remains a configured-VM case, not microG-only firmware certification. Preferences/package states were independently restored, including persisted GMS state after a reboot restoration discrepancy.

The immutable archive's provenance.json retains its build-time runtime-pending field. Later acceptance evidence lives in rc9-runtime-validation.md and the indexed retained files; the archive is not rewritten. Current app source remains byte-identical in Git to the3aae746 freeze. The delivery-boundary check independently verifies APK hashes,46/0/0 archived JVM totals, baseline constant preservation, unchanged production dependencies and retained lineage/configuration blobs. That check does not prove full semantic/hardware acceptance.


## Prior rc8 assessment

Current candidate: **0.2-rc8/code10**, source `7010277a7c4e8571917cd1325452a5a224ba91a5`, module build ID `87386b85c3530cbd10aff5bf02820310f43e2e63d18ac57937d8b2c59f1f34c7`. The new attached clean checkout passes42 JVM tests across10 suites, both assemblies and release vital lint in2m24s; separately42 source-only fixtures and actionlint pass. Hosted CI has not run.

Installable archive: lab `artifacts/release-candidates/0.2-rc8-7010277/aa-mods-0.2-rc8-debug.apk`, SHA-256 `4dd60534ca668e34ce9f4cf87f5bd7fb0a0c507e647ec1647ff900a4c01a6310`. Debugv2 verifies with the existing local signing certificate. Unsigned release SHA-256 `033348c42b50ecd6060fe3af80b0069cf3d43a076cd964c7791168b74118cf0b`; it requires signing. The17-file immutable archive includes build/fixture logs,10 test reports and provenance/signature records.

This freezes the rail ownership guard whose development bytes have changed-path reconnect/shortcut-refresh evidence on all three supported AA profiles. Those trial results retain their own identity. Exact archived rc8 now passes the core rail/input/reconnect cases on all three supported profiles; broader runtime acceptance remains open. The startup, optional-feature and hardware gaps below remain open. No native toll-status exception is suppressed. No push/PR/publication is authorized or performed; the goal is not complete.

Exact archived rc8 passes [H/V rail, ordered dial activation, glyph, representative native return and actual reconnect checks on legacy17.6, stable18.2 and beta18.3](rc8-runtime-validation.md). Both guest APK hashes match the archive and all three profiles have current five-process registration reports. Legacy additionally passes active DHU-to-phone handoff and touch; stable passes interrupted-client cleanup in71ms followed by real protocol/render/input recovery. These are warm configured runtimes with older framework hooks, not clean rc8 framework boot acceptance. Historical failures remain open.

The settled stable Recents and three-tab launcher observations supersede the earlier rc7 transitional-frame gap for those destinations. They do not establish full media playback, cold startup, physical transport or optional-feature acceptance. Sections below describe prior rc7 evidence and retained issues; their source identities must not be assigned to rc8.

Current rc8 also has a [Connected-transition-triggered initialization crash](research/stable-startup-disconnect.md): projection5951 dies after explicit early DHU quit, with native Unable to access car / OutOfCarLifecycle. A matching AA-process-unhooked control also dies in the pending native connection-initialization callback, with Car no longer connected. AA-process hooks are therefore not necessary for that timing-triggered failure in this configured VM; retained framework/environment effects remain qualified. The original toll-status stack and cold-start reliability remain unresolved.

## Prior rc7 assessment and retained open issues

Status: **built and partially runtime validated; final acceptance open**. This document is the current concise assessment. Detailed run history and exclusions remain in [rc7 runtime validation](rc7-runtime-validation.md), [candidate validation](candidate-validation.md) and [the acceptance audit](acceptance-audit.md).

## Deliverable

- Source: `f965deb160c38f7ba3eab68eec5805d7667c9a11`; subsequent documentation commits do not change app source.
- Version:0.2-rc7/code9; module build ID `a681858cfc927a4f9588f80498ed3974b7b37f8db821b73ce2adb855b009bac8`.
- Installable APK: lab `artifacts/release-candidates/0.2-rc7-f965deb/aa-mods-0.2-rc7-debug.apk`.
- APK SHA-256: `aa6848c57b7ad3c14a2e9a88a5c91c6cf07129f8713e3a6a11568fa828615727`.
- Existing local debug signing identity; unsigned release is retained separately. This does not establish upstream signing/update continuity.
- Exact recognized AA artifacts:17.6.663454,18.2.664624 and18.3.165004 daily, with independent digest-selected mappings. Other builds are rejected rather than matched speculatively.

## Verified work

Clean-checkout build passes42 JVM tests across10 suites, debug/release assembly and release vital lint. Separately42 source-only setup/rail/disconnect/glyph fixtures and actionlint pass. Hosted CI has not run. License, Android manifest and Xposed entry asset remain byte-identical to baseline; production dependencies remain unchanged, with JUnit added for tests. App source still matches the frozen rc7 source.

Actual rooted phone VMs use Vector and Google's DHU. All three exact artifacts have rc7 horizontal/vertical measured rail geometry, ordered dial focus, visible focus ring, glyph and dial-activation evidence. Representative native return navigation is observed; this does not certify every third-party app. Stable/beta retain Entertainment and Phone Apps beside Car-optimized Apps. Phone Apps Clock uses its native virtual display. Beta GameSnacks gameplay responds to input under simulated restrictions, and its native Back arrow is dial-accessible. Beta's15-minute monitor passes; unchanged process identity and no new crash/ANR evidence are bounded observations.


## Open defects and acceptance gaps

| Item | Observed state | Needed next |
| --- | --- | --- |
| Stable cold initialization/disconnect | Native rail initialization crashes after disconnect. One AA-process-unhooked comparison logs a handled native OutOfCarLifecycle warning but does not reproduce the fatal path; causality remains unproved | See [bounded investigation](research/stable-startup-disconnect.md); obtain a scoped reproduced lifecycle condition before repairing, without broad exception suppression |
| VM cold startup | API36 has process-attach timeouts during Vector/module loading, System UI ANRs and a retained GNSS HAL stop watchdog | Independent environment comparison and/or identified environment repair; recovery is not a clean boot pass |
| Latest stable recovery touch | Empty client returns135ms; real DHU negotiates and independent display0 gate passes at1796942155294. PID4753/system_server773 survive; crash-buffer SHA stays unchanged. Captured touch frame remains transitional rather than a settled app list | A settled destination observation is still required; this attempt is not a complete input pass |
| Optional feature/dependency matrix | Exact rc7 diagnostics UI/export now pass on stable18.2; broader optional-feature evidence remains source-specific | Reconcile optional-setting/dependency outcomes; registration is not behavior verification |
| Resolution behavior | Native developer transport skips the preference-read branch; fixed-size DHU does not validate negotiation override | Eligible transport/head-unit evidence, with off/480/720 and fallback comparison |
| Hardware/environment coverage | Physical USB, audible media/calls, microG-only firmware and broad head-unit coverage absent | Specific external testing; explicitly unverified rather than passed |

No feature is removed to avoid these failures. No upstream push, PR, publication or external message has occurred. The implementation goal remains active; this assessment does not approve the candidate as finished.

## Diagnostics deliverable verified

The exact rc7 Settings screen opens Compatibility status, identifies the current18.2 installation, and scrolls through the final watchdog process. Actual top/end screenshots and UI hierarchies are retained. The screen expressly distinguishes registration from exercised behavior. Save compatibility report invokes Android's document picker; a unique file is saved through that UI and independently pulled back. `rc7-stable-diagnostics-export.json` contains module0.2-rc7/builda681858c…, exact stable base digest/profile, `reportsMatchCurrentInstallation=true`, and five complete process reports with installed/disabled statuses only. This is final-byte UI/export evidence, not reattributed rc6 evidence or a claim that the startup failures are resolved.

A development follow-up now guards rail ownership across view detachment and queued refreshes. The APK identified above remains immutable rc7; current working source may include that later follow-up. It is not a new accepted candidate or a claimed fix for the native toll-status initialization crash. See architecture.md and the mandatory rail lifecycle regression procedure.

The refined follow-up now has [changed-path reconnect/shortcut-refresh evidence on all three exact supported artifacts](rail-ownership-validation.md), including correct removal of a closed app from the replacement rail and unchanged/restored settings. Stable18.2 additionally has native-layout H/V smoke coverage on these bytes. A replacement release freeze and the broader acceptance/startup issues remain pending.
