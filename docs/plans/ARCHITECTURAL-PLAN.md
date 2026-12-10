# AA Mods: Android Auto compatibility update

Status: architectural direction accepted; implementation checklist prepared separately. No implementation goal has been created.
Prepared: 2026-12-10, Europe/Paris.

## 1. Scope and source identity

The requested URL, https://github.com/ImNoammm/aa-modso, returns HTTP 404 through GitHub's public API. The likely intended repository is https://github.com/ImNoammm/aa-mods. Approval of this plan should confirm that repository identity; if aa-modso is a separate private project, obtain that source before implementation.

The workspace originally contained only an empty Git repository. A separate, unmodified clone now exists at `upstream-aa-mods/` for inspection, preserving upstream history. Inspected baseline: `9c8eceb620e1a5bbec05e574217805b75fa5d68a`, release `v0.1`. Its available history consists of one initial public commit, so there is no earlier public implementation history to reconstruct.

Objective after approval: update AA Mods to work with an explicitly identified latest stable Android Auto build, with evidence for each existing feature, regression coverage for the original 17.6 target where obtainable, and complete maintenance documentation. Latest beta is a separate compatibility target. A beta result must not substitute for stable validation.

Discovery listings on 2026-12-10 suggest Android Auto 18.2.6646 stable and 18.3.1648 beta. These are provisional version families, not verified APK targets. Before mapping code, record full versionName, longVersionCode, architecture, split set, package name, source, signing certificate fingerprint, and SHA-256 for every analyzed APK. Recheck release availability at that point and freeze the milestone target; do not silently chase new releases indefinitely.

## 2. Established design and lineage

- Kotlin Android application, namespace/application ID `uk.noammm.aamods`.
- Vector/Xposed module using legacy Xposed API 82 and `assets/xposed_init`.
- `Entry.kt` owns hook registration and most feature implementation. Its comment explicitly identifies Android Auto 17.6 obfuscated names.
- `Prefs.kt` is the settings contract. Settings are written by the app and read inside Android Auto through `XSharedPreferences`.
- `AndroidAutoBridge.kt` provides restricted Android Auto IPC for module status, phone-screen transport, and root-assisted closing of apps.
- Existing settings UI, phone-screen implementation, protocol definitions, and in-app release updater remain the foundation.
- JDK 17, Gradle 8.10.2 with distribution checksum, AGP 8.7.3, Kotlin 2.0.21, compile SDK 36, target SDK 35, min SDK 26.
- AGPL-3.0; phone-screen code credits Headunit Revived and Michael Reid's headunit; icons credit Material Symbols under Apache 2.0. Preserve license, notices, attribution, author history, and identity.
- Upstream issue #1 recommends Vector in response to a legacy API warning. Retain Vector as the primary runtime. A modern Xposed API migration is separate work unless necessary for the compatibility fix.

Preserve preference keys, defaults, UI vocabulary, and existing feature semantics unless runtime evidence requires a documented change. Use small commits with explanations of changed behavior. Avoid a broad rewrite or unrelated dependency updates.

## 3. Findings and failure modes

1. Obfuscated classes, methods, constructors, fields, enums, and protobuf layouts are embedded throughout `Entry.kt`. Replacing a few class names cannot establish compatibility.
2. Upstream issue #2 reports `NoSuchMethodError` failures. Its attached logs still need analysis; this report supports the failure category, not a proven diagnosis for a specific latest build.
3. `safely()` catches registration failures by feature group and logs them. A group can already have installed earlier hooks when a later registration fails, leaving partial behavior.
4. `reportLoaded()` is sent from `:provider`. The welcome check checks the module's version and report time; it does not prove that the projection process or any feature hooks work.
5. Registration occurs for every Android Auto process. Process-specific requirements and class availability need explicit investigation.
6. Framework/microG behavior depends on Android OS internals as well as Android Auto. It needs its own OS/runtime evidence.
7. Release currently uses the debug signing configuration. Existing APK update compatibility depends on signing continuity, which must be checked before proposing distribution.
8. The PC has Git, ADB, and a Java 11 JRE on PATH. `C:\Android` currently exposes platform-tools only; no ADB device is connected. A build JDK and suitable SDK/runtime still need provisioning or discovery after approval.

