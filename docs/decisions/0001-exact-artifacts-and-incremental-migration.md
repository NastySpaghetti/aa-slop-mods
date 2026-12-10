# Exact artifacts and incremental migration

Decision date: 2026-12-10. Status: implemented foundation; feature migration ongoing.

## Problem

The original module's 17.6 names refer to unrelated classes in 18.2. Some method owners split or move, so a class-renaming table is insufficient. Module injection and a provider callback cannot establish successful hook installation or projection.

## Decision

Select a compatibility profile by SHA-256 of the installed base APK before Android Auto hook installation. The known digest binds to the exact offline-inspected and separately signature-verified artifact. Record the full version code for documentation; do not select a profile from a version family. Different variants or split-base encodings need their own reviewed identity. Unknown APKs report unsupported and do not receive speculative Android Auto hooks.

The initial 17.6 profile preserves legacy hook behavior for the acquired matching artifact; it is not a claim that every legacy feature has passed regression testing. The 18.2 profile initially exposes only migrated flag symbols and the existing framework telemetry bind hooks. Other enabled features are reported unsupported until migrated and tested. This is an intermediate development state, not a finished compatibility release.

The flag adapter resolves both exact accessors and validates the flag-name field and optional package-filter fields before registration. It installs through a tracked operation that removes earlier registrations if a later one throws. Empty registrations are rejected. This avoids the original `hookAllMethods` silent-empty result. Rollback cannot undo executed callbacks; a restart may still be necessary.

Separate process reports are stored through the existing caller-restricted bridge. Reports are invalidated across module/Android Auto install generations and retained separately for provider/projection/car processes. The welcome status describes loading and unavailable hooks; it does not call provider injection "Working" or claim video projection.

## Tradeoffs and next steps

Hashing a roughly 35 MB base APK once per injected process adds I/O; measure it in the runtime and optimize with a sound invalidation key only if necessary. No runtime DEX-scanning dependency is introduced. Static profiles remain reviewed and deterministic.

The legacy feature groups still require conversion to complete preflight/rollback and explicit dependencies. Per-feature reports currently describe registration results, not callback execution or verified behavior. Add detailed diagnostics export and complete migrations before release. System-server microG hooks remain a separate OS-sensitive validation task.

## Evidence

See `docs/research/mapping-findings.md`, `docs/research/baseline-2026-12-10.md`, and `docs/research/virtual-lab.md`. The untouched upstream release reproduced `NoSuchMethodError` and wrong-field-type errors in the new VM's projection/car/shared processes on the selected 18.2 artifact. Exact error logs remain in local evidence outside Git.
