# Changelog

## Local compatibility work — unreleased

This branch continues upstream `9c8eceb`. The current checkpoint is `0.2-rc5` / 7, adding cold-start time allowances and the developer-server display-release guard. Its clean-checkout build passes 34 JVM tests, both assemblies and release vital lint; exact-byte runtime acceptance is pending. Archived rc4 passes 34 JVM tests, both APK assemblies and release vital lint; subsequent development checks carry their own source-build identities. Earlier rc1/rc2 builds are historical checkpoints; rc2 has a recorded DHU-to-phone handoff failure. A label alone does not identify a local rebuild; use MODULE_BUILD_ID and APK SHA-256 from the relevant checkpoint. No release has been published.

- Added independent exact-artifact profiles for Android Auto 17.6.663454, 18.2.664624 stable and the supplied 18.3.165004 daily beta. Unknown base APK digests are rejected instead of matched by version family.
- Added reviewed adapters for changed flag readers, app validation, startup, recents, application UI, connection handling and framework integration. Mappings and their semantic evidence are recorded in the research notes.
- Removed the historical Entertainment tab-merging hook. Car Optimized Apps, Entertainment Apps and Phone Apps coexist in stable and beta API 36 projection checks.
- Added Open apps layout as a separate preference, preserving legacy layout defaults while allowing native dashboard/shortcuts alongside recents tracking.
- Added a separate, default-off control to retain an exact supported AA build when setup's delivered minimum-version configuration blocks it. Keeps real package-version checks and unknown-artifact rejection; beta projection was restored after the observed minimum 2100000000 gate.
- Added per-process registration reports, source-build and boot identity, package-update invalidation and framework re-evaluation after AA package changes. Welcome status distinguishes loaded state from unavailable hooks; it does not certify feature behavior.
- Added a sanitized compatibility report saved through Android's document picker and a scrollable per-process status dialog. Welcome and export share a tested freshness predicate.
- Added transactional registration rollback for migrated groups, pinned phone-screen client-certificate handling, teardown acknowledgement before local projection and targeted guards for verified developer-server shutdown races in all three profiles.
- Repaired Recents rail anchors and native focus-wrapper contracts; added measured geometry and orientation-specific controller evidence gates. Mandatory per-version regression includes rendered glyphs, independent hit targets and reconnect checks. Direct pixel review corrects the earlier legacy missing-microphone interpretation; the retained frames contain the glyph. The beta long-session reconnect failure remains under repetition.
- Kept original Kotlin/Vector architecture, application identity, preference keys, AGPL license, credits and upstream history.
- Made release assembly unsigned and disabled the local branch's automatic update channel. Debug signing remains for local development only.
- Added source-only CI with pinned actions/JDK and SDK packages, plus build/lint/unit checks that do not require proprietary APKs. Hosted CI has not run while the branch remains local.
- Documented rooted VM/Vector/DHU provisioning, actual rendered projection, positive/negative controls and limitations. The current unit suite has 34 passing tests, including signature/dependency preflight, teardown cancellation, accepted-connection completion and rail geometry; fifteen source-only evidence-runner checks and seven rendered-glyph fixture checks also pass; runtime observations identify their own source checkpoint.

This is not a full compatibility release claim. Resolution negotiation, active audio, physical USB/head-unit behavior, microG-only environments, broader setting combinations and other outstanding acceptance items remain qualified in the [compatibility matrix](docs/compatibility.md) and [acceptance audit](docs/acceptance-audit.md).

## Upstream v0.1

Original public AA Mods implementation by ImNoammm at `9c8eceb620e1a5bbec05e574217805b75fa5d68a`. See upstream history and retained attribution; the local compatibility work does not replace that release's identity.
