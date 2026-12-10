# Troubleshooting the local compatibility branch

Start with the exact AA version/base digest, Android SDK level, module source build ID and the symptom. In Settings → About, use **Save compatibility report** to save registration status to a destination you choose. Read the report before sharing it; choose local storage to keep it local. It excludes preferences, app lists, raw errors and logs. See [development](development.md) for its schema and limitations.

## Module does not load

Check root and module enablement in Vector, then confirm AA is in scope. An old injected process can continue using an earlier APK after an in-place module update. Restart AA and check the reported source build ID against the installed build rather than relying on the unchanged version label. In this lab, re-enabling the specific module through Vector refreshed its staged APK; a reboot was needed for system-server code. Follow the installed Vector version's own help instead of assuming CLI syntax.

The welcome screen checks source/version, package-update generation, Android boot count and report time. A stale report must not satisfy the check. Conversely, Module loaded establishes fresh registration reporting, not rendered projection or correct behavior of every hook. Check each relevant process and the [coverage matrix](compatibility.md).

If fresh processes stop receiving injection, inspect both Magisk and Vector daemon state. The lab encountered a Magisk daemon exit while older injected processes kept running. A cold reboot restored fresh injection there; its underlying cause is not established. Do not diagnose AA symbol mappings from a runtime that is no longer injecting the module.

## Some hooks are unavailable

Compare the base APK digest with the accepted artifact table. A similar version name, another architecture or another patch release is not sufficient. Unknown builds are intentionally rejected. Do not copy nearby obfuscated names into a profile to make the status green.

An installed group's status only means registration succeeded. Failed or blocked groups need their structural prerequisites and dependencies investigated separately. The sanitized export omits raw failure messages; controlled local Vector logs may be needed for deeper analysis. Keep raw logs and proprietary APKs outside Git and avoid exposing personal data.

## Head unit connects but shows no frame

Treat TCP connection, protocol negotiation, TLS and rendered output as separate stages. A successful socket connection alone is not projection evidence. In the VM, confirm the developer head-unit service is listening before starting DHU, and use an explicit ADB serial/forward when multiple VMs exist. Preserve persistent DHU stdin: an EOF exits the head-unit process.

DHU 2.0-windows uses `-h` for headless mode and `--help` for help. Its console screenshot path should avoid spaces. Take a later frame after startup has settled; this lab observed incomplete first frames before the full dashboard/rail rendered. Use the existing [lab instructions](research/virtual-lab.md) rather than changing phone package privileges on a personal device.

The short lifecycle checks verify a closed listener after asynchronous cleanup and a rendered restart. An immediate socket query during cleanup is inconclusive. The targeted shutdown guard does not hide unrelated exceptions; inspect the crash buffer and process identity when diagnosing another failure.

## New tabs or layout are missing

The accepted stable/beta API 36 runs retain all three tabs. API 34 produced the older launcher presentation, so absence of the newer UI there is not equivalent to a tab-removal regression. Phone Apps discovery also has platform prerequisites. Check the tested OS/artifact combination first.

Open apps layout controls the legacy replacement layout independently of recents tracking. Its default preserves the old layout. The native dashboard/shortcuts and recents were observed together with Open apps layout and Start on the app launcher disabled. Earlier screenshots showing Entertainment merged away are historical and superseded by the current implementation.

## Build or install problems

Use the pinned wrapper with JDK 17 and SDK platform 36. On this Windows host, malformed PATH entries caused a test-worker JVM argument failure; `scripts/Invoke-Build.ps1` provides a scoped minimal PATH without changing global configuration. A separate observed Gradle stall occurred in native filesystem detection before configuration; `--no-watch-fs` allowed the same tasks to complete. These failures have distinct evidence and are not Kotlin compiler errors.

A local debug APK has a different signing identity from the maintainer's release. Do not uninstall an existing user installation automatically to bypass a signing mismatch. Follow the preference-preserving migration and rollback guidance in [release policy](release.md). The unsigned release APK cannot be installed until an explicit external signing workflow is chosen.

## Test evidence and remaining limits

Use [testing](testing.md) for chronological source-specific observations and [acceptance audit](acceptance-audit.md) for open requirements. A setting that persists or an adapter that registers does not establish negotiation behavior: the resolution preference still lacks an observed override in the DHU developer connection. Likewise, stock GMS/microG coexistence is not a microG-only ROM certification, and a synthetic paused media fixture does not establish active audio or all service reconnect behavior.


## Slow startup or System UI ANR in the API 36 lab

The rc5 stable boot-20 run records System UI/Phone/other-service failures, a missed twenty-second teardown acknowledgement and later an Android-killed AA shared provider. A fully rebooted AA-Mods-disabled control (boot 21) also records system_server pre-watchdog, System UI/Phone/GMS/Bluetooth service failures. These broad boot symptoms do not require module injection, but the control does not measure additional AA/module startup cost or establish a precise environment cause. A warm retry renders; neither that retry nor an empty earlier crash buffer converts the cold failure into a pass.

Preserve the device boot count, Vector enable/scope state, ANR subjects/stacks and timestamped startup stages. Wait for framework and UI readiness before an app-start attempt; ADB becoming online or sys.boot_completed alone may precede usable System UI in this VM. Do not mask failures by broadly suppressing exceptions or increasing every timeout. The [candidate validation](candidate-validation.md) retains the current qualified result.
