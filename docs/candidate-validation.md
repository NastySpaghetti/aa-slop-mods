# Current local candidate validation

Checkpoint: 2026-12-10, evidence through `e99a0f7`. This document summarizes the current candidate; historical development and failed experiments remain in [testing.md](testing.md). It is not a claim that every optional feature, phone or head unit has been exercised.

## Candidate identity

- Source: `040b9f46b0685dd04407df19a220f949bacdeacc`, version `0.2-rc5` / code `7`.
- Module build ID: `41ad42267315ac38dfaf5b2fcf84302053023cde4e9419ac3975c4c465cca4b2`.
- Installable local debug APK SHA-256: `6187d09b3e32f440791e47b60e335f9e2c2475f5ed264cc963c5138d83dad96c`.
- Unsigned release SHA-256: `990b6fd1f899793985be45d6d6dc00802f1a4ba408ec2b2e50f146ce3bb09f24`.
- Immutable lab archive: `artifacts/release-candidates/0.2-rc5-040b9f4/`. Paths are relative to the lab root, outside source Git.

The attached clean verification checkout built both variants, all 34 JVM tests and release vital lint in 2m 11s. Fifteen evidence-runner fixtures, seven glyph fixtures and actionlint pass separately. The debug v2 signature verifies; the release intentionally requires signing. The archive's original pending runtime field is retained as a historical checkpoint. Later documentation does not mutate those bytes. See [release provenance](release.md).

## Exact archived-byte runtime results

Each row identifies an exact analyzed AA artifact, with guest module hash matching the debug APK above. These results use rooted phone VMs with Vector, ARM64 translation and actual headless DHU 2.1 hybrid, not Android Automotive OS as a substitute.

| Scenario | 17.6.663454 / API 34 | 18.2.664624 / API 36 | 18.3.165004 daily / API 36 |
| --- | --- | --- | --- |
| Fresh process diagnostics | Five current reports, no enabled unavailable groups | Five current reports, no enabled unavailable groups | Five current reports, no enabled unavailable groups |
| On-phone projection / completed exit | Launcher renders; listener closes, process survives | Maps renders; listener closes, process survives | Maps and three-tab launcher render after cold-start intervention; listener closes, process survives |
| DHU horizontal and vertical rail | Geometry, ordered focus round trip, visible native ring, click → Open apps, all three glyph checks pass | Same checks pass | Same checks pass |
| Immediate 480p → 1080p reconnect | Same PID 26242 | Same PID 22994; native display release wait 71 ms | Same PID 2185; native display release wait 79 ms |
| Fifteen-minute soak / later reconnect | Not repeated on rc5 | Not repeated on rc5 | 31 passing samples; unchanged PID/crash digest/ANR inventory, then touch and 1080p → 480p reconnect/controller activation/glyph checks pass |
| Cold boot | Boot 13 explicitly loads rc5 in system_server; first phone projection renders | Boot 20 first request misses 20-second stop acknowledgement; second launch reaches logo after System UI ANR/Wait, then Android kills projection because shared provider startup times out. Third warm launch renders three-tab launcher with replacement PID 5114. Not a clean cold-start pass | Boot 19 explicitly loads rc5 in system_server, but visible System UI ANR interrupts initialization. Selecting Wait permits the original session to render without restarting AA. Qualified recovery, not clean unattended startup |
| Configured snapshot restore | Saved/restored configured-rc5-17_6; brief ADB offline interval recovers; root/hash/process retained and fresh phone projection renders | No accepted API 36 snapshot result | Earlier API 36 snapshot restore did not recover ADB; rc5 does not claim to fix it |
| Readable diagnostics / document export | Dialog scrolls through all five processes; exported JSON identifies rc5, exact AA and current-installation status | Historical earlier-source UI coverage only | Historical earlier-source UI coverage only |
| New native tabs / representative passenger apps | Native Phone Apps requires API 35+, so not offered here | Three tabs visible in current vertical launcher | All three tabs visible; Phone Apps → Clock, Entertainment → GameSnacks → Diamond Rush input changes current score 0→200 with DHU restrict all / speed 100 |
| No hardware Back | Empty Open apps → launcher via controller passes; populated case pending | New mandatory scenario not repeated yet | Visible game Back arrow selected/clicked by controller → library; populated Open apps → launcher by touch or controller. Empty-list case pending |

Diagnostics establish profile/registration status, not behavior. Focus logs establish selection, not visible activation. Glyph checks establish contrast in measured regions, not icon semantics. Rendered destination frames and process/crash observations supplement those tests. The selected [evidence index](research/evidence-index.json) covers 390 immutable local files and passes its byte/hash verifier; indexing is not independent certification.

## Separate field build


## Remaining acceptance work and limits