No APK has been analyzed and no build, hook-resolution test, or runtime test has been performed during this planning stage.

## 4. Proposed architecture

Keep one Android application/module. Introduce a small compatibility boundary and migrate related hook groups incrementally.

```text
Vector/Xposed package callback
  -> identify Android Auto build + process + OS/runtime
  -> choose verified compatibility profile
  -> resolve and validate required symbols for each enabled feature
  -> install feature hooks through tracked registration
  -> publish process-specific compatibility report
  -> display loaded / installed / exercised status in existing UI

Build-time analysis tools + APK evidence
  -> reviewed symbol mappings and behavior notes
  -> compatibility profile + repeatable resolution checks
```

### Build identity and compatibility profiles

Introduce conceptual types such as `AaBuildIdentity`, `CompatibilityProfile`, and `HookSymbols`; final names should follow local Kotlin style. Profiles contain explicit logical symbols mapped to verified classes and members. Include parameter and return types, static/instance requirements, constructor signatures, required fields and field types, enum values, and relevant resource/flag/protobuf expectations.

Profile selection must distinguish full version codes and variants where code differs. Major/minor version names alone are insufficient. Fingerprints belong in the analysis manifest; expensive full-file hashing need not occur at every app start. An allowlisted identity plus runtime structural validation gates installation. Exact supported split/variant coverage must be stated.

Retain an explicit legacy profile for the inspected 17.6 implementation. Do not mark that profile runtime-verified until its exact artifact is identified and tested. Add the latest stable profile from artifact evidence. Unknown builds disable unverified obfuscated hooks and show an actionable unsupported-build state. Independently validated framework hooks may run only when their own prerequisites pass.

### Symbol resolution and validation

Put version-specific symbol names behind the compatibility boundary. Hook behavior should use logical names rather than scattered obfuscated string literals. Resolve lazily per process and enabled feature; cache resolved reflection objects within that process. No disk cache is needed initially.

Validate all required symbols before installing a feature. A matching method name/signature is necessary but does not prove semantics: the mapping record must also explain the relevant call flow, fields, values, and evidence. Keep release profiles reviewed and deterministic.

Use decompiled strings, signatures, control flow, call relationships, and protobuf metadata during offline discovery. Introduce runtime DEX scanning only if static profiles prove insufficient and a measured benefit justifies the dependency, startup cost, ambiguity handling, and cache invalidation. Do not scan broadly or hook the first candidate by name similarity.

### Feature installation and dependencies

Keep `Entry` as the entry point, extracting only cohesive groups as they are migrated. Describe each feature's dependencies and intended processes explicitly. Shared facilities such as flag access, open-app tracking, dashboard behavior, and recents must have a clear dependency graph.

For each feature: check preference and prerequisites, resolve every required symbol, install through tracked helpers, and retain Xposed unhook handles. On registration failure, remove newly installed hooks for that feature where supported and report failure. Install shared prerequisites separately with dependency tracking so rollback does not remove another feature's hooks. Constructor hooks need equivalent tracking.

Registration rollback cannot undo callbacks already executed or arbitrary side effects. Keep installation early, avoid side effects during registration, guard callback failures, and document where process restart is necessary. Rate-limit diagnostics and isolate a failing feature without pretending dependent features remain healthy.

### Diagnostics and UI

Extend the existing bridge rather than creating a separate service or network endpoint. Preserve its Android Auto caller restriction and validate report sizes and fields. Record Android Auto identity, module version/build, process, runtime/OS, profile, timestamp/session, and per-feature status/reason. Keep separate process reports so a provider report cannot mask projection-process failures.

Distinguish disabled-by-setting, unsupported, resolution-failed, installation-failed, installed, and behavior-verified. Installation is not runtime verification. Surface concise status in the welcome/settings screens and allow a local diagnostic export with sensitive data omitted. Reject stale reports after module or Android Auto updates; use build/session identity as well as timestamps.

## 5. Hook migration order

