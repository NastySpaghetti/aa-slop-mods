# Compatibility validation record

Latest requirement amendment: retain the old mod's Phone Apps, always-parked and restriction controls while preserving newer native features. The beta now renders Car Optimized Apps, Entertainment Apps and Phone Apps together after removing the historical tab-merging hook; `dhu-beta-entertainment-restored.png` records this. Earlier screenshots with Entertainment removed describe prior behavior and no longer represent the requested outcome. The separate layout-choice change is under validation; no legacy capability/default has been broadly disabled.

Always-parked control comparison on the beta uses tracked `480p-sensors.ini` with driving status/speed/gear/parking sensors enabled, followed by DHU `restrict all` and `speed 100`. With Always parked enabled, Entertainment's GameSnacks icon remains active and opens its full game library. With the setting disabled through the app and fresh AA car/projection processes reporting lockouts disabled, the same icon is greyed and pressing it does not open the library. Screenshots `dhu-beta-restricted-entertainment.png`, `dhu-beta-restricted-gamesnacks.png` and `dhu-beta-parked-off-gamesnacks-blocked.png` establish the contrast. The setting was restored on through the UI. Opening Chess Classic reached an internet-connection error; a later WebView gameReady console line is not proof of visible playable content. Do not equate this successful restriction bypass with full gameplay validation.

Native-layout coexistence on the beta: through the actual settings UI, Open apps layout and Start on the app launcher were turned off while Recents remained on and Always parked was restored on. After restarting AA, `dhu-beta-native-layout-dashboard.png` shows the native Maps/media dashboard with its stock Maps, media, Phone and Settings rail shortcuts plus the added recents button. Opening recents renders the tracked-app screen (`dhu-beta-native-layout-recents.png`) without replacing those native shortcuts. No new crash or hook failure was observed. This validates the independent layout choice; its default stays on to preserve the old mod's established behavior.

Later beta game-loading check: Diamond Rush loads its themed game background and the GameSnacks consent page, unlike the earlier Chess Classic error. This establishes that Entertainment is not universally blocked by network failure. The consent page was scrolled to its controls; gameplay interaction remains a separate check. REA inspection of lok.onReceivedError is retained as `ev_f23658efac537f1ee3bf97d4a0c68e7eb77369c988712dde7814055a81d0ff8f`; no speculative error-suppression hook was added.

Current-source 17.6 repeat: module build ID `9d922c6379eeb7d72ad1779cdf99cd0612f7e00cae8841ac9de182df2f71eed7` is reported from the exact legacy artifact after module update/Vector enable/fresh AA processes, without a VM reboot. Five process reports show no unavailable enabled groups; DHU completes TLS and renders the legacy launcher (`dhu-legacy17-native-tabs-current.png`). This is smoke coverage, not a complete repetition of every beta behavior.

Beta on-phone projection now renders the native Maps/media dashboard (`beta-phone-headunit.png`). Touch through HeadUnitActivity opens the launcher and selects Entertainment, with all three tabs visible (`beta-phone-launcher-ready.png`, `beta-phone-entertainment-ready.png`). The running listener is loopback-only at 127.0.0.1:5277 and the local link/pinned TLS adapters execute. Shutdown/start repetition is still being checked separately.

Status: implementation in progress; no compatibility release claim.

Rear-passenger beta gameplay check at source `6c10169`, module build `7967b401889a9937cee683cea9879e4d95c5ced5293fb7c970351faaa77e3f54`: DHU used the tracked 480p sensor configuration with `restrict all` and `speed 100`, Always parked enabled and the separate supported-build update control enabled. All three native tabs remained present. Entertainment opened GameSnacks and its game library (`passenger-restricted-entertainment.png`, `passenger-games-library.png`). Diamond Rush loaded its game background and cookie consent. An Android input swipe on the observed AA WebView display scrolled the consent page; Reject all was selected through DHU. Continue and Play taps then opened a live board/countdown (`passenger-diamond-board.png`). A gem selection followed by the adjacent DHU tap changed the board and produced a visible nonzero score (97 during its count animation) and displayed high score 100 (`passenger-diamond-scored.png`). This is visible game/input evidence under simulated restrictions, not just a gameReady log or a library pass.

The same projection PID 26791 remained alive and five reports accepted the exact beta without unavailable enabled groups. The crash buffer retained the previously documented 13:48 shell UiAction usage error; no newer AA/module crash appeared in the inspected buffer. DHU emitted audio-stream state messages, but audible output was not assessed. This short Diamond Rush session does not establish every game, network resilience, long-duration gameplay or physical rear-display behavior.

