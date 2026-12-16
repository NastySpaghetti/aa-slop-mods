# Local release candidate and update policy

Current binary authorization: on2026-12-17 the owner explicitly authorized publishing v0.2-rc9 as a prerelease with the installable APK and full notes. The existing development certificate is retained. Private signing backups/credentials stay outside Git and are not release assets. See [rc9 notes](releases/v0.2-rc9.md). This does not resolve unverified hardware coverage.

Current publication authorization: the user authorized a source/history push to https://github.com/NastySpaghetti/aa-slop-mods on2026-12-16, with explicit AI-driven-fork disclosure. See [upload rundown](fork-upload-review.md). Historical local-only statements below describe earlier checkpoints. Upstream PRs/pushes and binary releases are separate actions. Raw lab evidence, proprietary APKs and credentials remain excluded.

Current candidate is **0.2-rc9 / code 11**, frozen source `3aae746`. The [release assessment](release-assessment.md) gives exact identities and open acceptance. Its clean checkout passes 46 JVM tests across 11 suites, debug/release assembly and release vital lint; 42 source-only fixtures and actionlint pass separately. The immutable 18-file archive is `artifacts/release-candidates/0.2-rc9-3aae746`. The installable debug APK uses the same local certificate as the field build; the release APK remains unsigned.

[Exact rc9 runtime evidence](rc9-runtime-validation.md) covers core H/V rail/input/no-Back return/reconnect on all three supported profiles; current-framework stable and beta host-GPU startup; beta native tabs, Phone Apps/Clock and restricted-sensor gameplay; stable synthetic media controls/close/reopen and notification muting with simulated-call preservation. These are bounded observations, not hardware certification or universal feature acceptance. The game's directional-controller Back return now passes at title and active gameplay; rotation-only access, native initialization-abort failure, remaining optional combinations and hardware limits stay open. Current rc9 also has all-profile interrupted-client recovery, stable active DHU-to-phone handoff and a configured-media dashboard contrast. Earlier sections below are historical. No push, PR or publication is authorized.

## Replacement rc6 freeze

VersionCode 8 / versionName 0.2-rc6 freezes the developer-setup display repair at source 51fb05b593a950c176aff719abe3f5833c1341c1. The clean attached checkout passes all 37 JVM tests across nine suites, both assemblies and release vital lint in 2m 45s. Ten setup-display fixtures, fifteen rail-evidence fixtures, seven glyph fixtures and actionlint pass separately. Exact archived-byte rail/controller/reconnect checks pass on all three profiles; beta also passes a fifteen-minute observation and post-soak reconnect. Remaining acceptance qualifications and retained failures are summarized in candidate-validation.md; trial observations remain separate. The field APK and earlier archives remain unchanged. No publication is authorized.

## Previous rc5 checkpoint

VersionCode 7 / versionName 0.2-rc5 is a historical immutable local candidate checkpoint. Clean-checkout build and signing provenance pass. Its successful exact-byte rail/reconnect scenarios use the Open apps layout; a later stable native-layout reconnect fails because setup launches on a removed display. Rc5 is therefore not the final accepted candidate. Development repair `3ba24ee` anchors the exact developer setup request to display 0 and has separate cross-profile trial evidence. It retains the rc5 label during development but has different bytes and build ID. See [current candidate validation](candidate-validation.md). Rc6 above freezes the replacement; final acceptance remains open. No push, pull request, release upload or published update channel is authorized.

Archived rc2 has a recorded DHU-to-phone handoff crash and must not be presented as the fixed candidate. Its successful representative flows below remain historical evidence. Development-source lifecycle repairs are recorded in testing.md; final rc3 runtime evidence must identify the newly built APK bytes.

The rc3 archive below is historical and does not include subsequent diagnostics, rail/focus, component-label or accepted-connection teardown repairs. Use the rc6 identities for current validation; older archives retain their own evidence.

A later RailFocusAnchor experiment passed first selection but failed repeated traversal and was reverted. After reverting that trial, production matched archived rc4. Rc5 adds the separately evidenced cold-start timing and display-release changes. The anchor trial is not a delivered repair; the current exact-rc5 rail/reconnect evidence is linked above.

Development after rc4 changes cold-start time allowances and adds a bounded temporary-display release guard for subsequent developer-server connections. Build bdbbc8ba2b652a4fd6edcb5d306b43bf2156eed281c265e5476f9d04ecc1afd2 passes one first-attempt beta cold boot; it is not the immutable archive below. Rc5 below now freezes both timing and display-release repairs. Development cross-profile and synthetic timeout controls pass; exact archived rc5 cross-profile rail/reconnect repetition now passes as recorded above. Remaining coverage is listed in the candidate validation document.

