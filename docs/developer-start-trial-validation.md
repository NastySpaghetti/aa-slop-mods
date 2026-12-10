# Developer-start dispatch trial validation

Source7cafed9; build `ae631f27eb849e94b628be1659d84d5de1ebfe9a863330da3b951912f0b9141f`; debug APK SHA256 `3a7da039e8103df9367005d0fa4401088148082a2a7ef93f20728b80d87c99e8`. This retains a development rc6 label but differs from frozen rc6. Archive: artifacts/developer-start-dispatch-trial. All41 JVM tests/debug assembly pass; replacement freeze and final regression remain open.

## Controlled interrupted-client recovery

Each exact profile first renders through actual DHU2.1 hybrid, then normal quit returns forwarding to active0. An owned empty host TCP client connects through its ADB forward and immediately closes. Before another DHU starts, device-clock markers isolate the lifecycle window. The replay gate verifies one successful start/return pair on the same service generation/source/profile. The next actual DHU negotiates protocol1.7/TLS1.2 and renders without restarting AA. Touch opens Recents.

| Exact profile | Empty forwarding start → return (guest epoch ms) | Duration | Projection PID retained | Subsequent default-display probe |
| --- | --- | --- | --- | --- |
| 17.6.663454 / API34 | 1796938508754 → 1796938508790 | 36ms | 22399 | 1796938525805 |
| 18.2.664624 / API36 | 1796938173561 → 1796938173652 | 91ms | 6861 | 1796938189616 |
| 18.3.165004 daily / API36 | 1796938633134 → 1796938633423 | 289ms | 15375 | 1796938649851 |

Initial and post-empty setup probes each pass independent WM OPEN placement on display0. Protocol/render/input remain separate evidence, not inferred from that gate. Guest APK hashes match the trial. Legacy renders its native launcher/empty Open apps; stable/beta render Maps/media and populated Open apps. Native Phone Apps is not offered by API34.

## Active DHU-to-phone handoff

All three profiles start HeadUnitActivity while their post-empty DHU is still connected. The owned shutdown destroys its listener/service, waits for forwarding-returned active0, acknowledges teardown and only then starts the replacement. Old DHU exits as expected. Phone-screen content renders and touch opens Open apps. Three Android Back events are later used solely for session cleanup, not as evidence of no-Back return navigation. Listener closes and the same projection PID survives.

| Profile | Native setup display0 probe | Rendered phone content |
| --- | --- | --- |
| Legacy | 1796938602222 | Native launcher, then empty Open apps via touch |
| Stable | 1796938435677 | Maps/media dashboard, then populated Open apps via touch |
| Beta | 1796938727728 | Maps/media dashboard, then populated Open apps via touch |

Initial logo and media-loading frames are not accepted as complete content. Stable and beta phone content is2400×1080; do not apply1920×1080 glyph ROIs to those captures. Crash buffers are empty at retained checkpoints; stable's earlier checkpoint is separate from the handoff rather than a claimed continuous monitor. No long soak or clean cold-start repeat is claimed for this trial.

## Regression runner and limits

Test-DeveloperDisconnectEvidence.ps1 replays an isolated device-time window and rejects missing/stale returns, wrong profile/source, wrong service generation, active forwarders remaining, reversed/late/overlapping events and reported failures. Ten source-only fixtures and actionlint pass. All three live-case retained windows pass; frozen rc6's reproduced stranded start is rejected by the same runner. The runner does not create clients, certify PID survival, prove physical transport, or replace the subsequent real DHU/render/input checks. It is included in source-only CI; hosted CI has not run.

System-server hooks in these boots remain earlier rc6 while AA loads the new trial. Primary microG is off with persistent earlier grants; legacy has no installed microG routing target. This is not a fresh-trial framework, pristine stock-OS or microG-only control. Full H/V controller/no-Back/native-app regression and new immutable candidate acceptance remain necessary before final delivery. Trial stable alone additionally has1080p reconnect/geometry/glyph checks. Original interrupted-client failures and OS startup/GNSS failures remain recorded separately.