Beta self-update control follow-up: source build `7967b401889a9937cee683cea9879e4d95c5ced5293fb7c970351faaa77e3f54` passes all sixteen JVM tests and debug assembly. The new Keep the supported Android Auto build switch was visibly off by default, then enabled through the actual Settings UI; its saved preference is true. After fresh AA processes, the typed LegacyFrx minimum override executed and mtj.b reported installed 183165004 / minimum 183165004 / status 1, compared with installed 183165004 / minimum 2100000000 / status 2 in the preceding diagnostic build. DHU completed TLS and rendered the native Maps/media dashboard (`beta-update-control-dashboard.png`). No self-update status is forged; the flag adjusts the minimum before the normal comparison. A same-source off/on repeat and stable/legacy coverage for this new control remain to be checked. This resolves the observed beta projection blocker, not the pending gameplay check.


The current required-app hook deliberately excludes AA's own package from its status override. Decompiled beta mtj.b and twt.a compare installed package version with the required minimum and return a distinct out-of-date status. That exclusion explains why other required apps can appear satisfied while AA blocks setup, but does not yet explain the minimum being requested. Raw logs/runtime state remain in ignored local evidence. A mistakenly invoked shell UiAction helper omitted its required text argument and generated a shell-process exception; this is not an AA/module crash and the crash buffer is therefore not claimed empty for this attempt.

Settings startup timing comparison at source `7f8b625` / API 36 / exact 18.2: alternated Vector module disabled/enabled across eight launches, force-stopping AA before each launch. The first pair was designated warm-up before measurement. The public DefaultSettingsActivity is a redirect and returned no TotalTime; that preliminary attempt was rejected and module enablement restored. The measured target was the observed Material3SettingsActivity, invoked with `am start -W`.

| Module mode | Warm-up TotalTime (ms) | Three measured TotalTime samples (ms), in run order | Median (ms) |
| --- | --- | --- | --- |
| Disabled | 869 | 853, 831, 751 | 831 |
| Enabled | 1286 | 1262, 1332, 1251 | 1262 |

The median enabled-minus-disabled difference was 431 ms in this small VM sample. Raw ActivityManager output is retained in local `settings-startup-comparison.json`. Vector CLI state changes succeeded, AA was stopped before each launch, the final module state is enabled, and the crash buffer was empty. Existing system-server integration was not removed/rebooted between modes, host/other VM load was not isolated, and each mode has only three measured samples. This is a settings-activity launch comparison, not a pure hook-cost estimate, physical-device benchmark, DHU connection latency or sustained stability pass. It identifies a measurable difference for later profiling without attributing it to a particular adapter.

Unified-freshness runtime follow-up at source `7f8b625`: installed the debug APK on API 36 / exact 18.2 and opened WelcomeActivity. Starting the provider loaded the new module source automatically in this run; the welcome screen showed Module loaded and the saved state identified build `471bb0dde3cb2ae56d66f071d9fe50f12b49855feb57de420bb51b8ec4b7ea6e`, boot 14, with matching update identity. Settings then saved a fresh JSON document through the picker; the pulled/parsed export had the same build ID and `reportsMatchCurrentInstallation: true`. Only the provider report was present in that generation, consistent with checking loaded state rather than full projection. The crash buffer stayed empty. No stale-report UI state was observed in this run; negative generation cases are covered by the new unit tests and the earlier pre-consolidation export control, not inferred from this positive run.

Report-freshness consolidation: WelcomeActivity and the diagnostic exporter now call the same AppState predicate backed by pure `ReportIdentity`. Six new JVM tests cover matching state, same-version/different-source and missing-source reports, changed module/AA package update times, another or unknown boot, reports not later than both package updates, missing AA and empty state. All sixteen JVM tests and debug assembly pass. The predicate also brings the welcome screen's module-update generation check into line with the exporter. This is unit/build evidence; runtime export controls recorded below precede this consolidation and must not be relabeled as validation of the new APK.

CI definition validation: the source-only Windows workflow passes actionlint v1.7.12. Its exact Gradle task set (`testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs`) passes locally with JDK 17; ten JVM tests report zero failures/errors, and unsigned release/vital lint complete. This includes the diagnostic-export source at `3f4e32b`. The hosted checkout/JDK/SDK provisioning path has not run on GitHub, and no workflow has been pushed or dispatched. Do not equate local task validation with a hosted CI pass or runtime compatibility.

