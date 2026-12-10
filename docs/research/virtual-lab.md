# Virtual Android lab

Rc5 API 34 recovery: boot 13 explicitly loads the archived candidate into system_server and accepts legacy. Exact APK hash survives; first phone projection renders and completed cleanup retains PID 2637 with an empty new-boot crash buffer. Saved configured-rc5-17_6 after sync/listener closure, then explicitly restored it. ADB briefly reports offline after load but returns without restarting the VM or host ADB server. Root, module bytes and projection PID survive; a new rendered phone session verifies the restored state. API 36 snapshot recovery remains separately unaccepted. See testing.md for identities and evidence.

Rc5 API 36 boot 19: archived module hash survives, system_server explicitly loads it and accepts the exact beta. Initial phone projection is interrupted by a System UI KeyguardService ANR; selecting Wait allows the original session to render without restarting AA. This is recovery with intervention, not unattended cold-start acceptance. The native ANR trace and screenshot are retained; an empty crash buffer and an empty lastanr query do not negate that evidence. Completed exit closes the listener with process survival. See testing.md for exact identities and subsequent DHU rail checks.

Rc4 API 36 cold recovery: boot 17 retains the exact archived debug APK SHA-256 3bf67641390acbe20c09e148d6ede9bdaee4d5b9df70898c9cc02966515952e4. The new Vector log explicitly loads it into UID-1000 system_server PID 754 and accepts the beta profile. Magisk/Vector daemons run; boot completion and root are verified. The first phone-head-unit start is cancelled by the eight-second teardown-acknowledgement wait during cold startup; retrying without replacing the APK or restarting AA renders the launcher with all three tabs (rc4-beta-cold-boot-launcher.png), source-build 6ae6ee627d9941ddb4b03f429cb8d09607dd7378f8519ee8fa9356a1bc8d0688, boot 17 and no unavailable enabled groups. Initial black/splash frames are not accepted renders. Completed Back exit closes the listener, forwarding returns, and projection PID 2295 survives with an empty current-boot crash buffer. This proves persistence and recovery with a retry, not successful first-attempt cold startup or snapshot recovery.

Rc4 API 34 recovery: after scope inspection found only Android Auto selected, added `system/0` using Vector CLI and cold-booted. Boot 12 explicitly loads the archived rc4 APK into UID-1000 system_server, accepts the exact legacy profile and renders phone projection with an empty current-boot crash buffer. This is stronger evidence than observing Vector injection alone. The installed APK hash survives. Saved `configured-rc4-17_6` after listener closure and sync (138 MiB); explicit console restoration recovers ADB/root and fresh rc4 projection. See testing.md for frames and retained framework proof. API 36's older snapshot failure remains qualified below.

Snapshot inventory checked through the live emulator console during rc3 preparation: API 34 lists only `clean-root-before-vector` (67 MiB VM state, saved 2026-12-10 09:53:35); API 36 reports no available snapshot. These are not final configured-candidate recovery checkpoints. Configured snapshots and restoration verification remain acceptance work; launch scripts use no automatic snapshot loading.

Rc3 follow-up saved `configured-rc3-17_6` on API 34 and `configured-rc3-18_2` on API 36 after exact-archive installation and closed-listener checks. API 34 restore succeeds, root remains available, the module reports 0.2-rc3 and a fresh phone-head-unit start renders the launcher (`rc3-legacy-restored.png`). API 36 save/load returns OK and the console lists a 140 MiB snapshot, but ADB remains offline immediately after restoration while console ping responds. Stable restoration is therefore not yet accepted; connection recovery is under investigation. These checkpoints contain synthetic lab data and stay outside Git.

API 36 restore diagnosis: console status confirms the VM is running and a console screenshot shows its home screen. Normal ADB reconnect, host ADB-server restart and a temporary host-to-guest port-5555 transport all fail to restore shell access. The temporary transport/redirection was removed. This snapshot is not an accepted recovery method. The affected emulator was shut down through its console, then restarted through Start-TestVm.ps1 with the same private ramdisk and persistent disks, no snapshot loading. Cold-boot recovery evidence is tracked separately; snapshot save/load OK alone is insufficient.

Cold recovery succeeds at boot count 16. ADB returns without clearing data; `adb root` must be re-enabled after reboot (a shell-UID attempt to launch the private HeadUnitActivity is correctly denied). Magisk root, rc3 installation and exact archived APK hash survive. Vector's new boot log loads that installed APK into system_server and accepts the exact stable profile. Fresh reports identify the rc3 source and boot 16; on-phone projection renders the native Maps/media dashboard (`rc3-stable-cold-ready.png`), PID 3092 remains alive and the current boot's crash buffer is empty. The supported API 36 recovery route is cold boot from persistent disks, not the failed snapshot restore. Raw launch log: task-local evidence/rc3-api36-cold-recovery.log.

