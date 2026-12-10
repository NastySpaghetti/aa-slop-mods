# Changelog

## Local compatibility work — unreleased

This branch continues upstream `9c8eceb`. The replacement checkpoint is `0.2-rc6` / 8, adding a narrow default-display anchor for native developer setup after rc5's display-release guard proved insufficient in a native-layout reconnect. The clean rc6 build passes 37 JVM tests, both assemblies and release vital lint. Exact archived-byte rail/controller/reconnect checks pass on all three profiles; beta also passes a fifteen-minute observation and restricted-sensor native app/game flows. The final acceptance audit remains open, with startup/GNSS failures retained. Rc5 and earlier archives retain their own results and recorded failures. A label alone does not identify a local rebuild; use MODULE_BUILD_ID and APK SHA-256 from the relevant checkpoint. No release has been published.

- Added independent exact-artifact profiles for Android Auto 17.6.663454, 18.2.664624 stable and the supplied 18.3.165004 daily beta. Unknown base APK digests are rejected instead of matched by version family.
- Added reviewed adapters for changed flag readers, app validation, startup, recents, application UI, connection handling and framework integration. Mappings and their semantic evidence are recorded in the research notes.
- Removed the historical Entertainment tab-merging hook. Car Optimized Apps, Entertainment Apps and Phone Apps coexist in stable and beta API 36 projection checks.
- Added Open apps layout as a separate preference, preserving legacy layout defaults while allowing native dashboard/shortcuts alongside recents tracking.
- Added a separate, default-off control to retain an exact supported AA build when setup's delivered minimum-version configuration blocks it. Keeps real package-version checks and unknown-artifact rejection; beta projection was restored after the observed minimum 2100000000 gate.
- Added per-process registration reports, source-build and boot identity, package-update invalidation and framework re-evaluation after AA package changes. Welcome status distinguishes loaded state from unavailable hooks; it does not certify feature behavior.
- Added a sanitized compatibility report saved through Android's document picker and a scrollable per-process status dialog. Welcome and export share a tested freshness predicate.
- Added transactional registration rollback for migrated groups, pinned phone-screen client-certificate handling, teardown acknowledgement before local projection and targeted guards for verified developer-server shutdown races in all three profiles.
- Repaired Recents rail anchors and native focus-wrapper contracts; added measured geometry and orientation-specific controller evidence gates. Mandatory per-version regression includes rendered glyphs, independent hit targets and reconnect checks. Direct pixel review corrects the earlier legacy missing-microphone interpretation; the retained frames contain the glyph. Later exact rc6 beta fifteen-minute observation, post-soak reconnect and active DHU-to-phone handoff pass; earlier failures remain recorded.
- Kept original Kotlin/Vector architecture, application identity, preference keys, AGPL license, credits and upstream history.
- Made release assembly unsigned and disabled the local branch's automatic update channel. Debug signing remains for local development only.
- Added source-only CI with pinned actions/JDK and SDK packages, plus build/lint/unit checks that do not require proprietary APKs. Hosted CI has not run while the branch remains local.
- Documented rooted VM/Vector/DHU provisioning, actual rendered projection, positive/negative controls and limitations. The repair trial passes 37 JVM tests, including exact developer-request filtering, signature/dependency preflight, teardown cancellation, accepted-connection completion and rail geometry. Ten setup-display evidence fixtures, fifteen rail-evidence fixtures and seven rendered-glyph fixtures pass separately; runtime observations identify their own source checkpoint.

This is not a full compatibility release claim. Resolution negotiation, active audio, physical USB/head-unit behavior, microG-only environments, broader setting combinations and other outstanding acceptance items remain qualified in the [compatibility matrix](docs/compatibility.md) and [acceptance audit](docs/acceptance-audit.md).

## Upstream v0.1

Original public AA Mods implementation by ImNoammm at `9c8eceb620e1a5bbec05e574217805b75fa5d68a`. See upstream history and retained attribution; the local compatibility work does not replace that release's identity.
