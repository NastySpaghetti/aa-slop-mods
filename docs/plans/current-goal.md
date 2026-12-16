# Active implementation goal

This document records the user's amendments to the original approved plan. The original plan remains a historical snapshot.

Update ImNoammm/aa-mods from baseline 9c8eceb, preserving Kotlin/Vector architecture, preference keys, AGPL lineage and credits. Support the exact analyzed 17.6.663454 legacy artifact, 18.2.664624 stable milestone and user-supplied 18.3.165004-release.daily beta. Identify each artifact independently and reject unknown APK digests safely. Use REA artifact evidence and a controlled rooted Android VM with Vector and Desktop Head Unit. Deliver a locally validated release candidate with honest per-feature evidence, complete architecture/mapping/compatibility/test/release documentation and focused Git history.

## Native feature preservation


The user's clarification on 2026-12-10 makes native feature preservation an acceptance requirement: **the mod adds features; it must not remove Android Auto's native or newly introduced beta features as an incidental compatibility measure.** The 18.3 beta is desired specifically to retain its newer functionality.

- Keep Entertainment alongside Car Optimized Apps and Phone Apps. Do not merge away its content or remove its tab.
- Keep the old mod's freedom: Phone Apps, always-parked mode, sideloaded car apps, recents and the existing restriction controls remain available. Do not disable these capabilities under the label of native-feature preservation.
- Preserve existing preference keys, saved choices and established defaults unless the user specifically requests a change. Intentional controls such as hiding tiles, muting notifications or using the open-apps layout remain available and clearly described.
- Expose the layout choice separately so recents can coexist with the native dashboard/recommendations as well as the old mod's open-apps layout. Keep the old layout behavior available.
- If newer Android Auto adds restrictions, analyze their actual enforcement and provide options to revert or disable them where technically possible. Distinguish verified controls from restrictions still under investigation.
- Do not force a legacy layout or disable new native features merely to make an older hook work. If a feature cannot coexist, fail that mod feature safely and report the limitation.
- Distinguish an intentional optional override from an unintended regression. Review each migration and flag override against this rule, including newer beta behavior.
- Verify app/tab placement and representative native flows in the VM, alongside the added mod features. Static registration is not enough.

## Delivery authorization history

The original implementation authorization kept all work local. On2026-12-16 the user explicitly authorized uploading all changes to their fork, https://github.com/NastySpaghetti/aa-slop-mods, with a clear AI-driven-fork disclosure and detailed change rundown. That instruction authorizes the reviewed source/history push to this fork. It does not authorize an upstream PR, an upstream push, a binary release, or publishing credentials/proprietary lab artifacts. Earlier local-only statements remain historical checkpoints. Tool installation, artifact analysis and isolated VM testing remain authorized. Do not claim physical head-unit, USB or microG-only ROM coverage without evidence.

## Completion evidence

The final candidate must identify its source/build/signing/artifact provenance, combine the old mod's freedom with newer native features, retain all three exact compatibility profiles, pass appropriate build/unit checks, render actual projection and report per-feature successes, limitations and remaining hardware-dependent coverage accurately.

On2026-12-17 the owner additionally authorized the rc9 binary prerelease with APK/full release notes. The retained development signing identity preserves existing test-build upgrade compatibility. Key material and passwords remain outside Git and online assets. Upstream changes remain separately unauthorized, and documented validation limits remain open.