The primary isolated VM is `AACompatRoot_API36`, ADB serial `emulator-5584`, using API 36 Google APIs x86_64. The retained legacy lab is `AACompatRoot_API34`, serial `emulator-5582`, using API 34 Google APIs x86_64 revision 14. Emulator 36.5.10 runs with WHPX, SwiftShader, 4 cores, 4 GiB RAM per VM, no audio/window and no snapshot auto-loading. ABI lists include ARM64 translation.

Do not modify the user's pre-existing AVDs. Task AVDs and artifacts live under the ignored workspace `environments/`, `artifacts/`, `tools/`, and `evidence/` directories.

## Observed working configuration

- A private copy of the stock SDK ramdisk patched with Magisk 29.0 using `x3roxismygood/rootavd-updated`, keeping the SDK image unchanged.
- Explicit custom ramdisk passed with `-ramdisk`; no `-writable-system` on this clean VM.
- Magisk's x86_64 runtime and shell assets populated in `/data/adb/magisk` during initial setup.
- Zygisk enabled in Magisk's VM-local settings database.
- Vector v2.2 build 3080 installed through Magisk's module installer.
- A small VM-only Magisk module masks `/product/priv-app/AndroidAutoStubPrebuilt` with an empty replacement directory. This avoids the preinstalled development stub's signer conflict while retaining the original SDK files.
- After a cold boot: `magiskd` and `vectord` are present, Magisk logs reach boot-complete, and Vector logs confirm system-server injection. Android Auto and the untouched upstream AA Mods release install successfully.
- The image already includes Maps, Google app, and Google TTS. Their functional readiness is not yet established.

Saved snapshot `clean-root-before-vector` captures the configured root state with Vector and the stub-mask modules staged before the validating cold boot. The snapshot name describes its activation stage, not absence of the staged files.

## Earlier attempts and limits

`AACompat_API34` (serial 5580) was used for initial experiments. A writable-system/remount/overlayfs workflow coincided with Magisk disappearing on later boots. Root cause is not yet proven. That VM is stopped; do not treat it as the supported configuration.

avdroot v0.1.1 cannot read Magisk 31.1's archive because it expects `assets/stub.apk`. Magisk 29.0 patching worked but did not solve the earlier VM configuration. The archived original newbit1/rootAVD script rejects Magisk 29's changed BusyBox banner and expects an older binary layout. The maintained fork handles the newer layout. These are tooling compatibility findings, not failures of AA Mods.

## Remaining validation

Vector injection into Android Auto is now observed in `:projection`, `:car`, and `:shared` with the untouched v0.1 module. The baseline reproduces exact-method errors across the original features and a flag-filter field-type error (`absk.c` is now an object field). Logs are retained locally as `vm-aa18-upstream-hooks.log`.

DHU 2.0-windows build 2022-03-30-438482292 connects over forwarded TCP 5277 to the developer head-unit service. Initial lack of video focus was resolved after privileged-app/role setup and notification-listener access. A module-disabled dashboard and launcher are now rendered and captured, as are corresponding sessions with the initial migrated hooks. This exercises the ARM64 app/native path through this image's translation. Feature-specific behavior remains subject to the matrix in `../testing.md`.

The real APK initially installed as a user app; adding the automotive projection role failed qualification. A VM-only Magisk module now replaces the development stub with the same verified APK/splits. Package flags confirm SYSTEM/PRIVILEGED and normal role assignment succeeds. Sync the guest filesystem before terminating QEMU: a rapid prior shutdown lost newly staged module files. Verify files and mount state after each restart before attributing failures to the app.

A second isolated AVD, `AACompatRoot_API36` on port 5584, is being provisioned using the installed API 36 Google APIs x86_64 image. Phone Apps has an API 35+ prerequisite in the selected AA build; API 34 is retained as a useful baseline rather than bypassing that prerequisite.

### Android 16 VM follow-up

An isolated `AACompatRoot_API36` AVD on port 5584 uses the installed API 36 Google APIs x86_64 image and private `ramdisk-api36-rootavd.img`. The same Magisk 29/rootavd-updated patch procedure completed. After mounting the exact Android Auto APK, Android 16 rejected four missing privileged-permission allowlist entries during system-server startup: MANAGE_USERS, TETHER_PRIVILEGED, POWER_SAVER, and BIND_APPWIDGET. The task-local Magisk module now includes a package-specific product permissions XML for these four entries. Do not disable platform-wide privileged-permission enforcement.