## Clean rc5 build checkpoint

Source `040b9f46b0685dd04407df19a220f949bacdeacc` built in a newly attached detached checkout, clean before and after. JDK 17.0.21+2 completed `testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs` in 2m 11s. Eight XML suites report 34 tests with zero failures/errors; both APK variants assemble and release vital lint passes. Separately, 15 rail-runner fixtures, seven glyph fixtures and actionlint pass. Hosted CI has not run. MODULE_BUILD_ID is `41ad42267315ac38dfaf5b2fcf84302053023cde4e9419ac3975c4c465cca4b2`; code 7 / 0.2-rc5.

| Archived rc5 artifact | SHA-256 |
| --- | --- |
| aa-mods-0.2-rc5-debug.apk | 6187d09b3e32f440791e47b60e335f9e2c2475f5ed264cc963c5138d83dad96c |
| aa-mods-0.2-rc5-release-unsigned.apk | 990b6fd1f899793985be45d6d6dc00802f1a4ba408ec2b2e50f146ce3bb09f24 |


## Clean rc4 build checkpoint

Source `6af954779e9b44cfe8ddac4f4ebce65cb2e72154` built in a new attached, detached verification checkout, clean before and after the build. JDK 17.0.21+2 completed `testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs` in 1m 54s. All 34 JVM tests pass; both APK variants assemble and release vital lint passes. Separately, eight PowerShell evidence-runner checks, seven Python rendered-glyph fixture checks and actionlint pass. Hosted CI has not run. MODULE_BUILD_ID is `6ae6ee627d9941ddb4b03f429cb8d09607dd7378f8519ee8fa9356a1bc8d0688`. The manifest identifies code 6 / 0.2-rc4.

| Archived rc4 artifact | SHA-256 |
| --- | --- |
| `aa-mods-0.2-rc4-debug.apk` | `3bf67641390acbe20c09e148d6ede9bdaee4d5b9df70898c9cc02966515952e4` |
| `aa-mods-0.2-rc4-release-unsigned.apk` | `2c0024c4ba04e8226bd612c860fc30d912ae4754a98f919249c37f636f22dfec` |

Task-local archive: `artifacts/release-candidates/0.2-rc4-6af9547/`, outside Git. It contains both APKs, provenance.json, build.log, signature results and 34-test XML. The debug APK verifies under v2 with signer SHA-256 `09944d61610a1ec79fbfdaec958373f4963c36baee11bf8ffa94d290157578c6`. The unsigned release does not verify as signed, as intended. Runtime results for this historical archive are retained in testing.md; it is superseded by rc5. Earlier development-source runtime observations remain evidence for their own checkpoints and do not automatically certify rc4.

## Clean rc3 build checkpoint

Source `e4be0a875dbca523e5280dabf65e8f97188abe36` built in a fresh detached verification checkout, clean before and after the build. JDK 17.0.21+2 completed `testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs` in 1m 51s: all 24 tests pass, both APK variants assemble and release vital lint passes. MODULE_BUILD_ID is `2cbeb57921b884dd658b0c667e76b93e9d0ec2a761a8f011d551898cc9fe4227`. The debug manifest reports code 5 / 0.2-rc3, and apksigner verifies its v2 signature with the local debug certificate below.

| Archived rc3 artifact | SHA-256 |
| --- | --- |
| `aa-mods-0.2-rc3-debug.apk` | `0d6bac74541be3f09e988fa37c1d22cf5dab2e12d0006b24d4a43f1cc8ef8585` |
| `aa-mods-0.2-rc3-release-unsigned.apk` | `e0003ee44ecd7750df89c28607f6428b6822124feb618b347ba3ee01a96c612c` |

The task-local archive `artifacts/release-candidates/0.2-rc3-e4be0a8/` contains these APKs, provenance.json, the build log, signature result and 24-test XML. Exact-byte representative checks now cover 17.6/18.2 on-phone projection and cleanup, stable cold boot/framework injection, and beta DHU projection, retained native tabs, scored gameplay under simulated restrictions and DHU-to-phone handoff with touch/cleanup. Full acceptance remains open; these checks do not certify every feature or physical hardware. See testing.md for observations and limits.

## Combined rc2 build checkpoint

Source commit `eb40d7a85c6955777d75e66698cd079ce22ba3f3` was checked out into a fresh detached verification worktree, clean before and after the build. JDK 17.0.21+2 ran `testDebugUnitTest assembleDebug assembleRelease lintVitalRelease --no-watch-fs`: all sixteen tests passed, both APK variants assembled, and release vital lint passed. The workflow also passes actionlint. MODULE_BUILD_ID for both variants is `e01291afb8361621fde713f2518cb3ae44acfca1a1410f4995e77ac3dfa63314`.

