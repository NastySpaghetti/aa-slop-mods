# Required rail layout and input regression

Run this gate for **every newly supported exact Android Auto artifact**, and repeat it for existing profiles whenever rail, recents, focus, density or layout code changes. A successful build, hook report or screenshot from another version cannot pass this gate.

Record the exact AA base digest/profile, Android/Vector versions, module source-build ID and APK hash. Capture the initial crash buffer and projection PID. Use separate DHU sessions with `scripts/dhu/480p-sensors.ini` (touch) and `scripts/dhu/480p-controller.ini` (touch plus controller). Also exercise a vertical rail using the 1080p offering; record actual negotiated layout rather than assuming resolution guarantees orientation.

For each offered layout, check native dashboard, launcher and Phone Apps where supported, with Recents enabled. Repeat with Open apps layout both off and on. Retain all native categories available on the target.

1. Capture the whole projected frame after layout settles and again after switching screens.
2. Launcher, Recents and microphone must have distinct, non-overlapping visible and clickable areas. No stacked icons on horizontal rails; vertical rails must have intentional separate rows. No clipping against the display edge, shortcuts or status area.
3. Touch Launcher and Recents separately and verify the corresponding screen. Activate the microphone separately and verify its own response; do not infer correct hit targets from appearance alone.
4. With controller enabled, use `dpad rotate right`, `dpad rotate left`, `dpad click` and `dpad back`. Verify visible focus movement and activation of native rail controls and Recents, without replacing the native focus-wrapper contract.
5. Repeat after reconnect, process restart and a fresh layout. Compare projection PID and crash buffers; a restarted process showing a new frame does not erase an earlier failure.
6. Save before/after frames, input command trace and result for each cell below. Mark unsupported native Phone Apps/rail offerings explicitly. An unoffered layout is unverified, not passed.

| Exact artifact | Touch horizontal | Controller horizontal | Vertical | Native/Open apps layouts | Result |
| --- | --- | --- | --- | --- | --- |
| 17.6.663454 | Pending current repair | Pending | Pending | Pending | Open |
| 18.2.664624 | Pending current repair | Pending | Pending | Pending | Open |
| 18.3.165004 daily | Horizontal controller-session touch targets/layout pass on dd4064 build | Native launcher focus/Exit activation pass; added Recents rotary activation pending | Native dashboard/Clock rail spacing and Recents touch pass at 1080p | Native layout checked; Open apps layout pending | Open |

Current failures and repair evidence are recorded in [testing.md](testing.md). Release acceptance requires resolving failed supported scenarios, not suppressing the native exception. Visual review is required alongside runtime checks; this procedure does not claim an automated pixel assertion.
