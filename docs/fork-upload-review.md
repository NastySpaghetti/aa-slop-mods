# AI-driven fork: upload review and change rundown

Prepared for source publication to [NastySpaghetti/aa-slop-mods](https://github.com/NastySpaghetti/aa-slop-mods), authorized by the user on2026-12-16. The repository is a fork of [ImNoammm/aa-mods](https://github.com/ImNoammm/aa-mods). Its main branch was independently observed at baseline9c8eceb620e1a5bbec05e574217805b75fa5d68a before upload.

## Authorship and intent

NastySpaghetti directs/maintains this fork. OpenAI Codex produced the compatibility implementation, artifact analysis, tests and documentation under that direction. This is experimental AI-driven work, with explicit evidence limits; it does not transfer original authorship or imply upstream endorsement. ImNoammm's Kotlin/Vector architecture, application identity, preference lineage, AGPL-3.0 license and Headunit Revived/Michael Reid/Material Symbols credits remain.

## Exact publication scope

Publish the complete local compatibility history to this fork's main by fast-forward, preserving the original baseline and229 existing work commits, plus the initial publication-documentation commit. Subsequent CI corrections are separate focused commits and preserve that history. This adds the tracked source, tests, CI, fixtures, scripts, mapping notes, decisions and documentation inventoried below. The destination contains no divergent commits at preflight. Recheck ancestry immediately before push; never force-push over new remote work.

The application source remains the frozen0.2-rc9/code11 candidate at3aae746e1fbce8b000316d3698ed84489b2b9968. The fork disclosure changes documentation, not the APK bytes. Source publication does not declare the full implementation goal complete or convert unverified features to passes.

No Android Auto APK/APKM, local module APK, decompiled proprietary source, VM image, downloaded executable, signing key, PAT, raw device log or local screenshot is part of this source upload. The evidence index contains hashes/metadata and local relative paths: most referenced evidence remains in the private lab and is unavailable from a fresh public clone. The baseline Gradle wrapper JAR and existing embedded head-unit TLS material retain their original upstream role; those are not newly uploaded private account credentials. CI uses source-only tests and does not require the private lab.

## Implementation rundown

| Area | Concrete change and purpose |
| --- | --- |
| Exact compatibility profiles | Independent ARM64/minAPI32 artifact profiles for17.6.663454,18.2.664624 stable and18.3.165004 daily beta; base-APK SHA-256 selection rejects unknown artifacts rather than guessing obfuscated symbols |
| Hook contracts and safe failure | Structural/signature preflight, feature/process dependency tracking and transactional reverse-order unhooking; explicit failed/disabled/unsupported/installed results. Registration is distinguished from exercised behavior |
| Diagnostics and freshness | Restricted existing AA/module bridge, per-process reports, source-build/update/boot identity, stale-report invalidation, readable compatibility dialog and sanitized JSON export |
| Preserve native features | Remove historical Entertainment-tab merging; preserve Car Optimized/Entertainment/Phone Apps together. Separate Open apps layout setting retains legacy defaults and offers native dashboard/shortcut coexistence |
| App behavior | Migrate startup/autoplay, car-app validation, Phone Apps/density/pins, default apps, synthetic Assistant tile filtering, notification muting and typed/raw flag access to reviewed build-specific symbols |
| Rail and Recents repairs | Correct native anchors/focus wrappers, spacing/icon placement and per-created-view lease ownership. Late detach/attach and queued refreshes cannot reclaim or clear a replacement view on the same fragment |
| Developer and phone projection | Loopback binding, pinned local-client certificate handling, teardown acknowledgement, bounded previous-display-release handling, default-display anchoring for exact developer setup, main-thread native start dispatch and explicit native exception propagation |
| Existing restriction controls | Retain configurable Always parked/Phone Apps/car-app allowance for passenger-display use; keep native beta content rather than remove it for compatibility |
| microG/framework | Exact-target gate for framework access and package-update re-evaluation; renamed microG service/provider/location/signature adapters with separate configured-runtime evidence |
| Tuning and privacy | Retain frame-rate/resolution controls, default choices, telemetry bind/typed-value overrides and native UX Prototype custom web app; limits below remain explicit |
| Signing and updater | Release assembly is unsigned; local debug signing is identified separately. Automatic update repository is disabled to prevent this fork silently updating from another channel |
| Tests and tools | Focused JVM regressions, deterministic evidence acceptance/rejection fixtures, glyph checks, DHU configurations, VM/build helpers and isolated notification/media fixture source |

## Validation and precise limits

The frozen clean rc9 archive records46 JVM tests across11 suites with zero failures/errors, debug/release assembly and release vital lint;42 source-only fixtures and actionlint pass. The local delivery check recomputed APK hashes, confirmed app-source identity against3aae746, preserved all baseline constant declarations and production dependencies, and compared key license/manifest/Xposed/build blobs.

Exact current rc9 core horizontal/vertical rail geometry, glyphs, controller activation, native return and actual DHU reconnect pass on all3 profiles. Interrupted empty-client cleanup followed by real protocol/render/input recovery also passes on all3. API36 stable/beta host-GPU fresh-framework starts have separately scoped evidence. Stable cases include synthetic media controls/close/reopen, message mute on/off with simulated-call preservation, configured media choice,60/30 encoder configuration contrast, disabled-Google-app projection, real News preservation, local custom-web JavaScript/touch, and active DHU-to-phone handoff/cleanup. Beta retains the newer tabs, Phone Apps/Clock and restricted-sensor game input; native game Back works through directional Up/controller click at title and active gameplay. microG projection also passes with stock GMS disabled after boot, independently checked and restored.

These are bounded observations, not blanket compatibility:

- Physical USB/audio/calls and resolution negotiation on an eligible multi-size transport remain unverified. USB/type1 eligibility is static evidence; fixed-size developer DHU is not that test.
- Directional-controller game Back passes; pure rotation from arbitrary game focus and every physical dial remain unverified. Native UX Prototype is full-screen in its tested case; controller exit is not certified.
- microG-only/GMS-uninstalled firmware, accounts and every API remain unverified. A boot restored GMS state unexpectedly; corrected post-boot state checks and persisted restoration are documented.
- Native initialization-abort failures remain retained. A matching AA-process-unhooked control also fails; no broad exception suppression is added. A separate pre-forwarding stall is retained rather than erased by a later successful retry.
- Encoder configuration changes30/60fps; actual frame cadence, thermal response and power savings are not measured. Synthetic media/call state does not establish audible output.
- Older rc4-rc8 observations retain their source identities; historical pending/local-only wording is not silently rewritten into a current pass. Hosted CI status is reported separately after publication.

See [compatibility](compatibility.md), [acceptance audit](acceptance-audit.md), [current rc9 runtime](rc9-runtime-validation.md), [rail regression procedure](rail-regression-test.md), [mapping findings](research/mapping-findings.md), [lineage review](research/lineage-review.md), [development](development.md), [release/signing/rollback](release.md).

## Candidate provenance

| Item | Identity |
| --- | --- |
| Candidate |0.2-rc9/code11 |
| Frozen app source |3aae746e1fbce8b000316d3698ed84489b2b9968 |
| Source build ID |244b296d9cec11250e14a8fea5b227a30b321b2f9c4c3f63974af138d1f3cc16 |
| Local debug APK SHA-256 |1b2dd55206720991dacfcbb7f7621ed30ffbec86c0ebc65dd3d82cb59f3b9b3f |
| Unsigned release APK SHA-256 |9a4e61946c1a27ff1a8a464bc307680b0acc63735c1971ca916a0a0c53c26745 |

Local archives remain outside Git. Their build-time provenance retains its original runtime-pending field; later runtime records are independent additions. Rebuilding with another checkout/signing key or source bytes may produce a different APK/build identity. This source push does not distribute a production-signed binary or establish upstream signing continuity.

## Complete changed-path inventory against baseline

The following inventory includes the publication documentation and the original106 changed paths. It is an index, not a claim that every file is production code.

- `.github/workflows/build.yml`
- `.gitignore`
- `CHANGELOG.md`
- `README.md`
- `app/build.gradle.kts`
- `app/src/main/java/uk/noammm/aamods/AndroidAutoBridge.kt`
- `app/src/main/java/uk/noammm/aamods/Diagnostics.kt`
- `app/src/main/java/uk/noammm/aamods/Entry.kt`
- `app/src/main/java/uk/noammm/aamods/PhoneScreen.kt`
- `app/src/main/java/uk/noammm/aamods/Prefs.kt`
- `app/src/main/java/uk/noammm/aamods/RecentsScreen.kt`
- `app/src/main/java/uk/noammm/aamods/SettingsActivity.kt`
- `app/src/main/java/uk/noammm/aamods/Updates.kt`
- `app/src/main/java/uk/noammm/aamods/WelcomeActivity.kt`
- `app/src/main/java/uk/noammm/aamods/compat/Compatibility.kt`
- `app/src/main/java/uk/noammm/aamods/compat/DeveloperSetupLaunch.kt`
- `app/src/main/java/uk/noammm/aamods/compat/NativeStartDispatch.kt`
- `app/src/main/java/uk/noammm/aamods/compat/RailLayoutContract.kt`
- `app/src/main/java/uk/noammm/aamods/compat/RailViewOwnership.kt`
- `app/src/main/java/uk/noammm/aamods/compat/Registration.kt`
- `app/src/main/java/uk/noammm/aamods/compat/ReportIdentity.kt`
- `app/src/main/java/uk/noammm/aamods/compat/ServerShutdown.kt`
- `app/src/main/java/uk/noammm/aamods/compat/ServerStopRequest.kt`
- `app/src/main/java/uk/noammm/aamods/compat/ServerTeardown.kt`
- `app/src/main/java/uk/noammm/aamods/headunit/Session.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/test/java/uk/noammm/aamods/PhoneScreenTrustTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/CompatibilityTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/DeveloperSetupLaunchTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/NativeStartDispatchTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/RailLayoutContractTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/RailViewOwnershipTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/RegistrationPreflightTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/ReportIdentityTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/ServerShutdownTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/ServerStopRequestTest.kt`
- `app/src/test/java/uk/noammm/aamods/compat/ServerTeardownTest.kt`
- `app/src/test/resources/unrelated-client.pem`
- `docs/acceptance-audit-history.md`
- `docs/acceptance-audit.md`
- `docs/architecture.md`
- `docs/candidate-validation-history.md`
- `docs/candidate-validation.md`
- `docs/compatibility.md`
- `docs/decisions/0001-exact-artifacts-and-incremental-migration.md`
- `docs/decisions/0002-preserve-native-features.md`
- `docs/decisions/0003-developer-setup-display.md`
- `docs/decisions/0004-developer-start-dispatch.md`
- `docs/developer-start-trial-validation.md`
- `docs/development.md`
- `docs/fork-upload-review.md`
- `docs/plans/ARCHITECTURAL-PLAN.md`
- `docs/plans/IMPLEMENTATION-PLAN.md`
- `docs/plans/current-goal.md`
- `docs/rail-ownership-validation.md`
- `docs/rail-regression-test.md`
- `docs/rc7-runtime-validation.md`
- `docs/rc8-runtime-validation.md`
- `docs/rc9-runtime-validation.md`
- `docs/release-assessment.md`
- `docs/release.md`
- `docs/research/android-auto-18.3-beta.md`
- `docs/research/baseline-2026-12-10.md`
- `docs/research/evidence-index.json`
- `docs/research/issue-2-errors.txt`
- `docs/research/lineage-review.md`
- `docs/research/mapping-findings.md`
- `docs/research/resolution-negotiation.md`
- `docs/research/restriction-controls.md`
- `docs/research/stable-startup-disconnect.md`
- `docs/research/virtual-lab.md`
- `docs/testing.md`
- `docs/troubleshooting.md`
- `fixtures/notifications/.gitignore`
- `fixtures/notifications/README.md`
- `fixtures/notifications/build.gradle.kts`
- `fixtures/notifications/gradle.properties`
- `fixtures/notifications/settings.gradle.kts`
- `fixtures/notifications/src/declared/AndroidManifest.xml`
- `fixtures/notifications/src/main/AndroidManifest.xml`
- `fixtures/notifications/src/main/java/uk/noammm/aamods/fixture/CallScreen.java`
- `fixtures/notifications/src/main/java/uk/noammm/aamods/fixture/FixtureMediaService.java`
- `fixtures/notifications/src/main/java/uk/noammm/aamods/fixture/LocalAction.java`
- `fixtures/notifications/src/main/java/uk/noammm/aamods/fixture/NotificationActivity.java`
- `fixtures/notifications/src/main/res/xml/automotive_app_desc.xml`
- `scripts/Invoke-Build.ps1`
- `scripts/Start-TestVm.ps1`
- `scripts/Test-DeveloperDisconnectEvidence.ps1`
- `scripts/Test-DeveloperSetupLaunch.ps1`
- `scripts/Test-EvidenceIndex.ps1`
- `scripts/Test-RailLayout.ps1`
- `scripts/Watch-ProjectionSession.ps1`
- `scripts/android/HoldProjectionDisplay.java`
- `scripts/android/UiAction.java`
- `scripts/android/privapp-permissions-aa-lab.xml`
- `scripts/class_candidates.py`
- `scripts/dhu/1080p-controller.ini`
- `scripts/dhu/1080p-sensors.ini`
- `scripts/dhu/480p-controller.ini`
- `scripts/dhu/480p-sensors.ini`
- `scripts/probe_connected_abort.py`
- `scripts/test_rail_frame.py`
- `scripts/tests/Test-DeveloperDisconnectEvidence.Tests.ps1`
- `scripts/tests/Test-DeveloperSetupLaunch.Tests.ps1`
- `scripts/tests/Test-RailLayout.Tests.ps1`
- `scripts/tests/test_rail_frame.py`

## First hosted CI follow-up

Initial source upload51cbea0 succeeded. Its hosted workflow failed at JDK setup, before running application tests: requested17.0.21+2 did not exist. The local JDK release metadata and Adoptium exact-version API agree on Temurin17.0.21.1+2, represented by API/setup-java SemVer17.0.21+100000002. A focused CI/documentation correction pins that exact release. No app source or archived APK changes accompany this correction. Hosted validation is followed through separately; a successful push is not treated as a successful build.

## Privacy rewrite follow-up

The owner requested a full-history cleanup of personal context after the source upload. See [privacy cleanup](privacy-cleanup.md). The changed-path inventory above describes the initial upload, not an instruction to restore removed files. The application tree and original author credits remain unchanged. Current source history supersedes the earlier branch tips.