Diagnostic-export implementation check: ten JVM tests and debug assembly pass. On API 36 with exact 18.2, the Settings → About action opened Android's CreateDocument picker and saved valid JSON to local Downloads. Immediately after updating the module, the first export correctly set `reportsMatchCurrentInstallation` false for retained old-source reports. After Vector module enable and fresh AA processes, the second export set it true and identified source build `acfa280b150b9ef76a7634d2a641aa6c8628cd974ebf21a5634bb4a70d9c2633`. Both exports were pulled to ignored local evidence and parsed. Export keys match the intended build/SDK/AA/registration schema; no settings, app lists or raw logs are included. The Android document provider chose a numbered filename when the first already existed. The crash buffer stayed empty. This export validation does not repeat projection acceptance for the newly built source.

Current-source stable API 36 native-feature repeat: replaced the beta user update with the exact 18.2 base and selected splits using a lab-only downgrade, without clearing application data. Fresh DHU protocol 1.7 / TLS 1.2 projection rendered the native Maps/media dashboard with stock shortcuts and the added recents button (`stable36-native-dashboard.png`). With Open apps layout and Start on the app launcher both false, the launcher retained Car Optimized Apps, Entertainment Apps and Phone Apps (`stable36-native-tabs.png`). Selecting Entertainment showed GameSnacks in that tab (`stable36-entertainment.png`); selecting Phone Apps showed Clock and Chrome first (`stable36-phone-apps.png`). Recents rendered a tracked Maps card alongside the native rail (`stable36-native-recents.png`). Five fresh reports identify exact profile 18.2.664624-arm64-api32 and current module build `9d922c6379eeb7d72ad1779cdf99cd0612f7e00cae8841ac9de182df2f71eed7`, with no unavailable enabled groups. The crash buffer was empty. These frames validate stable native-tab preservation and native-layout/recents coexistence; they do not establish every layout size or every setting combination.

Current-source stable smoke repeat on API 34: installed the exact 18.2 base plus ARM64/en/xxhdpi splits as an update over the private 17.6 system mount. Package inspection distinguishes active 18.2 from the retained system copy. DHU on forwarded port 5278 completed protocol 1.7 / TLS 1.2 and rendered the launcher (`stable-current-api34.png`); selecting recents rendered its empty state (`stable-current-api34-recents.png`). Runtime state identifies module build `9d922c6379eeb7d72ad1779cdf99cd0612f7e00cae8841ac9de182df2f71eed7` and five fresh exact-18.2 reports (projection 9191, shared 9176, car 9326, watchdog 9602, provider 9907), with no unavailable enabled groups. The crash buffer was empty. API 34 shows the older launcher presentation, so this is not evidence for the three-tab/native-layout coexistence requirement on API 35+; repeat that case on API 36. The separate beta VM was retained.

Beta media-close check with the declared local fixture: selecting its Car Optimized Apps icon rendered `Synthetic fixture track / Local test only` (`beta-media-fixture-open.png`), with fixture PID 1819. Recents showed its labeled card (`beta-media-recents.png`). Pressing that card's close control removed the card (`beta-media-closed.png`) and, after asynchronous cleanup, `pidof` found no fixture process. A further query after a 20-second observation period still found no process. Selecting the icon explicitly again created PID 20351 and rendered the same media screen (`beta-media-reopened.png`); the crash buffer remained empty. This covers a paused synthetic MediaBrowserService, short reconnect suppression and explicit reopening on the beta, not active audio playback, every media service or long-duration reconnection.

Beta phone-head-unit lifecycle follow-up: the existing session was stopped with Back, then HeadUnitActivity was started again and allowed to render the complete native Maps/media dashboard (`beta-lifecycle-restart-ready.png`). After each stop, a later socket query found no listener on 5277. The same AA projection PID, 6219, survived both stops and the restart. The crash buffer was empty before and after the sequence. Vector logged `phone screen: handled developer-server shutdown race` at 13:18:58 during this check. The runtime state contains source build ID `9d922c6379eeb7d72ad1779cdf99cd0612f7e00cae8841ac9de182df2f71eed7`. This validates short repeated lifecycle handling on the exact beta in this VM; it does not establish long-duration, audio or physical USB stability.

