# Development and local validation

## Source checkout

Implementation branch: `codex/android-auto-compat`. Upstream baseline: `9c8eceb620e1a5bbec05e574217805b75fa5d68a`. Keep focused commits and preserve upstream history, licensing, and credits. No upstream PR/push/release during implementation.

The original planning workspace and upstream inspection clone are separate from the attached implementation worktree. Source documentation lives in this checkout. Proprietary APKs, tools, extracted/decompiled files, VM disks, raw logs, and local screenshots are excluded from Git.

## Build

Use a full JDK 17, Android SDK platform 36, and the checked-in Gradle 8.10.2 wrapper. The checked wrapper distribution checksum remains unchanged. The baseline uses AGP 8.7.3/Kotlin 2.0.21 and emits a known compile SDK support warning; this compatibility effort has not changed those plugin versions.

On Windows:

```powershell
./scripts/Invoke-Build.ps1 -JdkHome 'ABSOLUTE_PATH_TO_JDK_17'
```

The default tasks run unit tests and assemble the debug APK. Pass `-Tasks @('assembleRelease')` for a local release build. The upstream baseline signed its release build with the local debug configuration. This branch leaves release assembly unsigned; only the local debug APK is installable with the recorded development key. Neither supplies the maintainer's signing key or guarantees in-place updates over upstream releases.

The script scopes JAVA_HOME/ANDROID_HOME/PATH to the invocation and restores them on exit. A host PATH containing quoted/space-bearing entries caused a Gradle test JVM to interpret part of a path as its main class. A minimal task-local PATH and a fresh single-use daemon resolved that environmental failure; no global environment or Java installation was replaced.

Initial compatibility tests cover exact identity rejection, unknown-feature rejection, SHA-256 behavior, reverse-order hook rollback with preserved primary failure, and empty-registration rejection. Five tests passed at that initial checkpoint. Current rc9 clean-archive results are46 JVM tests across11 suites and42 source-only fixtures; see candidate-validation.md for tasks, signatures and identities. Tests do not certify Android Auto runtime behavior.

## REA and offline analysis

Use the connected REA MCP Android/signature tools where configured. During initial analysis the connected Android tool reported an unset JADX JAR; signature inspection worked. A local REA 7.1.0 CLI supplied the Android fallback using:

- full Temurin JDK 17.0.21.1+2;
- headless JADX MCP 0.8.0, SHA-256 `4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372`;
- local Node 24.24.0, because the host's Node 24.20.0 was below REA 7.1.0's supported floor.

Set JAVA_HOME and REA_JADX_MCP_JAR only in the analysis process. Preserve complete Evidence bundles outside Git and cite their IDs in mapping notes. Changing a child shell does not reconfigure an already running MCP server. Do not duplicate MCP registration just to repair a missing provider dependency.

JADX 1.5.7 is a supplementary offline exporter. Its full exports have decompilation failures; use REA method metadata and smali fallback for incomplete or ambiguous bodies. `scripts/class_candidates.py` ranks research candidates without accepting mappings.

## VM launch and recovery

After provisioning the isolated lab as recorded in `research/virtual-lab.md`:

```powershell
./scripts/Start-TestVm.ps1 -LabRoot 'ABSOLUTE_PATH_TO_TASK_LAB'
```

The helper launches only an explicitly named `AACompat...` AVD from the task-local AVD directory with a private ramdisk. It does not modify existing user AVDs. Run in an owned command session and retain its output to local evidence. Use `adb -s emulator-5582` consistently; never act on an unspecified connected device.

Before a cold shutdown, run `adb -s emulator-5582 shell sync`. After restart verify Magisk, Vector, module staging, the mounted APK directory, package flags, and the exact installed version before drawing conclusions. A staged module's installer success alone is not proof that its files persisted or mounted.

The working lab uses Magisk 29.0 and rootavd-updated commit `739d2b00dfdccd6fccaa2c3e1e908225cb957342`. Magisk APK SHA-256: `99d40df1a68a05a5e78452a9cd4f2d753434d7622baeeb44ea14ae8238c1a9ca`. Vector v2.2 build 3080 ZIP SHA-256: `9ee8323575d615f7b3f1076ff60b2a63a49390ef11881b52632311a37f6f79cc`.

## Projection and controls

DHU is at `SDK/extras/google/auto/desktop-head-unit.exe`. The installed SDK package reports DHU 2.0-windows, build 2022-03-30-438482292. Start Android Auto's `DeveloperHeadUnitNetworkService`, forward TCP 5277 with ADB, and run DHU `-h -a 5277` in a persistent interactive command session. Without persistent stdin DHU exits at EOF. `-h` is headless for this version; `--help` displays help.

Record controls with Vector module disabled before enabling a new build. Restart Android Auto and reconnect DHU after changing module state. A TCP/TLS handshake does not prove a rendered dashboard. Capture and inspect actual frames using the DHU `screenshot PATH` command. Use a valid path without spaces if that console cannot quote it.

The lab's real Android Auto APK is mounted as a privileged system app through a private Magisk module replacing the emulator stub. The automotive projection role can then be assigned normally. Notification-listener access and relevant runtime permissions must be configured inside this empty test VM. Do not apply these changes to a real user's device as part of lab setup.

The notification-listener component contains a `$` in its class name. Quote the complete component for the Android shell; an unquoted dollar expression produces the wrong component. Verify the resulting allowed-list entry instead of relying on the command's exit status.