Magisk's boot-loop protection disabled both lab modules and Zygisk after repeated failed startup. A successful boot in that state did not validate the correction. Re-enable the two specific lab modules and Zygisk, then verify the XML mount, package identity, Vector daemon, and completed boot. Shell quoting initially created a whitespace-padded `zygisk` key; a pushed local shell script corrected the exact key. These are VM provisioning issues and are not changes to the distributed AA Mods app.

### Android 16 first projection results

With the initial required-app migration installed, API 36 rendered a map/media dashboard and the tabbed launcher with Car Optimized Apps, Entertainment Apps, and Phone Apps. Logs observed both `CradleFeature__all_app_launcher_enabled` (Boolean) and `CradleFeature__app_launcher_package_list` (protobuf filter) overrides. The Phone Apps tab was empty: visible navigation alone does not establish app discovery or launch support. Package-check and assistant-availability callbacks executed. Launcher customization has not yet been behaviorally tested.

The first accessibility helper invocation crashed in its own shell process on API 36 because Android 16 accessibility initialization required a main looper. Preparing that looper repaired the helper; a subsequent inspect completed normally with zero matches for the absent target. This is separate from the projected Android Auto app, which remained running.

The private permissions XML needed `u:object_r:system_file:s0`; an ADB push had labeled the file `adb_data_file`, preventing system-server access. After correcting that file label and re-enabling Magisk's boot-loop-disabled lab modules/Zygisk, completed boot, the XML mount, Vector API 102, and projection were verified. No system-wide enforcement relaxation was used.

A later provisioning/runtime issue stopped `magiskd` while `vectord` and existing injected processes continued running. New processes then lacked Vector injection; AA Mods' welcome screen correctly showed Not enabled. Restarting the daemon alone did not restore new-process injection. A cold reboot restored both daemons, module self-injection, and primary AA process injection. The cause of the daemon exit is not established. Treat this as a lab stability issue; verify both daemons and fresh injection before each acceptance run. The Android 16 accessibility helper also remains unreliable for some immediately queried windows; observed UIAutomator bounds plus explicit display-0 input were used for onboarding. Its successful runs do not establish universal helper support.

The small API 36 package-specific permission XML is tracked at `scripts/android/privapp-permissions-aa-lab.xml` for reproducibility. It belongs only in the isolated lab's private product module; it is not distributed in the AA Mods APK. Use root ownership, mode 0644 and system_file SELinux labeling when staging it.

## Vector system-server scope spelling

For Vector 2.2-3080 CLI, use `scope add uk.noammm.aamods system/0` for system_server, not `android/0`. The module still receives the legacy package name `android` in handleLoadPackage. The wrong CLI scope injects no module into system_server even though Vector itself initializes there. This distinction is confirmed by [the Vector maintainer's explanation](https://github.com/JingMatrix/Vector/issues/1061) and by fresh boot logs in this lab. Choose the System Framework/system_server entry in the manager UI. Reboot after changing this scope.

API 36 stable boot 20 is not an accepted clean-start recovery: ADB returns after a prolonged offline interval, but first projection misses teardown acknowledgement amid widespread Android service ANRs. After System UI Wait on a second launch, Android kills projection because its shared provider fails startup. Bluetooth also aborts natively. Preserve this distinction from earlier successful warm DHU checks; testing.md records the sequence and source identities.

A fully rebooted API 36 disabled-module control (boot 21) also produces system_server pre-watchdog plus System UI, Phone, GMS and Bluetooth service/startup ANRs. CLI reports AA Mods disabled after boot and the Vector module log has no load entries. This establishes that these broad symptoms can occur without module injection; it is not a pristine stock-ROM test or a matched AA-projection startup comparison. Preferences and AA+system scope are unchanged and module enablement is restored before the following reboot. See testing.md for trace details.

Restoration boot 22 loads rc5 in system_server but fresh AA injection is unproven and Vector CLI repeatedly refuses its socket despite live daemon processes. Preserve logs instead of diagnosing mappings from that runtime. For the following recovery boot, the legacy DHU was closed and API 34 VM synced/paused, reducing host workload; this is a lab configuration change, not a matched performance comparison. API 34 must be resumed afterward.

Recovery boot 23, initially with legacy VM paused, restores a responsive Vector CLI and fresh AA injection. It still records System UI ANR and a failed first phone-projection attempt ending in AA’s own hang-handler SIGKILL. A warm retry renders. A separate microG-off / stock Play Services fresh-process run renders all three tabs, reports five current processes and completes cleanup. Legacy is resumed afterward. MicroG remains intentionally off for the next stock-routing checks; exact rc5 app bytes are unchanged. See testing.md for the failed/accepted frame distinction and preserved stacks.