Current scope also includes the user-supplied 18.3.165004 daily beta, as a separate exact artifact after the stable milestone. See research/android-auto-18.3-beta.md. Do not infer beta support from the stable build results.

## Environment and artifacts

Selected local frames, runtime state, diagnostic exports, timing data and build/test results are indexed by byte count, SHA-256 and module source ID in [evidence-index.json](research/evidence-index.json). Raw files remain ignored/outside Git. Verify their retained bytes with `./scripts/Test-EvidenceIndex.ps1 -LabRoot 'ABSOLUTE_TASK_LAB_PATH'`. The index is a checkpoint, not a complete archive or an independent compatibility verdict. Subsequent builds can replace generated test XML; a resulting mismatch means the retained file differs, not that the earlier observation has been reproduced.

See `research/baseline-2026-12-10.md`, `research/virtual-lab.md`, and `development.md`. Exact latest stable milestone: AA 18.2.664624, long version code 182664624, base SHA-256 `978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934`. Primary initial lab is Android 14 / API 34 x86_64 with ARM64 translation, Magisk 29.0, Vector 2.2 / 3080 / API 102, and Windows DHU 2.0.

## Build and unit checks

- Untouched upstream debug and release builds: passed.
- JDK 17 baseline debug build: passed.
- Compatibility foundation unit suite: 5 tests, 0 failures, 0 errors; debug assembly passed.
- Build-script smoke check (`-Tasks help`): passed.
- Report serialization follow-up: unit suite and debug assembly passed.
- Typed flag getters and per-override tracing: unit suite and debug assembly passed. Boolean, Long and Double override callbacks observed during DHU projection.

Known environmental test failure: the host's PATH was embedded into a malformed test-worker Java argument. A scoped minimal PATH and fresh Gradle daemon resolved it; see `development.md`. A temporary compilation failure occurred while an early build overlapped edits to the reporting constants; subsequent completed-source builds pass. Do not edit application source while its validation build is still running.

## Runtime observations, 2026-12-10

| Check | Result | Meaning and limit |
| --- | --- | --- |
| Root and Vector after cold boot | Pass | `magiskd` and `vectord` present, system-server injection logged |
| Real AA mounted as privileged system app | Pass | Same verified APK/splits replace the emulator stub through a VM-only module; package flags show SYSTEM / PRIVILEGED / UPDATED_SYSTEM_APP |
| Automotive projection role | Pass | Role holder is AA after normal role assignment in the VM |
| DHU connection and TLS | Pass | Protocol 1.7 and TLS 1.2 negotiate; this alone is not a projection result |
| DHU rendered dashboard, module disabled | Pass | Actual frame contains navigation/media cards and rail; Maps permission was then granted in the empty VM |
| DHU rendered launcher, module disabled | Pass | App grid captured; establishes the control |
| Original module on AA 18.2 | Reproduced failures | NoSuchMethodError and wrong protobuf field type in projection/car/shared processes |
| Exact artifact profile selection | Pass | Correct digest/profile logged in the VM |
| First two object flag accessors | Installed, insufficient | Typed cache paths bypass them; a rendered stock launcher did not prove flag behavior |
| Five flag accessor registration | Pass | New typed getters and object getters register in provider/projection/car/shared/watchdog processes |
| Primitive override callbacks | Exercised | Real projection logs show Boolean/Long/Double overrides applied, including telemetry sampling and widescreen breakpoint; values are not logged |
| Process-report retention after serialization | Pass | All five process entries coexist in the stored report |
| Welcome compatibility status | Pass | Displays Some hooks unavailable; does not report full compatibility |
| Framework telemetry-bind callback | Exercised | Logs blocking matching Clearcut/usage/client-telemetry service actions; not a comprehensive claim about network telemetry |
| Projection with initial migrated hooks | Pass | Dashboard and launcher still render; unmigrated features are explicitly unavailable |
| Phone Apps on API 34 | OS prerequisite unmet | Static code requires API 35+; use a newer VM for feature validation |

No account or real user contacts/messages were added to the test VM. VM-only permissions and notification-listener access were necessary for onboarding. The test image already contained Maps, Google app, TTS, and media apps.

## Local visual evidence

Frames remain in the checkout's ignored `re/` directory; they are test artifacts, not bundled application assets. The Maps location is the emulator's simulated location, not the operator's physical location.