| Archived rc2 artifact | SHA-256 |
| --- | --- |
| `aa-mods-0.2-rc2-debug.apk` | `79fa3ed1da3ff948b8bb4f3d5bec46ed8cf78e2671e3670b78d7590cdac7b1e0` |
| `aa-mods-0.2-rc2-release-unsigned.apk` | `f5fb40aa7cab93141a09ae0a5f44f9dc64a1cb96e94a52cdbdab4e557f6bb1d4` |

The debug APK verifies under v2 signing with the local signer fingerprint recorded below; its manifest reports versionCode 4 / 0.2-rc2. The archive is task-local `artifacts/release-candidates/0.2-rc2-eb40d7a/`, outside Git, including a provenance manifest, build/signature logs and the sixteen-test XML results. Exact-candidate 17.6 projection has smoke evidence. Stable API 36 repetition confirms native dashboard/tabs, Clock launch, recents and process closing, with five matching reports and the supported-build update control's accepted minimum. Beta repetition after reboot confirms the installed APK hash, fresh framework injection, all five report identities, native UI and a scored Diamond Rush interaction under simulated restrictions. The remaining acceptance audit is still open; these representative runs are not exhaustive runtime approval.

The upstream Kotlin/Vector architecture, application ID, preference keys, AGPL license and credits are retained. The candidate accepts only the base APK digests listed in Compatibility.kt. A matching version label alone is insufficient. Other architectures, splits or patch builds require independent artifact analysis and validation.

## Signing and installation

`assembleDebug` produces the installable development candidate signed with this workstation's Android debug key. That key is not the maintainer's release identity and is unsuitable for distribution. `assembleRelease` now produces an unsigned APK instead of silently signing a release with a debug key. No private signing key is committed or included in evidence.

A future distributable needs an explicitly chosen signing owner and a private external signing workflow. Verify the signed APK with apksigner and record its SHA-256 and signer certificate before distribution. Keep the same signing identity for subsequent updates. Signing decisions and publication remain pending.

Android refuses an in-place update when signing identities differ. Do not uninstall a user's original installation automatically: export or record preferences first, disable the module in Vector, and agree on the migration. The empty lab VM uses only local development builds and synthetic data.

## Updates

BuildConfig.UPDATE_REPOSITORY is empty for this branch. The settings page states that updates are installed manually, and the updater performs no GitHub request. The upstream updater remains available in source for a future explicitly configured channel. This prevents a local candidate from offering an unrelated upstream APK with a different signature or compatibility contract.

## Rollback

Disable AA Mods in Vector and restart Android Auto; reboot if System Framework was scoped. This removes process hooks. Permission grants already made by the microG system integration persist and are not represented as rolled back automatically. Restore app permissions through Android settings as needed, preserving user choices. Retain the prior module APK and its signer identity; Android may require an explicit downgrade or a preference-preserving migration when versionCode decreases. Revert focused Git commits for source rollback.

## Candidate artifact checkpoint

The source at `4d7c13f` builds with JDK 17 / SDK 36. Ten JVM tests pass; debug assembly, unsigned release assembly and release vital lint pass. The debug APK's manifest reports versionCode 3 and versionName 0.2-rc1. apksigner verifies its local debug signature.

| Artifact | SHA-256 |
| --- | --- |
| `app/build/outputs/apk/debug/app-debug.apk` | `e6972c376e285249aead7c1d9b202ce25435a368713ddaca1c8ab2ea0469ca41` |
| `app/build/outputs/apk/release/app-release-unsigned.apk` | `5904b17b7cf7e5113815908bda78a324cda26ddc9057ee36e44907e7bf64bf7e` |

Local debug signer certificate SHA-256: `09944d61610a1ec79fbfdaec958373f4963c36baee11bf8ffa94d290157578c6`. Rebuilding may change artifact bytes; verify against this checkpoint only for these exact files.

The debug candidate was installed and cold-booted in API 36. DHU completed TLS and rendered the tabbed launcher; all five process reports identify 0.2-rc1 and the exact 18.2 profile with no unavailable enabled groups. The welcome screen reaches Module loaded. This does not turn registration-only cases into behavioral passes.

## Outstanding acceptance

