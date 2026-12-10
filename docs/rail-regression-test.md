# Required rail layout and input regression

Run this gate for **every newly supported exact Android Auto artifact**, and repeat it for existing profiles whenever rail, recents, focus, density or layout code changes. A successful build, hook report or screenshot from another version cannot pass this gate.

## Automated geometry checks

Debug builds emit bounded `rail-layout-test` measurements after real layout. `RailLayoutContract` rejects overlapping/clipped/missing controls and a recents icon whose measured dimensions, offset, gravity or padding differ from the native button. JVM fixtures explicitly reject the observed stacking, tiny-icon and left-alignment regressions and accept separate horizontal/vertical controls. Release builds do not run the measurement listener.

Before opening a fresh projection session, record the start marker using the **device clock**, which is also used by runtime probes: `$since = [long](& $adb -s $serial shell date '+%s%3N')`. Check the ADB command succeeded and returned a numeric timestamp; `$adb` is the SDK platform-tools executable and `$serial` is the target VM. Do not substitute the PC clock: a live legacy check found its VM about 21 seconds behind the host, causing fresh evidence to be rejected. After the offered layouts settle, run this from the checkout with the **actual current** source-build ID and exact profile:

```powershell
./scripts/Test-RailLayout.ps1 -Serial emulator-5584 `
  -Profile 18.3.165004-daily-arm64-api32 -ModuleBuildId <64-character-source-build-id> `
  -SinceUnixMs $since -Orientations horizontal,vertical
```

Missing fresh evidence or any reported violation fails the command. Do not waive a failure because the screenshot looks close. Repeat per layout/setting/connection scenario; a geometry pass does not replace separate activation, focus, crash and screenshot checks below. Keep the output with each version's test evidence. The first live negative control caught a six-pixel recents offset (`icon-alignment`) after matching its icon size, demonstrating the check can reject the actual developing UI.

For controller sessions also pass `-Controller`; it requires a fresh debug focus event identifying the added Recents wrapper on the same profile/source. Rotate in both directions and inspect the focus ring before pressing. In the verified left-hand horizontal arrangement, Recents is immediately **left** of the microphone: rotation left selects it. Rotation right from the microphone goes toward native shortcuts and does not prove that Recents is unreachable. Controller click must then visibly open Open apps; retain that frame and input trace. A focus-event assertion alone does not certify activation.

Focus events carry orientation; each requested orientation needs its own fresh event. In the verified vertical arrangement, rotation right from the microphone selects Recents. Inspect the live order rather than assuming it matches horizontal. Run `./scripts/tests/Test-RailLayout.Tests.ps1` for the eight positive/negative evidence-runner checks (also in CI). `-LogPath` explicitly replays retained probe logs; `-Serial` reads the live VM. Replay verifies the supplied evidence only and does not launch a new runtime test.

Record the exact AA base digest/profile, Android/Vector versions, module source-build ID and APK hash. Capture the initial crash buffer and projection PID. Use separate DHU sessions with `scripts/dhu/480p-sensors.ini` (touch) and `scripts/dhu/480p-controller.ini` (touch plus controller). Also exercise a vertical rail using the 1080p offering; record actual negotiated layout rather than assuming resolution guarantees orientation.

For each offered layout, check native dashboard, launcher and Phone Apps where supported, with Recents enabled. Repeat with Open apps layout both off and on. Retain all native categories available on the target.

1. Capture the whole projected frame after layout settles and again after switching screens.
2. Launcher, Recents and microphone must have distinct, non-overlapping visible and clickable areas. No stacked icons on horizontal rails; vertical rails must have intentional separate rows. No clipping against the display edge, shortcuts or status area.

   Inspect the actual microphone glyph after entering Recents, after leaving Assistant and after controller focus changes. Debug `microphoneDrawing` records view/drawable state but cannot prove the final composited pixels are visible. A valid container with a missing glyph remains a visual failure even if its touch target works.
3. Touch Launcher and Recents separately and verify the corresponding screen. Activate the microphone separately and verify its own response; do not infer correct hit targets from appearance alone.
4. With controller enabled, use `dpad rotate right`, `dpad rotate left`, `dpad click` and `dpad back`. Verify visible focus movement and activation of native rail controls and Recents, without replacing the native focus-wrapper contract.
5. Repeat after reconnect, process restart and a fresh layout. Compare projection PID and crash buffers; a restarted process showing a new frame does not erase an earlier failure.
6. Save before/after frames, input command trace and result for each cell below. Mark unsupported native Phone Apps/rail offerings explicitly. An unoffered layout is unverified, not passed.

| Exact artifact | Touch horizontal | Controller horizontal | Vertical | Native/Open apps layouts | Result |
| --- | --- | --- | --- | --- | --- |
| 17.6.663454 | 826f4b measured geometry and rendered spacing pass | 826f4b orientation-specific focus, visible ring and click → Open apps pass | 826f4b geometry/focus/ring/click pass | Configured legacy layout checked; one reconnect retains PID; alternate settings and independent touch targets pending | Open |
| 18.2.664624 | 494aa6 spacing/touch pass; c4fb32 measured horizontal geometry pass | c4fb32 focus trace, visible Recents ring and controller click → Open apps pass | 826f4b vertical geometry, orientation-specific focus gate, visible ring and controller click → Open apps pass | Native layout checked; 826f4b Open apps horizontal/vertical geometry/focus/click and horizontal Phone Apps touch pass; one reconnect retains PID | Open: remaining hit targets/lifecycle combinations |
| 18.3.165004 daily | Earlier dd4064 spacing/touch pass; 826f4b native-control horizontal geometry pass | 826f4b orientation-specific focus, visible ring and controller click → Open apps pass | 826f4b geometry/focus/ring/click pass | Open apps layout both orientations checked; one reconnect retains PID; native-layout current controller repetition pending | Open: remaining hit targets/settings/lifecycle combinations and earlier reconnect failure |

Current failures and repair evidence are recorded in [testing.md](testing.md). Release acceptance requires resolving failed supported scenarios, not suppressing the native exception. Visual review is required alongside runtime checks; this procedure does not claim an automated pixel assertion.