| Frame | SHA-256 | Observation |
| --- | --- | --- |
| `dhu-baseline-2.png` | `0c100dc5d1297c577c80f1a1bd294bdd4cbe1c68ee4d5fae8e48e930e6818f53` | Module-disabled rendered dashboard before Maps permission |
| `dhu-baseline-launcher.png` | `7301eb36ea6126816888e944b3eef6272faa0eb15b306450e888edca90fce6f4` | Module-disabled launcher |
| `dhu-flags-dashboard.png` | `d4f040c560830ea414aa0d4a72518dc4a3521407fd29e37503beaaf9518a0019` | Rendered dashboard with initial migrated object hooks |
| `dhu-flags-launcher.png` | `fc9b8d9a7c5caeed520775b5bc46c9b20d794126c1b0fe82a3c373b5917197a1` | Stock launcher with only object hooks; helped expose the missing typed path |

## Remaining acceptance work

Validate user flag behavior and Phone Apps on API 35+, exercise unknown-build rejection and stale-report paths in the VM, migrate all remaining feature groups with preflight/dependencies/rollback, perform legacy regression, measure overhead/stability, and finish release signing/update-channel/rollback documentation. A current development APK is not a completed release candidate.

## Android 16 development checkpoint

Root/Magisk 29, Vector 2.2-3080, exact AA 18.2 base and selected splits, DHU 2.0: completed boot and rendered map/media dashboard verified. VM package-specific permission allowlist and correct SELinux file labeling were required; see virtual-lab notes.

| Feature/check | Observed result | Remaining limit |
| --- | --- | --- |
| Phone Apps enable flag and filter | Callbacks execute; Phone Apps tab visible | Prerequisite satisfied on API 36 |
| Required-app package status and assistant availability | Callbacks execute; projection continues | Missing-app scenarios and Maps customization still to exercise |
| Launcher tab arrangement | Entertainment tab removed; GameSnacks appears in optimized grid | Other layouts still to exercise |
| Refactored native-app validation | Native override executes; Phone Apps grid populates with installed apps | More app/category coverage needed |
| Car declaration validation | Check executes and fails closed on exception | Positive/negative fixture apps still needed |
| Native app launch | Google Clock launches and renders in DHU; activity on projection display confirmed | Other apps and input still to test |
| Native app rail | Constructor callback executes, but Clock frame lacks launcher/rail controls | Not a pass; investigating constructor delegation/inlining |
| Frame-rate cap | Builds and unit tests pass | Preference-enabled DHU negotiation still pending |

A DHU connection attempted immediately after restarting the network service connected without completing protocol negotiation. Reconnecting once the service was running completed TLS and projection. Do not treat TCP connected as equivalent to a usable session.

Frame-rate runtime check: enabling the existing `lighter` preference in the empty API 36 VM exercised `jtq.a(yrt)`, logged the cap callback, and Android Auto's `CAR.WM.FrameRateLimit` reported a 30 fps limit (and a lower 20 fps idle state). Virtual Android display metadata still advertises 60 Hz and is not the encoded transport rate. Full negotiated-stream/capture verification remains separate. The task-local settings XML was staged only in this test VM; early processes briefly retained the prior settings, so preference-change testing must restart and inspect every relevant process after propagation.

Native rail follow-up **passes for Clock on this DHU layout** after intercepting the directly called ComponentName constructor too. `dhu-api36-clock-two-constructors.png` shows the app above a visible control rail. Native app launch, rendering, and this rail behavior now have visual evidence; broader apps/layouts and toggle-off regression remain pending.

After a cold boot restored `magiskd` and `vectord`, the module's own welcome screen reports Enabled in Vector. Its settings screen confirms 130% scale and Clock/Chrome pin order. Fresh AA processes execute the selected default-media callback; Phone Apps visibly lists Clock then Chrome ahead of the remaining original order. Launching Clock exercises the density adapter and creates its 800x400 native display at 260 dpi. After native-app hosting, only one initialization per primary AA process is logged and no new ClassNotFound registration failures occur, validating the primary-application guard in this scenario.

The assistant producer callback executes, but a News shortcut remained visible in the tabbed launcher; that is not a pass. A final-grid filter now complements the producer filter to cover cached/inlined paths and logs actual removal counts. Behavioral validation of that correction is pending.

Assistant check clarification: the retained News tile was identified as Google's separate NewsMediaBrowserService, not the synthetic NewsAssistantAction. Producer removal counts and service inventory support the original shortcut-only behavior. The redundant experimental grid filter is removed; no additional media-app exclusion is added.

