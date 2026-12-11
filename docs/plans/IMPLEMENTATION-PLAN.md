# AA Mods implementation plan

Prepared: 2026-12-10, Europe/Paris.
Status: implementation active; rc9 archived and delivered locally. Completion remains open. The unchecked phase lists below preserve the original planning checklist; current evidence and remaining work are tracked in [the acceptance audit](../acceptance-audit.md), not inferred from unchecked historical boxes.

Architectural basis: [ARCHITECTURAL-PLAN.md](ARCHITECTURAL-PLAN.md).
Source: `ImNoammm/aa-mods`, baseline `9c8eceb620e1a5bbec05e574217805b75fa5d68a`.
The original `aa-modso` URL returned 404; this plan uses the matching public `aa-mods` repository discussed with the user.

## Working agreement

- Use Codex's REA MCP during initial artifact analysis. Install and use additional tools when necessary to answer concrete questions.
- Validate in a virtual Android machine first, with root, Vector, Android Auto, and AA Mods. Use Windows Desktop Head Unit as the projection endpoint.
- Preserve the author's Kotlin/Vector design, preferences, identity, feature behavior, AGPL licensing, attribution, and public Git history.
- Keep documentation and source changes in Git, with focused commits and recorded validation.
- No upstream PR during implementation. Do not push, publish a release, or open a PR automatically. An upstream PR is considered only after the work is finished and the user explicitly requests it.
- Do not claim compatibility from compilation, module injection, or matching method signatures alone.

## Git organization

The workspace root is a planning repository. It tracks these plans and its `.gitignore`. `upstream-aa-mods/` is a separate clone with its own complete upstream history and is ignored by the planning repository; it must never be added as an accidental embedded repository/gitlink.

Implementation will retain that source repository as its history root. Before code changes, create a `codex/android-auto-compat` branch in an attached worktree under `<CHECKOUT_ROOT>`, checking that the destination does not already contain unrelated work. Keep the inspected upstream checkout clean. Use the desktop attachment tool to associate the worktree with this chat.

Copy the approved plans into the source worktree under `docs/plans/` in its first documentation commit. Thereafter, source implementation documentation lives alongside source code; the planning repository retains the original agreed plan. Record any later scope changes in source decision records.

Before each commit, inspect `git diff`, run applicable checks, and stage named files. Never commit APKs, extracted/decompiled proprietary code, downloaded executables, VM disks/snapshots, signing keys, credentials, or raw personal logs. Track sanitized analysis notes, checksums, manifests, scripts, and test results instead. Add appropriate ignores in the source worktree as needed.

Use a checkpoint commit after each coherent stage. Record failed checks as failures and distinguish them from checks not run. Do not rewrite upstream commits or change the configured upstream remote to another repository.

## 1. Baseline and tool inventory

- [ ] Read applicable `AGENTS.md` instructions in the implementation location.
- [ ] Create and attach the source worktree; record baseline commit and branch.
- [ ] Inventory JDK, SDK, emulator, hypervisor support, disk space, REA MCP capabilities, and existing tools without dumping credentials.
- [ ] Provision JDK 17, SDK 36/build tools, emulator/image, DHU, and analysis tools as needed. Record sources, versions, and integrity checks.
- [ ] Build unchanged upstream with the pinned Gradle wrapper; document any pre-existing build failures before changing dependencies.
- [ ] Inventory every setting and unconditional hook, dependencies, expected process, and version-sensitive symbols.
- [ ] Inspect upstream issue #2 attachment and record its actual AA/Android/Vector environment and errors.

Exit: reproducible baseline build or specific diagnosed build blockers, complete feature inventory, documented toolchain.

Suggested commit: `docs: record baseline, toolchain and feature inventory`.

## 2. Establish the virtual Android test bench

- [ ] Select an Android phone image/VM that can support root and Vector; verify ABI compatibility with available Android Auto variants.
- [ ] Document OS image, root method, Vector version, services, networking, graphics, and ADB configuration.
- [ ] Verify root and real Vector injection using logs and an observable check.
- [ ] Install the untouched module and exact original Android Auto build where obtainable.
- [ ] Establish module-disabled projection through Windows DHU, then module-enabled baseline behavior.
- [ ] Save clean and configured snapshots; create reproducible launch, log-collection, and recovery scripts.
- [ ] Check reconnect, process restart, and VM restart. Record limitations independently from module bugs.

Exit: demonstrated VM-to-DHU projection and hook injection, or a specific reproducible environment limitation with alternative virtual-image investigation documented. Do not silently substitute an Automotive OS emulator for phone-side Android Auto. If physical hardware is required for remaining tests, identify exactly what could not be established virtually.

Suggested commit: `docs: document virtual Android and DHU test bench`.

## 3. Freeze artifacts and analyze with REA

- [ ] Recheck latest stable availability and freeze the exact milestone target. Keep beta separate.
- [ ] Acquire the original and latest stable APK/split sets; verify package, signature, full versions, ABI, and SHA-256. Record provenance without redistributing binaries.
- [ ] Use REA MCP to inspect and compare relevant DEX/classes, members, call flow, and protocol structures. Use supplementary tools where REA does not answer the question.
- [ ] Map classes, methods, constructors, fields, enum values, protobuf layouts, resource names, and flags used by each feature.
- [ ] Record logical symbol, original/new symbol, complete signature, semantic evidence, process, and confidence.
- [ ] Separate missing symbols from removed behavior and altered semantics. Resolve ambiguous candidates before implementation.

