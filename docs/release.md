# Local release candidate and update policy

This branch uses versionCode 3 / versionName 0.2-rc1. It is an independent local compatibility candidate, not an upstream release. No push, pull request, release upload or published update channel is authorized.

The upstream Kotlin/Vector architecture, application ID, preference keys, AGPL license and credits are retained. The candidate accepts only the base APK digests listed in Compatibility.kt. A matching version label alone is insufficient. Other architectures, splits or patch builds require independent artifact analysis and validation.

## Signing and installation

`assembleDebug` produces the installable development candidate signed with this workstation's Android debug key. That key is not the maintainer's release identity and is unsuitable for distribution. `assembleRelease` now produces an unsigned APK instead of silently signing a release with a debug key. No private signing key is committed or included in evidence.

A future distributable needs an explicitly chosen signing owner and a private external signing workflow. Verify the signed APK with apksigner and record its SHA-256 and signer certificate before distribution. Keep the same signing identity for subsequent updates. Signing decisions and publication remain pending.

Android refuses an in-place update when signing identities differ. Do not uninstall a user's original installation automatically: export or record preferences first, disable the module in Vector, and agree on the migration. The empty lab VM uses only local development builds and synthetic data.

## Updates

BuildConfig.UPDATE_REPOSITORY is empty for this branch. The settings page states that updates are installed manually, and the updater performs no GitHub request. The upstream updater remains available in source for a future explicitly configured channel. This prevents a local candidate from offering an unrelated upstream APK with a different signature or compatibility contract.

## Rollback

Disable AA Mods in Vector and restart Android Auto; reboot if System Framework was scoped. This removes process hooks. Permission grants already made by the microG system integration persist and are not represented as rolled back automatically. Restore app permissions through Android settings as needed, preserving user choices. Retain the prior module APK and its signer identity; Android may require an explicit downgrade or a preference-preserving migration when versionCode decreases. Revert focused Git commits for source rollback.

## Acceptance

An APK build is not sufficient release evidence. See testing.md for observations and remaining cases. Do not label unobserved negotiation, physical USB, real sensor, microG-only ROM or legacy regression behavior as passed. No physical head unit or driving test has been performed.