## Phone-screen runtime checkpoint

With the migrated phone-screen group installed, normal DHU projection still renders. Runtime logs show loopback binding, connection-type handling, and installation of the additional pinned client-certificate policy. Launching AA Mods' HeadUnitActivity after disconnecting DHU completed AA onboarding for the separate AA Mods head unit and rendered the map/media dashboard on the VM's physical display. This exercises the local Unix socket link, AA-side loopback connection, TLS, and the module's decoder/rendering path. `phone-headunit-api36-dashboard-2.png` records the rendered view. USB-change simulation, repeated start/stop, and audio/input still require explicit checks.

Eight JVM tests now pass: the five compatibility/registration tests plus three TLS policy tests. They check exact-pin client acceptance through all entry points, rejection of unrelated/empty clients, and preserved server validation. The unrelated public certificate fixture was generated for tests only; its temporary private key was discarded and is not tracked.

On-phone touch check: tapping the visible launcher control through the physical display opened the projected app grid; `phone-headunit-api36-launcher.png` records the resulting frame. This exercises the module's touch transport, not just passive video rendering. Root/Vector remained active during this run.

Phone-screen shutdown check: returning from HeadUnitActivity closed TCP 5277 after asynchronous cleanup. A second launch is being checked separately; an immediate socket query during cleanup is not a failure until the asynchronous stop has completed. The listener observed while running was `[::ffff:127.0.0.1]:5277`, confirming loopback binding.

Startup runtime check on API 36/DHU: a fresh connection opened directly on the tabbed launcher. Startup-region and autoplay-opt-out callbacks executed; all five process reports register startup, tracking and resolution without failures. The resolution preference was changed through the actual settings picker to 480p and persisted. Registration alone does not establish a negotiated resolution cap: no preference-override callback was observed yet with the default developer-head-unit offering. Preserve that distinction in the compatibility matrix.

The second on-phone head-unit start also rendered the dashboard after the prior session's listener closed. Map/media and launcher frames cover horizontal and vertical rail layouts in this lab; they do not certify every head-unit size.

Recents runtime checkpoint: the new rail button appears, and opening it with no tracked apps renders the original Open apps / No open apps screen. All five process reports register recents without failed groups. Populated-list/close/media cases remain in progress.

Shutdown crash review corrected the earlier cleanup observation: the listener closed, but AA's own worker subsequently crashed twice in the projection process (11:11:09 and 11:14:40) with a null ServerSocket.isClosed() dereference. The 18.2 service clears field c on shutdown while xzi.run case 7 reads c in its accept-loop condition. The adapter now preflights that exact worker/fields and handles only that NPE after a shutdown request, with c null and a matching run frame. It preserves unrelated errors and original shutdown behavior. Focused classifier tests and repeated runtime stop checks are being run. A closed TCP listener alone was insufficient stability evidence.

The shutdown-race classifier adds two passing tests, bringing the current JVM total to ten. The guard checks shutdown state, missing socket, exact NPE message and a matching worker run frame; other error types/messages/workers and non-shutdown cases remain visible. Runtime repetition still needs to confirm the new guard, rather than only the classifier.

Populated recents runtime check: opening Maps then Clock produced two cards, newest first, and the rail showed the same two open apps. Closing Clock through its card returned directly to Maps alone. `pidof com.google.android.deskclock` returned no process afterward, confirming the root-assisted close path in this empty VM; no new projection crash appeared. Close-all and media-reconnection checks are separate.

Close-all check: from the remaining Maps card, Close all returned to the launcher. App process existence alone is not a permanent-stop guarantee: Android's stop-app intentionally preserves scheduled work, so a background process may restart independently. The projected screen and tracked app list are the behavioral checks; media reconnect prevention needs its own case.

With the shutdown guard installed, the on-phone session rendered, closed its listener, and the exact race was handled in xzi.run without terminating the projection process. A second start/stop also completed with no newer crash entry; the same projection PID remained alive. This validates the targeted guard for the observed race, not a general claim that all Android Auto exceptions are ignored.

Synthetic messaging now reaches the AA 18.2 pipeline: GH.MsgNotifParser selects MessagingStyle and the migrated notification hook logs `suppressed MESSAGING` with mute enabled. This is stronger evidence than Android merely posting the notification. No real message or account was used. Positive call/media/navigation categories and mute-off behavior are being checked separately.

