# Exact rc7 runtime validation in progress

Current diagnostics follow-up: exact rc7 UI and JSON export on stable18.2 are verified; see [release assessment](release-assessment.md#diagnostics-deliverable-verified). Earlier paragraphs saying this check remained pending describe their historical checkpoints.

This checkpoint concerns the archived `0.2-rc7-f965deb` debug APK, SHA-256 `aa6848c57b7ad3c14a2e9a88a5c91c6cf07129f8713e3a6a11568fa828615727`, module build ID `a681858cfc927a4f9588f80498ed3974b7b37f8db821b73ce2adb855b009bac8`. Both guest module APKs were independently hashed before these runs. This is separate from the earlier developer-start trial and the user's field APK.

## Runtime qualifications

The beta runs use rooted API36 emulator-5584, boot27, projection PID19813. Legacy uses rooted API34 emulator-5582, boot15, projection PID25032. AA processes load rc7, but both system-server processes retain rc6 framework hooks from their respective boots. MicroG is disabled on the primary; the legacy microG target package is absent. These are warm configured runtimes, not clean rc7 framework boot or physical USB evidence. Earlier System UI and GNSS-related failures remain in the historical records.

## Rail and navigation

| Exact artifact | Horizontal 800×480 | Vertical 1920×1080 | No-hardware-Back return |
| --- | --- | --- | --- |
| 18.3.165004 daily | Geometry, ordered controller round trip, visible Recents ring, three glyphs and dial activation pass | Same checks pass after reconnect with unchanged PID | Populated Open apps returns through native Apps to dashboard, then three-tab launcher; empty-list case also returns |
| 17.6.663454 | Geometry, ordered controller round trip, visible Recents ring, three glyphs and dial activation pass | Same checks pass after reconnect with unchanged PID | Empty Open apps returns by dial in horizontal mode and native Apps touch in vertical mode |
| 18.2.664624 | Geometry, ordered controller round trip, visible Recents ring, glyphs and dial activation pass | Same checks pass after reconnect with unchanged PID | Native Apps touch returns populated list to dashboard in both modes; vertical launcher destination renders. Run later interrupted by system watchdog; see below |

Beta horizontal geometry is timestamped1796939416577 and vertical1796939589547. Legacy horizontal is1796939783066 and vertical1796940000162. Freshness is checked against the relevant service/connection marker, not a later focus-only marker. Replaying all four logs with `Test-RailLayout.ps1 -Controller -ControllerRoundTrip` passes. Geometry and glyph checks have limited scope; actual frame review, native focus ring, activation and destination observations are separate evidence.

The empty beta fixture deliberately uses Close all to prepare an empty list. Subsequent return uses native rail controls, without hardware Back or further closing as a navigation workaround. The returned dashboard has a black app pane because the apps were closed; it is not accepted as a rendered Maps dashboard. The following three-tab launcher is the accepted destination. Legacy's current case is empty-list navigation, not a fresh populated-list claim.

## Beta native apps and input

With `restrict all` and simulated speed100 supplied by the DHU, the beta retains Car-optimized, Entertainment and Phone apps tabs. Clock opens from Phone apps on independently observed virtual display68/task468. GameSnacks opens from Entertainment. Diamond Rush reaches actual gameplay; the accepted board-ready frame has current score0. Touching two adjacent board cells changes the board and score to545 during counting, then550 on the round-end screen. The older high-score200 header and loading/title frames are not input evidence. Native rotary focus selects the game's Back arrow and activation returns to the GameSnacks library without hardware Back.

## Soak and reconnect

The terminal `rc7-beta-15min.jsonl` monitor records31 samples and PASS from2026-12-10T21:53:01.0438155Z to22:08:01.3515206Z. Projection PID19813 and the same DHU process/start identity survive; the crash buffer stays empty and the existing ANR inventory does not change. Native apps, gameplay and empty-list navigation occur within the observation period. This monitor does not certify every rendered frame continuously. A native launcher interaction after the monitor responds.

The subsequent horizontal reconnect has a fresh setup probe1796940558101 and matching independent Window Manager OPEN on display0. PID19813 survives. A settled Maps/media frame renders; the ordered microphone→Recents→launcher→Recents round trip, geometry1796940992144, visible Recents ring and three glyph checks pass. The immediate screenshot after dial activation still shows dashboard and is excluded as destination proof. Later recovered-DHU touch establishes responsive input separately; it does not certify that earlier dial activation's destination. The initial post-soak DHU transcript was not retained separately, so its protocol negotiation is not independently claimed from placement alone.

## Legacy interrupted-client recovery and phone handoff

After normal vertical DHU shutdown, a controlled empty TCP client connects through host5278 and closes without application data. Native forwarding starts1796940186562 and returns1796940186660, active0, in98ms. The isolated window1796940186512–1796940201251 passes `Test-DeveloperDisconnectEvidence.ps1`. The subsequent actual480p DHU negotiates protocol1.7/TLS1.2, passes independent display0 placement at1796940223841, renders the native grid and responds to Recents touch, with PID25032 unchanged.

Starting the module's phone HeadUnitActivity while that DHU is active produces expected DHU disconnect, replacement display0 placement at1796940303719 and a rendered2400×1080 native grid. Phone touch opens the empty Open apps list. After the case, Android Back cleanup closes the listener and preserves PID25032; cleanup is not counted as no-Back navigation. Retained crash-buffer bytes are empty. Five fresh reports identify the legacy profile/current rc7 build with no enabled unavailable groups.

## Beta interrupted-client recovery and phone handoff

After the post-soak DHU is normally quit, forwarding returns active0 at1796941030524. A controlled empty TCP client then connects through host5277 and closes without application data. The isolated window in `rc7-beta-after-empty-epoch.txt` passes the exact-source/profile disconnect gate, returning in34ms. Projection PID19813 survives. The subsequent actual480p DHU (owned console session36329) reports protocol1.7 and successful TLS1.2/ECDHE-RSA-AES128-GCM-SHA256 negotiation. Independent setup placement passes at1796941055317. Its first recovered screenshot includes media-loading placeholders and is not accepted as complete settled media content. Subsequent touch on Recents produces a populated Maps Open apps list, proving rendering and touch responsiveness without restarting AA.

Starting phone HeadUnitActivity while that DHU is active causes expected DHU disconnect/exit0. Replacement setup is independently observed on display0 at1796941096171, with PID19813 unchanged. The first phone capture has not yet finished laying out its rail; it is retained as a transitional frame, not accepted. The later frame has a complete, separated vertical rail and Maps; media still has loading placeholders. Touching phone Recents opens the populated Maps list. Cleanup with three Android Back events closes the listener, and forwarding returns active0 at1796941136778. The retained crash buffer is empty. Android Back here is post-case cleanup, not no-Back navigation evidence.

## Still required

Complete stable18.2 final-byte runtime checks, final diagnostics/export and acceptance reconciliation. Beta post-soak dial-activation destination is not established by its immediate frame, although its ordered focus and later touch response pass. Fresh framework boot/snapshot, physical USB/audio/calls, microG-specific behavior and resolution negotiation on an eligible transport remain separately unverified. No push, pull request or publication has occurred.

## Stable18.2 warm runtime: rail passes, system watchdog interrupts later case

AA is downgraded in place with preserved data to version182664624/18.2.664624-release. Guest module APK SHA-256 independently matches archived rc7. Fresh projection PID9732 runs alongside earlier rc6 system_server760 in boot27. Five reports in `rc7-stable-state.xml` identify the exact stable base digest/profile and rc7 loaded build; all enabled groups report installed. Start-on-launcher and microG remain disabled. These installation statuses do not prove each feature's behavior.

The initial480p actual DHU negotiates protocol1.7/TLS1.2 and independent setup-display placement passes at1796941251045. Settled Maps/media renders. Geometry1796941280546 and ordered microphone→Recents→launcher→Recents, visible ring and glyph checks pass; dial click opens populated Maps Open apps. Native Apps touch returns to rendered dashboard without hardware Back. A second touch's horizontal launcher capture is blank and is excluded as destination proof; this case needs a settled repeat.

After normal quit, the1080p DHU reconnects with protocol1.7/TLS1.2, setup placement1796941350216 and unchanged PID9732. Initial media placeholders are excluded; the later focus frame contains settled media. Geometry1796941376070, ordered focus, ring and glyphs pass; dial click opens populated Maps Open apps. Native Apps touch returns to dashboard, then the native launcher with all three tabs. With `restrict all` and simulated speed100, Phone Apps remains available and Clock renders. Independent WM OPEN identifies Clock task488 on virtual display119, preserving native app routing.

The run then fails its lifecycle/process check: system_server760 is killed by watchdog at1796941460501 after android.fg blocks71s. ANR evidence identifies `BpGnssMeasurementInterface::close` → `GnssMeasurement::close` → `GnssNative.native_stop_measurement_collection`; this instance is reached through GNSS listener foreground-change handling. AA car/projection, Maps and other processes subsequently report DeadSystemException. System_server is replaced by16299 and the DHU disconnects. The Clock frame is evidence of rendering, not continued session health; no clean full stable pass, crash-free run or uninterrupted PID claim is made beyond the earlier checkpoints.

This resembles the previously retained GNSS HAL stop blockage, but it does not establish the ultimate cause or independence from the module. Raw epoch/crash logs and both pre-watchdog/watchdog ANR files are retained. The next verification must begin from a fully restarted Android runtime with fresh rc7 framework hooks and separately preserve this failed attempt. Stable interrupted-client recovery/handoff, empty-list case and diagnostics/export remain incomplete for final rc7.

## Stable18.2 full restart: qualified recovery, cold-start failures retained

Full Android reboot produces boot ID `a2a2c664-c393-4686-8c78-d8fd4ddd0f2d` (lab boot28) and system_server773. Boot completes; Vector loads Entry from the exact rc7 installed module path into this new system-server process. The first plain `am startservice` is rejected as background start; the harness changes to the native foreground-service command. No DHU connection is attempted until a loopback listener exists.

Three cold projection processes1908/2365/2957 are killed for process-attach timeout while Vector/module verification is still running. Shared/provider/car processes subsequently attach; the next projection4065 opens the loopback listener. This is not a clean unattended cold-start pass. Other boot failures include System UI1067 ANR at1796941674551, executing SystemUIService for23666ms; retained separate ANR files concern Android Phone startup and Android System Intelligence job response, not System UI (their filenames explicitly identify those subjects).

The first actual DHU negotiates1.7/TLS1.2 and independent display0 placement passes at1796941829947. Only the loading-logo frame is captured before it is quit; no settled rendering is accepted for that attempt. Projection4065 crashes at1796941860137 in native AA initialization: `Could not get toll card status`, caused by `OutOfCarLifecycle`. This is a new failed startup attempt, distinct from the earlier system-server GNSS death. It is not suppressed or attributed to a proven cause. Native service restart creates projection4753.

With4753 as the new baseline, an isolated empty TCP client starts forwarding1796941865172 and returns1796941865304 (132ms), active0. The disconnect evidence gate passes. The subsequent actual480p DHU negotiates1.7/TLS1.2 and passes independent display0 placement1796941889535. An initial partial-layout capture is excluded; a later settled Maps/media dashboard with separated rail controls renders. The immediate Recents-touch capture still shows the dashboard transition and is excluded as list-destination proof.

Active DHU→phone handoff returns prior forwarding at1796941956215, acknowledges shutdown and starts replacement forwarding. Independent setup placement passes on display0 at1796941956951. A previously raised System UI ANR dialog initially obscures the phone screen; Wait is explicitly selected. Phone rendering and touch evidence is therefore qualified by manual recovery from that prompt. A later phone frame shows Maps and the full separated rail (media is still loading); touching Recents opens the populated Maps list. Projection4753 survives the empty-client/reconnect/handoff sequence. Post-case Android Back cleanup returns forwarding active0 at1796942015967, destroys the service and closes the listener. Earlier crash bytes remain retained rather than cleared or described as an empty buffer.

This establishes a recovered warm session with fresh rc7 framework injection, not reliable cold startup or a clean complete stable run. The native initialization crash and VM boot-performance/ANR failures need further investigation or independently qualified environment coverage. Stable empty-list navigation, a fully settled horizontal launcher repeat, final diagnostics/export and final acceptance remain open.