## Diagnostics

In Settings → About, choose **Save compatibility report** and select a destination in Android's document picker. The JSON includes module version/source ID, Android SDK, AA version, exact profile/digest and allowlisted per-process registration states. It excludes preferences, installed-app lists, raw exception messages and logs. No new storage permission is required and the app does not upload the report. The chosen document provider controls the destination; choose local storage for a local-only export.

`reportsMatchCurrentInstallation` is false when the saved state belongs to another module build, package update or Android boot. Even when true, retained process reports do not establish that each process is alive or that callbacks were exercised. `installed` means registration only. The export reduces failure messages to their status category to avoid disclosing arbitrary exception text.

Vector CLI `/data/adb/lspd/cli` exposes status, module enable/disable, scope, and logs. Inspect help from the installed CLI instead of guessing its subcommand flags. Hook logs are under `/data/adb/lspd/log`.

Vector redirects the module's preferences to `/data/misc/<Vector-generated-id>/prefs/uk.noammm.aamods/`. The private app-data path is not a reliable place to look for reports in this runtime. Discover the task VM's actual path and read `state.xml` there. Do not hard-code that generated ID into application code.

Reports are registration evidence, not proof of callback behavior. The welcome screen now distinguishes loaded state and unavailable hooks. Validate report generation after both module and Android Auto updates and inspect each relevant process separately.

`scripts/android/UiAction.java` is a local shell-owned Android accessibility helper for the VM, not an app feature. Compile with JDK 17 against the SDK android.jar, convert with D8 min API 34, package classes.dex in a JAR, and push it under `/data/local/tmp`. The command takes `inspect|click PACKAGE EXACT_TEXT`, searches accessible windows on all displays, and rejects ambiguous or non-clickable matches. Always specify the observed target package; text alone can match another app's setup button.

## Build checks in CI

`.github/workflows/build.yml` defines source-only build checks for push, pull request and manual dispatch, using a Windows 2022 hosted runner, Temurin 17.0.21+2, SDK platform 36 and build-tools package 36.0.0. It runs the same scoped `Invoke-Build.ps1` helper as the local lab with `testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs`. The Gradle wrapper distribution checksum and plugin versions remain pinned in source. Hosted runner contents and SDK platform revisions can change; this is not a bit-for-bit reproducible environment claim.

Checkout v7.0.1 and setup-java v6.3.0 are pinned to full commit IDs resolved from their official release tags. Review action updates against [checkout](https://github.com/actions/checkout) and [setup-java](https://github.com/actions/setup-java) before changing these pins. The workflow has read-only contents permission, disables persisted checkout credentials, and contains no artifact upload, signing, release publication or deployment step. It does not need Android Auto APKs, a rooted VM or local evidence files. Passing CI would establish source checks only, not Android Auto runtime compatibility.

Local validation uses actionlint v1.7.12 from its official GitHub release; Windows AMD64 archive SHA-256 `6e7241b51e6817ea6a047693d8e6fed13b31819c9a0dd6c5a726e1592d22f6e9` was checked against the release checksum file. The workflow passes actionlint with shellcheck/pyflakes disabled (its run steps are PowerShell). No hosted CI run has been performed because this branch remains local.

## Current limits

Exact profiles exist for 17.6.663454, 18.2.664624 and 18.3.165004 daily beta. The beta has independent mappings, including its typed flag caches, tokenless startup provider and changed recents ABI. The obsolete Entertainment tab-merging hook has been removed. Open apps layout independently controls the legacy layout while keeping recents tracking available with the native dashboard. A current-source 17.6 DHU smoke test is recorded; it does not establish full legacy regression coverage. This is not a finished release candidate. See `testing.md` and the research/decision notes for callback evidence and unresolved work; registration alone does not certify behavior.

For the Android 16 lab use `-Name AACompatRoot_API36 -Port 5584 -RamdiskName ramdisk-api36-rootavd.img`. The ramdisk parameter accepts only a filename inside the task-local environments directory.

## TLS test fixture

`app/src/test/resources/unrelated-client.pem` is a public, self-signed test certificate (CN=Unrelated Test Client, OU=Test Only, O=AA Compatibility Lab). It is deliberately unrelated to the bundled phone-screen client certificate. No private key or keystore is committed. A temporary RSA-2048 keytool fixture keystore was used only to export this public certificate and was removed. It is not a trusted production identity or an APK signing key.

When driving DHU through the command-session tool, allocate an interactive PTY (tty=true) so its console remains open. A plain-pipe invocation may connect and then immediately exit on stdin EOF. Record any such interrupted client separately; do not reuse that boot/session as an uncontaminated first-connect test. Confirm native protocol/TLS, actual rendering and input rather than treating the host TCP-connected line as success.

## Hosted fork CI toolchain correction

The first source push to NastySpaghetti/aa-slop-mods reached JDK setup but failed before compilation because17.0.21+2 is not a published Temurin SemVer. The locally validated JDK release is17.0.21.1+2. Adoptium's exact-version API identifies it as SemVer17.0.21+100000002; setup-java now pins that exact value. This changes CI configuration only, not the app build inputs or frozen rc9 APK. First failed run: https://github.com/NastySpaghetti/aa-slop-mods/actions/runs/49927570612. Later hosted results are visible under the fork's Actions page.