Combined-source build checkpoint at `1c9c1e4` (production source unchanged from `b414e61`): ten JVM tests pass, debug and unsigned release assemblies pass, and release vital lint passes. MODULE_BUILD_ID is `9d922c6379eeb7d72ad1779cdf99cd0612f7e00cae8841ac9de182df2f71eed7`. Debug SHA-256 is `854878ba991267d01eb8f207bda2f47df1e6d10d7c8cb1a8eb80c18310e195aa`; unsigned release SHA-256 is `a5ffdb5d8e1e52fead6c14b9e20ec2df8b636f0b8ee94b37521dfa06174a52ed`. These are build checks, not final combined runtime acceptance. Version metadata remains 0.2-rc1 / 3.

The first attempt stalled before configuration in Gradle's native filesystem detection (`PosixFileSystemFunctions.listFileSystems`), confirmed by a local thread dump. After stopping only that build's Java processes, the same tasks completed with `--no-watch-fs`. Logs and the diagnostic dump remain in the task-local evidence directory outside Git. No application-source change was needed.

Later stable checkpoint at source `2c14128` adds source-build and boot identity to diagnostics. JDK unit tests (10), debug/release assembly and release vital lint pass. MODULE_BUILD_ID is `6bd94b4c4046202ed05a6593262a30168da608c4d409ebc7e8353fd469f05214`. After a cold boot, the stored report boot count equals Android's current boot count (10 in this VM), the loaded build ID matches, and DHU again completes TLS and renders at the explicit 1080p offering. A previous same-version process without this build ID leaves the welcome page at Not yet, rather than passing the new installation's check.

| Later artifact | SHA-256 |
| --- | --- |
| Debug candidate | `7dc32da4c467670be7d778e74752567fdf47a2c99b064042896172f811c00f20` |
| Unsigned release | `863e6cc45e373864204b69d8ddb0fc08c98cbd6bf828edf268b273e94c23f600` |

Build ID hashes the app's production source/resources/assets and relevant Gradle configuration bytes. It is an identity check for local rebuilds, not an APK signature or provenance attestation. Reports from a different/missing build ID are ignored; reports from a different Android boot are not reused. Keep artifact SHA-256 and signing verification separate.



Rc6 immutable archive: artifacts/release-candidates/0.2-rc6-51fb05b/ in the task lab. MODULE_BUILD_ID b4b206d344c678cc264fe50c9fb7f243e39a5d9b54c52546ae8a2dd4bd8cb2b1. Debug APK SHA-256 5db70f8c5bc3085163fd893d519836ee50ce462580c73227b91e7469d853bdf8 (7549135 bytes); unsigned release SHA-256 1b086ac3637fd14df49f3dcacfa344eedd0b415e213fc4ccda65b2718eae022f (6120446 bytes). Debug v2 verification passes with the same local certificate SHA-256 09944d61610a1ec79fbfdaec958373f4963c36baee11bf8ffa94d290157578c6. Unsigned release verification intentionally fails and requires maintainer signing. The checkout is clean before and after the build; the archive includes logs, nine XML suites, signing outputs and provenance.json. Its initial runtime-pending field is retained as a historical checkpoint.

## Replacement rc7 freeze

VersionCode9 / versionName0.2-rc7 freezes the developer-start dispatch repair and explicit native-failure propagation after sourcecdee2f8. The earlier7cafed9 trial passes interrupted-client recovery and active DHU-to-phone handoff on all three exact profiles; those bytes are not rc7. The failure refinement passes42 JVM tests/debug assembly, and42 source-only evidence/glyph fixtures/actionlint pass. A new clean verification checkout and exact rc7 byte acceptance remain required. Earlier rc6 and trial archives remain immutable. No publication is authorized.

Rc7 clean-build result: frozenf965deb160c38f7ba3eab68eec5805d7667c9a11 passes42 JVM tests/10 suites, debug/release assembly and release vital lint in2m6s from clean attached aa-rc7-check checkout.42 source-only fixtures/actionlint pass. Builda681858cfc927a4f9588f80498ed3974b7b37f8db821b73ce2adb855b009bac8; debugSHAaa6848c57b7ad3c14a2e9a88a5c91c6cf07129f8713e3a6a11568fa828615727; unsignedSHA7414be53848208c16041585d2945bd54fac6c36ddcc696c201f5ee20157ee700. Archiveartifacts/release-candidates/0.2-rc7-f965deb includes17 files: APKs/provenance/build/fixtures/10XML/signing outputs. Debugv2 verifies with local certificateSHA09944d61610a1ec79fbfdaec958373f4963c36baee11bf8ffa94d290157578c6; unsigned release intentionally fails MissingMETA-INF/MANIFEST.MF. Exact-byte runtime acceptance is pending; no earlier trial is relabeled as rc7.
