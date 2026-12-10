# Android Auto 18.3 beta extension

The user extended the approved goal on 2026-12-10 to include the locally supplied 18.3 daily beta after completing the stable candidate work. Keep the 17.6 and 18.2 profiles; analyze and validate 18.3 independently. No upstream writes are authorized.

## Artifact identity

User-supplied bundle copied into the isolated lab as `artifacts/android-auto-18.3.165004.apkm`; original Downloads file preserved. Bundle SHA-256: `59e0e640bfcd8f408fc91ea37c32ceff3345529d3a80173b221058436b4c401d`.

Extracted base: `artifacts/aa-18.3.165004/base.apk`, 35,804,837 bytes, SHA-256 `b74c3ca57ef47814d9d5f8206a4b5c2eba1603e39b4745e389c87b95cfb2b86e`. Package `com.google.android.projection.gearhead`; manifest versionName `18.3.165004-release.daily`, versionCode `183165004`, minimum SDK 32, target SDK 37. The bundle is ARM64 / Android 12L+; it is a beta, not a replacement stable milestone.

REA MCP inspect_apk_signature parent Evidence `ev_c41d856915cba0bbcc1bd6b36b64b487452d45f74c79f83f3de2dc838a5b67eb`; retained summary `ev_3884c7a3db5fdd87a4aa882b9e87ea55154b8b2b514a26c26d90d009e44eccf2`. REA records declared identities and digest consistency; it does not cryptographically verify signatures. Independent Android SDK apksigner verification succeeds using v3 and verifies the source stamp. Verified signer certificate SHA-256 `1ca8dcc0bed3cbd872d2cb791200c0292ca9975768a82d676b8b424fb65b5295`, consistent with the previously analyzed Google artifacts. The older v2 identity is declared through rotation; do not describe the different scheme certificates as an unexplained signer mismatch.

## Work sequence

1. Retain signature/package Evidence and selected ARM64/en/xxhdpi split identities.
2. Compare each hook's actual DEX prototype, raw class/field name, enum semantics and callers with 18.2; use REA for selected contracts and supplementary JADX exports for discovery. Do not copy a profile based on similar obfuscated names.
3. Add a separate exact-digest profile, with only verified feature groups enabled, and build/check all retained profiles.
4. Install the exact beta in the rooted test VM; verify fresh Vector injection, per-process reports and actual DHU/on-phone projection. Repeat feature cases and retain honest per-feature limits.
5. Update the compatibility matrix, release artifacts/provenance and rollback instructions. Preserve focused local Git history.

The beta is currently under analysis. No support claim is made by this artifact record alone.
