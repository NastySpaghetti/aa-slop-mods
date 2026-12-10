# Virtual Android lab

The active isolated VM is `AACompatRoot_API34`, ADB serial `emulator-5582`, using API 34 Google APIs x86_64 revision 14. Emulator 36.5.10 runs with WHPX, SwiftShader, 4 cores, 4 GiB RAM, no audio/window and no snapshot auto-loading. ABI list includes ARM64 translation.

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

Vector injection into Android Auto, the baseline hook failures, DHU projection, Android Auto setup/privileged access, ARM64 native-library execution, and module feature behavior are still unverified. A running Vector daemon alone is insufficient.
