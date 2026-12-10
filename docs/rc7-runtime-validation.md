# Exact rc7 runtime validation in progress

This checkpoint concerns the archived `0.2-rc7-f965deb` debug APK, SHA-256 `aa6848c57b7ad3c14a2e9a88a5c91c6cf07129f8713e3a6a11568fa828615727`, module build ID `a681858cfc927a4f9588f80498ed3974b7b37f8db821b73ce2adb855b009bac8`. Both guest module APKs were independently hashed before these runs. This is separate from the earlier developer-start trial and the user's field APK.

## Runtime qualifications

The beta runs use rooted API36 emulator-5584, boot27, projection PID19813. Legacy uses rooted API34 emulator-5582, boot15, projection PID25032. AA processes load rc7, but both system-server processes retain rc6 framework hooks from their respective boots. MicroG is disabled on the primary; the legacy microG target package is absent. These are warm configured runtimes, not clean rc7 framework boot or physical USB evidence. Earlier System UI and GNSS-related failures remain in the historical records.

## Rail and navigation

| Exact artifact | Horizontal 800×480 | Vertical 1920×1080 | No-hardware-Back return |
| --- | --- | --- | --- |
| 18.3.165004 daily | Geometry, ordered controller round trip, visible Recents ring, three glyphs and dial activation pass | Same checks pass after reconnect with unchanged PID | Populated Open apps returns through native Apps to dashboard, then three-tab launcher; empty-list case also returns |
| 17.6.663454 | Geometry, ordered controller round trip, visible Recents ring, three glyphs and dial activation pass | Same checks pass after reconnect with unchanged PID | Empty Open apps returns by dial in horizontal mode and native Apps touch in vertical mode |
| 18.2.664624 | Exact rc7 run pending | Exact rc7 run pending | Earlier candidate results do not certify these bytes |

Beta horizontal geometry is timestamped1796939416577 and vertical1796939589547. Legacy horizontal is1796939783066 and vertical1796940000162. Freshness is checked against the relevant service/connection marker, not a later focus-only marker. Replaying all four logs with `Test-RailLayout.ps1 -Controller -ControllerRoundTrip` passes. Geometry and glyph checks have limited scope; actual frame review, native focus ring, activation and destination observations are separate evidence.

The empty beta fixture deliberately uses Close all to prepare an empty list. Subsequent return uses native rail controls, without hardware Back or further closing as a navigation workaround. The returned dashboard has a black app pane because the apps were closed; it is not accepted as a rendered Maps dashboard. The following three-tab launcher is the accepted destination. Legacy's current case is empty-list navigation, not a fresh populated-list claim.

## Beta native apps and input

With `restrict all` and simulated speed100 supplied by the DHU, the beta retains Car-optimized, Entertainment and Phone apps tabs. Clock opens from Phone apps on independently observed virtual display68/task468. GameSnacks opens from Entertainment. Diamond Rush reaches actual gameplay; the accepted board-ready frame has current score0. Touching two adjacent board cells changes the board and score to545 during counting, then550 on the round-end screen. The older high-score200 header and loading/title frames are not input evidence. Native rotary focus selects the game's Back arrow and activation returns to the GameSnacks library without hardware Back.

## Soak and reconnect

The terminal `rc7-beta-15min.jsonl` monitor records31 samples and PASS from2026-12-10T21:53:01.0438155Z to22:08:01.3515206Z. Projection PID19813 and the same DHU process/start identity survive; the crash buffer stays empty and the existing ANR inventory does not change. Native apps, gameplay and empty-list navigation occur within the observation period. This monitor does not certify every rendered frame continuously. A native launcher interaction after the monitor responds.

The subsequent horizontal reconnect has a fresh setup probe1796940558101 and matching independent Window Manager OPEN on display0. PID19813 survives. Its settled rendering, controller/input and retained DHU protocol transcript still need completion; placement alone is not full reconnect acceptance.

## Legacy interrupted-client recovery and phone handoff

After normal vertical DHU shutdown, a controlled empty TCP client connects through host5278 and closes without application data. Native forwarding starts1796940186562 and returns1796940186660, active0, in98ms. The isolated window1796940186512–1796940201251 passes `Test-DeveloperDisconnectEvidence.ps1`. The subsequent actual480p DHU negotiates protocol1.7/TLS1.2, passes independent display0 placement at1796940223841, renders the native grid and responds to Recents touch, with PID25032 unchanged.

Starting the module's phone HeadUnitActivity while that DHU is active produces expected DHU disconnect, replacement display0 placement at1796940303719 and a rendered2400×1080 native grid. Phone touch opens the empty Open apps list. After the case, Android Back cleanup closes the listener and preserves PID25032; cleanup is not counted as no-Back navigation. Retained crash-buffer bytes are empty. Five fresh reports identify the legacy profile/current rc7 build with no enabled unavailable groups.

## Still required

Complete beta post-soak rendering/input, exact rc7 beta interrupted-client recovery and handoff, stable18.2 final-byte runtime checks, and final diagnostics/export and acceptance reconciliation. Fresh framework boot/snapshot, physical USB/audio/calls, microG-specific behavior and resolution negotiation on an eligible transport remain separately unverified. No push, pull request or publication has occurred.
