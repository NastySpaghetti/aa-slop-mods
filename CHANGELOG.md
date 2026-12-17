# Changelog

## 0.3.0-dev3 prerelease — 2026-12-17

- Added the searchable flag manager with installed-name discovery, namespace/saved filters, typed overrides, draft restoration and Advanced raw editing.
- Replaced the 18.3 daily-beta target with exact 18.3.665004 release support, retaining exact 17.6 and 18.2 profiles.
- Fixed shared settings-row restoration resetting preferences during rotation and phone-screen entry.
- Replaced obfuscated TLS key-manager class lists with generic verified certificate-identity recognition; improved bounded root-command and startup-stage diagnostics.
- Added repeatable mixed-preference lifecycle, missing-ACK, cancellation and fixture-cleanup gates. Recorded actual phone rendering/touch and separate DHU checks on all three maintained versions.
- Retained the existing signing identity and published the exact tested debug-signed APK, code 14. Owner testing was reported successful; the earlier VM hang and physical-coverage limits remain documented.
- Reorganized the README around download, compatibility, setup, features, documentation and credits.

See the [full release notes](docs/releases/0.3.0-dev3.md) and [before/after regression matrix](docs/cross-version-regressions.md).

## 0.2-rc9 prerelease — 2026-12-17

This branch continues upstream `9c8eceb`. The current source freeze is `0.2-rc9` / 11, adding per-view rail ownership so late callbacks and queued refreshes cannot affect a replacement view on the same fragment. Four deterministic lifecycle regressions bring the JVM suite to46 tests. The separately identified development APK passes representative rail reconnect/shortcut removal on all three supported AA profiles; clean rc9 packaging is complete, with46 JVM tests/42 source-only fixtures and exact-byte core rail/reconnect evidence on all three supported profiles. Full acceptance remains open. Earlier rc8 core H/V/input/reconnect and host-GPU startup evidence retain their own identity, including open intentional-abort/native failures and environmental limits. Use MODULE_BUILD_ID and APK SHA-256 to identify any local rebuild. The owner authorized the rc9 prerelease APK and full release notes; the existing development certificate is retained. See [release notes](docs/releases/v0.2-rc9.md) for precise support and limitations.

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