| Stage | Features | Required evidence |
| --- | --- | --- |
| Foundation | Build/process identity, profiles, status transport, registration tracking | Unknown-build rejection; accurate status; preserved caller checks |
| Shared configuration | Phenotype flags, package-filter proto, forced-app handling, telemetry binds | Correct value types and unchanged flags; intended service binds only |
| Startup and apps | Launcher startup, autoplay, app allowlist, phone apps, default apps, pinned apps | Real projection startup and app launches; preference behavior |
| Stateful UI | Open-app tracking, recents, dashboard, rail, closing and reconnecting media | Correct dependency behavior; no reopened closed music app; layout checks |
| Phone screen and tuning | Developer-server transport, USB changes, density, frame rate, resolution, tiles, notification controls | Connect/disconnect/reconnect; scaling and input; screen layouts |
| OS-sensitive features | microG redirect, framework access, existing driving-status hooks | Separate OS/runtime matrix; isolated bench validation; no broad framework matching |

This order follows shared dependencies. A feature inventory will include every existing setting and non-optional hook so no feature disappears merely because it is less visible.

## 6. Work phases and reviewable outputs

### Phase A: reproduce and freeze the baseline

- Confirm repository identity and inspect all applicable repository instructions.
- Preserve the upstream checkout; create a `codex/` implementation branch/worktree using the desktop worktree conventions and attach it to the chat.
- Discover installed SDK/JDK tools, then provision JDK 17 and required Android SDK components in documented locations. Verify downloads and record versions.
- Build the untouched baseline with the existing Gradle wrapper. Record failures before adjusting dependencies or build configuration.
- Retrieve upstream issue logs; identify their Android Auto/OS/runtime versions and reproduce the relevant failure on a controlled runtime where possible.
- Identify exact original and latest stable APKs, record provenance and hashes, and prepare isolated analysis artifacts outside tracked source.

Output: baseline report, feature inventory, artifact manifest, reproducible build instructions.

### Phase B: map the new target

- Use Codex's built-in REA MCP in the initial artifact analysis. Supplement it with JADX, apktool, or other downloaded tools as necessary; record tool versions, commands, artifact identities, and evidence.
- Map every hook dependency, including stable-looking Android classes and resource/flag names.
- Record old symbol, new symbol, signature, semantics, discovery method, evidence location, and confidence.
- Produce a feature dependency/process map and identify removed or materially changed behavior.

Output: reviewed mapping table, compatibility profile design, documented blockers and adaptations. Do not invent replacements for removed behavior.

### Phase C: implement incrementally

- Add identity/profile selection and accurate diagnostics first.
- Migrate one feature group at a time through the compatibility boundary.
- Keep preferences and bridge contracts backward compatible, or document and test any required migration.
- Add targeted resolver, selection, dependency, rollback, and stale-report tests. Test failure cases and ambiguity, not just successful map lookups.
- Add build/lint/test CI using the pinned toolchain and wrapper; do not upload proprietary APKs or sensitive logs to CI.

Output: focused commits, buildable APK, feature-level compatibility results.

### Phase D: runtime validation

- Set up and validate a virtual Android machine first, with root and Vector, before considering physical hardware. Match ABI to APK support and verify that hooking actually works in the chosen image.
- Use Google's Desktop Head Unit as the projection endpoint. It emulates a head unit, not the phone's Android Auto process. An Android Automotive OS emulator is not a substitute for this phone-side module.
- Snapshot disposable environments and keep controls for module disabled and enabled with all optional features disabled.
- If emulator restrictions prevent realistic projection or Vector injection, use a physical rooted device for the remaining validation. QEMU is an option when it solves a specific limitation, not an assumed requirement.
- Exercise enabled features individually, shared dependencies, normal defaults, and representative combinations. Validate navigation/media/calls still function; test reconnection, process death, restart, and unknown-build behavior.
- Run stock Play Services first; microG is a separate environment. Test framework scope disabled and enabled as applicable.
- Validate screen sizes/orientations and touch/rotary input where affected. Run existing driving-state behavior in an isolated test bench.
- Record startup overhead, repeated-session stability, exceptions, observed output, and exact environment for each result.

Output: commands/scripts, logs, screenshots where useful, results matrix with pass/fail/unverified/unsupported. Report environmental blockers explicitly. No runtime support claim based on compilation or static symbol matching alone.

### Phase E: finish documentation and package