The per-feature [compatibility matrix](compatibility.md) deliberately retains earlier-source outcomes. Not every original option has a final-candidate behavioral repeat. Remaining local checks include native-layout/optional-settings combinations, investigation of rc5 stable boot-20 startup failures, the empty-list no-Back scenario and cross-profile return-navigation checks. The System UI cold-start ANR is retained. A fully rebooted disabled-module API 36 control also records a main-thread pre-watchdog and System UI/Phone/GMS/Bluetooth service failures; those symptoms do not require AA Mods injection. This does not isolate additional AA startup cost or prove a precise OS/VM cause. The original scope, settings and enablement are restored afterward. Earlier reconnect failures remain historical evidence alongside the bounded successful scenarios above.

Physical USB, audible media/calls, microG-only firmware, uninstalled-core-app environments and broad real head-unit coverage remain unverified. The small settings-startup comparison is not projection latency or isolated hook overhead. Hosted CI has not run because no push/dispatch is authorized. Maintainer signing and publication require separate authorization; no push, PR or release has occurred. The implementation goal remains active while the acceptance audit and remaining local checks are resolved.

Latest lab state: recovery boot 23 restores responsive Vector CLI and fresh AA injection. Its first phone-projection attempt still fails after System UI ANR/Wait and AA’s own hang-handler SIGKILL; no clean cold-start pass is claimed. A warm retry renders, and a separate fresh-process stock Play Services routing repeat renders all three tabs with five current reports showing microG disabled, followed by completed cleanup. Framework hooks loaded earlier in this boot remain until reboot; this is AA-process routing coverage, not a clean stock-OS/permission baseline. The legacy VM is resumed. MicroG remains off in the synthetic primary VM for subsequent stock/native-layout checks. The user’s immutable field APK is unchanged.

## New development after rc5

A stable native-layout/stock-GMS scenario passes horizontal rendering, Recents and no-Back return, but its immediate reconnect exposes a residual race: new FirstActivityImpl launches on the already removed 1×1 display after the rc5 guard reports ready. Rc5 does not pass this scenario. Decision 0003 records a narrowly scoped developer-setup display trial. Development build ID 20af7a92078af03ac80918e5a6c6b4418729f60a44624b1782bce10e24ea2a65, APK SHA-256 c3066de68431e8c563b60d91b91b2d8956424f062b4409fe84355474674a0d73, retains the development rc5 version label but is not the immutable rc5 archive. It builds with 37 unit tests; per-profile runtime observations follow below. The field APK is unchanged.

Stable development-trial update: the display-anchoring build above passes initial connection plus two immediate orientation reconnects with PID 10836 retained, independent Window Manager placement on display 0, both native-layout rail orientations and representative Phone Apps → Clock on virtual display 51. These results belong to trial 20af..., not frozen rc5. Beta/legacy repetition and replacement-candidate freeze remain required.

Beta development trial, exact 18.3.165004 daily, build 20af...: with native Open apps layout off and AA-process microG routing off, the first 480p DHU connection negotiates protocol 1.7/TLS 1.2 and renders the Maps/media dashboard. Marker 1796931203889, setup probe 1796931209202 passes independent Window Manager display-0 placement. Immediate 1080p reconnect marker 1796931263777 also negotiates protocol/TLS, passes display-0 placement at 1796931265734 and renders the native vertical dashboard with projection PID 22670 retained. Fresh rail gate marker 1796931309264 passes vertical measured geometry, latest Recents focus and ordered microphone → Recents → launcher → Recents round trip; controller click then renders populated Open apps alongside Maps. The immediate focus screenshot still shows the earlier microphone ring, so it is not accepted as a visible Recents-ring check. Horizontal controller/glyph checks, vertical settled ring/glyph checks, navigation and legacy repetition remain pending for this trial. Initial logo frames are not accepted rendered-content evidence. Retained files are indexed separately from frozen rc5; no cold-start or final-candidate pass is inferred.


Development trial follow-up (20af..., c3066de6...): beta settled vertical Recents focus ring and all three central glyph checks pass; touch returns populated Open apps → native dashboard → three-tab launcher without hardware Back. Earlier stale microphone-ring capture remains excluded from the visible Recents-ring claim. Legacy guest APK hash independently matches c3066de6..., exact profile 17.6.663454-arm64-api32. Initial marker 1796930655224 / probe 1796930664887 and immediate reconnect marker 1796930793225 / probe 1796930800239 pass independent display-0 placement. Both DHU offerings negotiate protocol 1.7/TLS 1.2 and render; PID 8579 survives the 480p → 1080p transition. Both orientations pass geometry, ordered controller round trip, visible native Recents ring, all three glyph checks and dial activation → empty Open apps. Horizontal empty Open apps → launcher via dial, without hardware Back, passes. Final crash buffer is explicitly retained as an empty file; the earlier empty pipeline did not create its intended initial file, so no retained before/after digest comparison is claimed. Sending the first horizontal rotation batch before observing focus produced only a microphone event and the gate correctly failed; individually observed subsequent steps pass. These are development-trial results, not final replacement bytes or clean cold-start acceptance. Beta horizontal trial checks, representative native app/game preservation and replacement-candidate build/acceptance remain required.