Exit: evidence-backed mapping and dependency/process tables sufficient for each feature being migrated. Unknown mappings remain explicit blockers.

Suggested commit: `docs: map Android Auto compatibility targets from artifact evidence`.

## 4. Compatibility foundation and diagnostics

- [ ] Add exact build identity/profile selection and a documented legacy 17.6 profile.
- [ ] Add per-feature symbol resolution and structural validation before hook installation.
- [ ] Track installation/unhook handles and shared dependencies; handle partial failure with honest restart requirements.
- [ ] Report per-process and per-feature status using the existing restricted bridge.
- [ ] Distinguish loaded, disabled, unsupported, failed, installed, and behavior-verified states.
- [ ] Invalidate stale reports after AA/module updates and across runtime sessions.
- [ ] Add meaningful tests for unknown builds, signature mismatch, dependency failure, rollback, and stale reports.

Exit: an unsupported build cannot install speculative obfuscated hooks or appear fully working from a provider-only report.

Suggested commits: `feat: add verified Android Auto compatibility profiles`; `feat: report feature and process compatibility`.

## 5. Migrate feature groups

Migrate and test one coherent group per commit. Preserve existing settings/defaults. Include all unconditional hooks in the inventory.

- [ ] Shared flag access, package-filter proto, forced-app handling, telemetry service hooks.
- [ ] Launcher startup/autoplay, app allowlist, phone apps, default apps, pinned apps.
- [ ] Open-app tracking, dashboard, recents, rail, closing apps, media connection lifecycle.
- [ ] Phone-screen transport and USB behavior, app density, frame rate, resolution, tiles, notifications.
- [ ] microG and framework access, with separate OS/runtime evidence.
- [ ] Existing driving-status behavior, validated on an isolated bench.

For every group: resolve all prerequisites, inspect behavior evidence, implement minimal changes, build/check, exercise individually in the VM/DHU, record observed results, update mappings and compatibility matrix, then commit. Runtime scanning is deferred unless deterministic profiles prove inadequate and a decision record justifies it.

Exit: all existing features have an explicit outcome; no silent feature omission or unsupported fallback.

Suggested commit pattern: `fix: support <feature group> on <verified AA build>`.

## 6. Regression and integration validation

- [ ] Test module disabled, enabled with optional features disabled, individual features, default settings, and dependency combinations.
- [ ] Verify projection startup, navigation, media, calls where the environment supports them, app launch/close, and autoplay behavior.
- [ ] Exercise reconnect, process death, restart, update/stale status, and unsupported builds.
- [ ] Check relevant display sizes/orientations and touch/rotary input.
- [ ] Validate stock Play Services first; record microG separately.
- [ ] Compare original 17.6 where obtainable and latest stable. Record beta coverage separately if undertaken.
- [ ] Measure startup overhead and repeated-session stability with fixed scenarios and logs.
- [ ] Add appropriate pinned build/lint/test CI without proprietary artifacts.

Exit: exact environment and per-feature pass/fail/unverified/unsupported results are documented. Required unresolved failures remain open; an emulator limitation is not a pass.

Suggested commit: `test: add compatibility checks and record projection validation`.

## 7. Documentation and local release candidate

- [ ] Complete architecture, mappings, compatibility, development, testing, decision records, and sanitized evidence manifests.
- [ ] Update README, troubleshooting, changelog, and rollback instructions.
- [ ] Verify original license/credits and preserve notices in derived material.
- [ ] Inspect release signing/update continuity and updater channel behavior; document local test signing and maintainer-key requirements.
- [ ] Build the final candidate from a clean checkout, run required checks, record source commit and APK checksum.
- [ ] Review final diff and Git status, ensure all intended source/docs are committed, and deliver paths and limitations.

Exit: reviewable local release candidate meeting the architectural acceptance criteria. No upstream PR, push, or publication.

Suggested commits: `docs: publish compatibility and recovery guidance`; `build: prepare local compatibility release candidate`.

## Execution record

The original planning snapshot above was approved and implementation is active. Current checkpoint,2026-12-11:

- Baseline/toolchain and original feature inventory: [baseline investigation](../research/baseline-2026-12-10.md), [development](../development.md), [architecture](../architecture.md).
- Exact artifacts, REA/supplementary analysis and compatibility migration: [mapping findings](../research/mapping-findings.md), [compatibility](../compatibility.md), and source-specific research records. Three independently selected profiles are implemented.
- Rooted phone VMs/Vector/actual DHU: [virtual lab](../research/virtual-lab.md). Host-GPU configured cases pass; software-rendered failures remain recorded.
- Frozen candidate:3aae746,0.2-rc9/code11,clean archive and installable debug APK. [Candidate validation](../candidate-validation.md) records46 JVM tests,42 source-only fixtures, assemblies/lint and exact hashes.
- Current runtime: [rc9 record](../rc9-runtime-validation.md) includes all-profile H/V/controller/glyph/no-Back/reconnect and interrupted-client recovery; stable fresh framework/media/notification/simulated-call/default-media/handoff cases; beta newer native tabs/Phone Apps/gameplay/directional native Back; diagnostics export. Observations from older bytes remain labeled separately.
- Release/lineage: [release policy](../release.md), [lineage review](../research/lineage-review.md), [acceptance audit](../acceptance-audit.md). All work remains local. Physical/eligible-transport limits and required behavior gaps are open; local delivery does not claim full completion.

The audit is the current requirement-by-requirement record. Neither this execution summary nor the original checklist substitutes for missing behavior evidence or user acceptance of external limits.