Notification follow-up: Android 16 rejects the fixture's CallStyle notification before posting because it has no foreground service, user-initiated job or full-screen intent. Those crashes belong to the fixture, not Android Auto. A posted media notification did not reach the category callback, so it is not evidence that MEDIA is retained. With mute switched off in the actual settings UI and AA restarted, all process reports correctly show notifications disabled, but the OS reports AA's listener snoozed/unbound (`META_DATA_DEFAULT_AUTOBIND=false`). No visible-message baseline is claimed for that run. Repair the fixture/lifecycle setup before assigning positive-category or mute-off visual passes.

After completed boot and a fresh warmed-up DHU connection, mute-off messaging **does pass visually**: `dhu-mute-off-message-warm.png` shows Fixture sender with Play aloud, Reply and Mute controls. The parser logs MessagingStyle again. Together with the earlier enabled-filter callback, this establishes the intended on/off difference for this synthetic message. It does not validate call/media/navigation categories.

MicroG checkpoint: official MicroG-RE 7.6.0 universal APK, SHA-256 `f645712eabd351449636ec7c67b6438082d33916160620ca8e4b8670b08a77d1`, signer SHA-256 `0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7`, was installed in the empty API 36 VM. Settings detects 7.6.0; the switch was enabled through the UI and location permissions granted. With Vector CLI scope `system/0`, boot logs from system_server confirm exact AA identity accepted and the permission/role adapters installed. Fresh AA processes redirect Phenotype services/providers, Chimera and location services, and execute the additional Google-signed Maps/Google-app acceptance path. A warmed-up DHU connection completed TLS and rendered the launcher (`dhu-microg-warm-connection.png`). This is a Google-APIs image with renamed microG alongside stock Play Services; it does not certify a microG-only ROM or establish that every service uses microG. An early-boot attempt stalled before protocol negotiation; an ANR trace caught AA waiting for its own shared-preferences provider. The main thread later recovered, and reconnecting rendered successfully. Keep that startup limitation visible.

## Candidate follow-up

The 0.2-rc1 candidate cold-booted and rendered through DHU on API 36, with all five AA process reports matching the exact 18.2 profile and no unavailable enabled groups. Its welcome page reached Module loaded. An in-place module rebuild then reproduced Vector retaining the previous loaded module while new app code was installed; the welcome page correctly showed Not yet after the source-build-identity fix. Reports now carry a deterministic production-source build ID and the Android boot count. The bridge rejects a different/missing build ID, and the UI rejects reports from a different boot. Cross-boot reports previously persisted alongside new reports; that evidence must not be interpreted as all processes currently alive.

Legacy smoke test: API 34 with exact 17.6.663454 and candidate 0.2-rc1 completed TLS and rendered its launcher after onboarding (`dhu-legacy17-rc1-ready.png`). Default enabled groups registered without failures; startup, autoplay and recents callbacks executed. Optional scale/pins/frame-rate/resolution/notification/microG adapters were subsequently staged in this empty VM; car and projection processes registered them without failures. Other retained process entries at that checkpoint were older/default reports, not proof of optional settings propagation to those processes. The legacy VM needed the lab permission XML, including MODIFY_PHONE_STATE, and correct system_file labels for the staged APKs. Merely installing a downgraded user update did not survive reboot over the newer system copy; the private system mount was changed to the exact older APK/splits before confirming the actual package version.

USB simulation: two root-issued USB_STATE broadcasts (connected/configured true then false) reached the 18.2 adapter, which logged developer connection preserved; the DHU frame remained rendered. This covers the simulated broadcast path, not physical USB/charger behavior.

Incoming call fixture revision now posts successfully on Android 16 after adding a local placeholder full-screen intent and granting the VM-only app-op. It still did not reach AA's call-category hook, so no call retention pass is assigned. A fresh synthetic message on the candidate again reached the pipeline and logged suppressed MESSAGING.

Expanded head-unit offering: tracked scripts/dhu/1080p-sensors.ini requests 1920x1080 at 60 fps with explicit driving/speed/gear/parking sensors enabled. DHU renders 1080p and AA logs 30/20 fps limits. The persisted 480p preference did not cap this developer connection, and no resolution-preference callback was observed; retain this limitation. Initial restrict/speed console commands on the default DHU configuration were not valid sensor evidence because those sensors are disabled by default. Keyboard screenshots from that first run do not establish moving-state behavior. The explicit-sensor run is a separate check.
