# Rail ownership development follow-up

Source `2a6eaf1`, module build `898fc65877998a07a091887299c3e02b133ecc3f3b0317e3d662303988184aaf`, debug APK SHA-256 `6adb4665f8841ffa7a6db7df30bd0689c7c1024d16272b1c886337b2d112df06`. Archive `artifacts/rail-owner-reattach-trial-2a6eaf1`. This retains a development rc7 label but is **not** frozen rc7/f975 initial trial.42 JVM tests/debug assembly pass in47s. The installed primary VM APK is independently hashed to these refined bytes. System_server773 still contains frozen rc7 hooks; AA processes load the refinement. No fresh-framework or cold-boot claim.

## Native-layout compatibility smoke check

Exact stable18.2, Open apps layout OFF:480p protocol1.7/TLS1.2 and independent display0 placement1796943047972 pass. Initial partial-layout frame is excluded; a fresh complete rail probe appears1796943082311. Horizontal geometry1796943087236, ordered microphone→Recents→launcher→Recents, visible ring and three glyph checks pass. The immediate dial-activation capture still shows dashboard and is excluded as destination proof, although the app-list-rendered log later appears.

1080p reconnect negotiates/places setup on display0 at1796943164684, retaining projection12154. After fresh vertical readiness, geometry1796943204736, ordered focus, ring and glyph checks pass. Dial activation reaches a settled populated Maps Open apps list. Native Apps touch returns through dashboard to the three-tab launcher without hardware Back. Clock renders from Phone Apps on independently observed virtual display50/task510;12154 and system_server773 remain alive at that checkpoint.

These are compatibility smoke checks only: `railShowsOpenApps()` is installed only with Open apps layout ON. The OFF-mode checks do not exercise the changed owner/refresh path. This mismatch was identified during the test rather than presented as validation of the repair.

## Changed-path reconnect and shortcut refresh

The original module settings are captured before changing the layout option. Settings UI enables Open apps layout; an immediate file sample still shows its earlier value while the asynchronous write completes. A later fresh UI hierarchy and preference read confirm TRUE. That confirmed fixture is retained separately; the earlier sample is not used as proof. AA is restarted after confirmation, creating projection17475, with refined module build unchanged.

480p actual DHU negotiates1.7/TLS1.2 and reaches the legacy Open apps layout. Its launcher retains all three native tabs and shows only Maps in the mod's open-app shortcut rail, distinguishing it from native recommendations. Opening Phone Apps→Clock renders Clock and updates the rail to Clock then Maps. After normal DHU quit, the next actual480p DHU negotiates1.7/TLS1.2 and independently places setup on display0 at1796943514591, retaining17475. Fresh replacement-rail readiness appears1796943526563. The new rail has Maps then Clock after the new navigation activation. Recents touch reaches a settled populated two-app list. Closing Clock through its own close button leaves rendered Maps and removes Clock from the replacement shortcut rail. This exercises the changed binding path after view replacement, not merely controller geometry.

Normal quit retains17475 through the final scenario. The original Open apps layout OFF setting is then restored through Settings, and every saved module preference value is independently compared equal with the before fixture. AA is force-stopped afterward so hooks installed for the temporary ON fixture are not left running under the restored setting. No DHU remains active from this run.

## Limits

This verifies representative replacement-view refresh behavior on stable18.2, not deliberate scheduling of a stale queued refresh or every native same-view reattachment order. Legacy17.6 and beta18.3 still require the changed-path checks for these refined bytes before a replacement release freeze. Native startup/toll-status and VM cold-boot failures remain open; the guard is not claimed to fix them. The immutable rc7 archive and user's field APK remain unchanged.

## Legacy17.6 changed-path result

The refined APK is independently hashed on emulator-5582. Existing preferences omit Open apps layout, Recents and Start on launcher, so their established defaults enable them; no setting is changed. The saved microG flag remains true but its target package is absent. AA projection29807 loads the refinement; system_server601 retains older rc6 framework hooks from boot15. Actual480p DHU negotiates1.7/TLS1.2 and independent display0 placement passes1796943690328. Opening Maps then GameSnacks renders both and updates the open-app shortcut rail. Normal quit and reconnect retain29807; new actual DHU negotiates/places setup on display0 at1796943773059. The replacement rail retains both shortcuts. Horizontal geometry1796943811242, ordered controller traversal, visible Recents ring and all three glyph checks pass. Dial activation reaches a settled populated two-app list; closing GameSnacks renders Maps alone and removes its shortcut from the replacement rail. Normal quit retains29807. Module settings are byte-identical before/after. This is representative changed-path acceptance, not induced stale-queue/same-view-reattach scheduling or a fresh-framework claim. Beta refinement coverage remains pending.