- Update README compatibility/install/troubleshooting content and changelog.
- Confirm license/credit preservation and source availability for distributed changes.
- Inspect the upstream release APK signing certificate and determine whether an upgrade signed by the original maintainer is possible. Keep local test signing distinct; do not silently replace release signing or claim update continuity without the signing key.
- Check the existing updater's repository/channel behavior before distribution, so a fork or test build does not unexpectedly update from another channel.
- Produce release candidate APK, checksum, source commit, build instructions, compatibility matrix, known limitations, and rollback instructions.
- Keep all work local. Do not open a PR on the original repository during implementation. Only consider upstream submission after all implementation and validation are complete and the user explicitly requests it. No automatic push, PR, or release publication.

## 7. Documentation maintained throughout implementation

Use concise Markdown in the repository's existing documentation style. Proposed organization:

- `docs/architecture.md`: entry points, processes, IPC, preferences, feature dependencies, compatibility boundary.
- `docs/compatibility.md`: exact Android Auto builds/variants, OS/Vector combinations, per-feature verified coverage.
- `docs/hook-mappings.md`: logical symbols, old/new members, signatures, evidence, and reasons for adaptations.
- `docs/development.md`: pinned tools, build, analysis, emulator/device/DHU setup, commands, troubleshooting.
- `docs/testing.md`: controls, scenarios, expected results, artifact locations, reproducible runs.
- `docs/decisions/`: brief records of decisions with tradeoffs, especially profiles versus scanning and legacy API retention.
- `docs/research/`: dated investigation notes and artifact manifests; exclude proprietary binaries, private data, and bulky generated output.
- `CHANGELOG.md`: user-visible behavior and exact compatibility changes.

Each implementation commit updates the relevant mapping, decision, or test evidence. Separate observations, hypotheses, and verified results. Retain earlier findings when useful, marking superseded conclusions clearly.

## 8. Acceptance criteria

The implementation goal is complete only when:

1. The repository and exact latest stable milestone target are fixed and documented.
2. A clean checkout builds using documented pinned tools; relevant checks pass.
3. Every existing feature has an explicit supported/unsupported result and explanation. Required functionality has runtime evidence on the target build; an unavailable feature remains an open scope decision rather than being silently counted as success.
4. Module injection, symbol resolution, hook installation, and behavior verification are distinguished in diagnostics.
5. Unsupported builds and missing dependencies produce an accurate status without installing speculative obfuscated hooks.
6. Partial registration and process-specific failure paths are exercised; stale status cannot report a newly updated target as working.
7. Latest stable projection works in the recorded test environment, including startup, navigation/media, feature toggles, reconnect, and restart. Beta and microG results are recorded separately.
8. Legacy 17.6 regression status is recorded honestly, including any inability to obtain or run the original variant.
9. Documentation, provenance, attribution, release notes, checksums, and recovery instructions are complete. A release-signing or hardware blocker is clearly identified and resolved or explicitly accepted before claiming completion.

## 9. Approval boundary and proposed future goal

This document is the architectural proposal. The upstream source remains unchanged. No tools were installed and no VM was started during planning.

Approval should confirm `ImNoammm/aa-mods` as the intended source and authorize Phases A-E for local implementation and validation. Default scope is latest stable first, preserving the existing features and Vector lineage; beta compatibility is tracked separately.

Suggested goal once approved: "Update ImNoammm/aa-mods from baseline 9c8eceb to support the exact latest stable Android Auto build identified at kickoff, preserving its Kotlin/Vector architecture, preference behavior, AGPL lineage and credits; implement verified build-specific hook mappings, feature-level diagnostics and safe failure behavior; build and validate with Vector and Desktop Head Unit in a controlled Android runtime; maintain complete architecture, mapping, compatibility, test and release documentation; deliver a reviewable release candidate with honest per-feature evidence and documented limitations."

## Sources

- Source and README: https://github.com/ImNoammm/aa-mods/tree/9c8eceb620e1a5bbec05e574217805b75fa5d68a
- Release: https://github.com/ImNoammm/aa-mods/releases/tag/v0.1
- Hook failure report: https://github.com/ImNoammm/aa-mods/issues/2
- Runtime lineage discussion: https://github.com/ImNoammm/aa-mods/issues/1
- Provisional release discovery: https://www.apkmirror.com/apk/google-llc/android-auto/
- Official Desktop Head Unit instructions: https://developer.android.com/training/cars/testing/dhu
