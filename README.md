<p align="center">
  <img src=".github/icon.svg" width="112" alt="AA Mods">
</p>

<h1 align="center">AA Slop Mods — AI-driven compatibility fork</h1>

**This is an experimental, AI-driven fork of [ImNoammm/aa-mods](https://github.com/ImNoammm/aa-mods), maintained by [NastySpaghetti](https://github.com/NastySpaghetti).** Compatibility implementation, analysis, tests and documentation were produced with OpenAI Codex under human direction. It continues the original Kotlin/Vector architecture and AGPL-3.0 lineage. AI-generated code and test results require review; support is limited to the exact artifacts and cases documented below.

The searchable flag manager in this AI-coded fork takes its flag-management and local-discovery inspiration from **[HighwindBR/AA-Experiments](https://github.com/HighwindBR/AA-Experiments)** (GPL-3.0-or-later). Its authors deserve explicit credit. The current panel and bounded DEX name scanner are independently implemented for this project's existing Kotlin/Vector architecture; no AA-Experiments source has been copied. Candidate names do not establish verified flag types, defaults or support.

The current **0.3.0-dev3** development candidate includes the searchable flag manager, a shared preference-restoration fix and generic certificate-identity recognition for phone-screen projection. Representative regression checks pass on the exact supported **17.6.663454**, **18.2.664624** and **18.3.665004 release** artifacts. The owner reported successful testing on 17 December 2026; the precise physical test coverage and installed APK digest were not independently captured. See the [before/after regression matrix](docs/cross-version-regressions.md), [generic TLS design](docs/decisions/generic-phone-screen-tls.md) and [candidate provenance](docs/0.3-dev3-provenance.json) for evidence and limits.

The [flag manager documentation](docs/flag-manager.md) and [18.3 release comparison](docs/research/aa-18.3-release-comparison.md) explain the feature and artifact scope. The published rc9 APK predates this work and does not contain the flag manager or support the new 18.3.665004 release.

The purpose is to retain the original module's features while supporting newer Android Auto builds, with development profiles for **17.6.663454**, **18.2.664624-release** and **18.3.665004-release**. The development 18.3 release mapping replaces the daily beta and remains under validation; the published rc9 keeps its original beta support. Native Entertainment and Phone Apps remain available. Read the [full fork/upload rundown](docs/fork-upload-review.md), [compatibility outcomes](docs/compatibility.md) and [known limitations](docs/acceptance-audit.md).

**[Download the rc9 prerelease APK and full release notes](https://github.com/NastySpaghetti/aa-slop-mods/releases/tag/v0.2-rc9).**

Published prerelease: **0.2-rc9**, clean build archived; core H/V rail/input/reconnect checks pass on all three supported profiles, with broader acceptance still open. See the [release assessment](docs/release-assessment.md) for candidate provenance, verified results and open startup defects. The rc9 APK and public checksums/provenance are release assets; raw lab evidence remains local. Older candidate results below retain their original identities.

<p align="center">
  Tweaks for Android Auto.
</p>

<p align="center">
  <a href="https://github.com/NastySpaghetti/aa-slop-mods/actions/workflows/build.yml"><img alt="Fork build and unit checks" src="https://github.com/NastySpaghetti/aa-slop-mods/actions/workflows/build.yml/badge.svg"></a>
  <a href="https://github.com/ImNoammm/aa-mods/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/ImNoammm/aa-mods?label=upstream%20release&color=9772FF"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <a href="LICENSE"><img alt="AGPL-3.0" src="https://img.shields.io/badge/license-AGPL--3.0-lightgrey"></a>
</p>

<p align="center">
  <a href="https://www.buymeacoffee.com/Noamm"><img alt="Buy Me A Coffee" src="https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png"></a>
</p>

AA Mods is a Vector (Xposed) module that changes how Android Auto behaves on your phone and on the car screen.
Everything is a switch in its settings app.

This local compatibility branch continues ImNoammm's AA Mods from commit `9c8eceb`. Development has exact-artifact profiles for Android Auto **17.6.663454**, **18.2.664624-release**, and **18.3.665004-release**, ARM64 / Android 12L+. The published rc9 instead retains its original daily-beta target; its historical observations below do not certify the new release. Other APKs are rejected by digest instead of guessing internal class names. The frozen `0.2-rc9` candidate passes clean-checkout build checks and exact-byte horizontal/vertical rail, controller, immediate-reconnect and interrupted-client recovery checks on all three profiles. Current stable cases include media controls/close/reopen, message muting with simulated-call preservation, configured media choice, encoder-rate option contrast, disabled-Google-app projection, custom web-tile touch and active phone-head-unit handoff. Beta retains the newer tabs, Phone Apps and restricted-sensor game input with directional-controller Back return. Source-specific results and limits are in [candidate validation](docs/candidate-validation.md), [the compatibility matrix](docs/compatibility.md) and [the acceptance audit](docs/acceptance-audit.md). No upstream release or publication is implied.

The goal is the old mod's freedom with newer Android Auto features: Phone Apps, Always parked and restriction controls remain available while Entertainment stays alongside the other native tabs. Open apps layout keeps the legacy behavior available and can be turned off to retain the native dashboard/recommendations with recents. Intentional hiding and muting remain configurable. See [the active requirements](docs/plans/current-goal.md).

I wanted Android Auto to do what I tell it: open on the launcher instead of starting navigation and music by
itself, let me close apps, run on microG and stop sending Google its telemetry. It grew from there.

## Features

These inherited feature descriptions identify the available controls. They are not blanket validation claims: resolution negotiation and physical audio/USB still need eligible runtime evidence, and microG results remain specific to the recorded VM configurations. See the compatibility matrix for each outcome.

<table>
  <tr><td><img src=".github/icons/apps.svg" width="32" alt=""></td><td>Open any app on your phone inside Android Auto.</td></tr>
  <tr><td><img src=".github/icons/local_parking.svg" width="32" alt=""></td><td>Always parked, so typing and full lists stay unlocked while the car moves.</td></tr>
  <tr><td><img src=".github/icons/home.svg" width="32" alt=""></td><td>Start on the app launcher. No navigation, music or autoplay until you open them yourself.</td></tr>
  <tr><td><img src=".github/icons/overview_key.svg" width="32" alt=""></td><td>A recents button to switch between open apps or close them. Closing an app really stops it, music apps included.</td></tr>
  <tr><td><img src=".github/icons/smartphone.svg" width="32" alt=""></td><td>The car screen on the phone itself, for cars without a screen.</td></tr>
  <tr><td><img src=".github/icons/install_mobile.svg" width="32" alt=""></td><td>Sideloaded car apps, ones with Android Auto support that aren't from the Play Store.</td></tr>
  <tr><td><img src=".github/icons/speed.svg" width="32" alt=""></td><td>Lighter on older phones, with a lower frame rate and a cap on the car screen resolution.</td></tr>
  <tr><td><img src=".github/icons/block.svg" width="32" alt=""></td><td>No required Google apps: it runs without Google Maps, the Google app or Speech Services.</td></tr>
  <tr><td><img src=".github/icons/shield.svg" width="32" alt=""></td><td>Android Auto's telemetry switched off.</td></tr>
  <tr><td><img src=".github/icons/admin_panel_settings.svg" width="32" alt=""></td><td>microG instead of Play Services, so Android Auto never talks to Play Services.</td></tr>
  <tr><td><img src=".github/icons/notifications_off.svg" width="32" alt=""></td><td>Muted notifications (calls, media and navigation still show) and no News or Weather tiles.</td></tr>
  <tr><td><img src=".github/icons/flag.svg" width="32" alt=""></td><td>Android Auto's hidden UX Prototype web app, and raw flag overrides for everything else.</td></tr>
</table>

## Getting it

You'll need a rooted Android runtime with Vector and an exact supported Android Auto artifact. AA Mods hooks Android Auto's internal code, which changes with every version. A matching version label alone does not establish a matching APK; see [artifact identities](docs/research/baseline-2026-12-10.md).

1. Download the [rc9 prerelease](https://github.com/NastySpaghetti/aa-slop-mods/releases/tag/v0.2-rc9), or build it using [development instructions](docs/development.md). Original upstream releases remain at [ImNoammm/aa-mods](https://github.com/ImNoammm/aa-mods/releases); they are separate artifacts.
2. In Vector, turn on AA Mods and tick Android Auto in its scope. For the microG switch on a phone where Android
   Auto didn't come preinstalled, tick System Framework too and reboot.
3. Open AA Mods. The first screen checks root, Vector and Android Auto, and can restart Android Auto for you.

This branch has no automatic update channel. Install local candidates manually. Read [signing, migration and rollback](docs/release.md) before replacing another installation.

## Building it

You'll need JDK 17 and the Android SDK.

```sh
git clone https://github.com/NastySpaghetti/aa-slop-mods.git
cd aa-slop-mods
./gradlew testDebugUnitTest assembleDebug assembleRelease
```

The installable development APK is in `app/build/outputs/apk/debug/`; the release APK in `app/build/outputs/apk/release/` is unsigned. Do not distribute a debug-signed APK as a production release.

## Maintenance documentation

The published history has undergone a [privacy cleanup](docs/privacy-cleanup.md). Existing clones should be replaced with a fresh clone so the retired history is not merged back.

See the [changelog](CHANGELOG.md), [implemented architecture](docs/architecture.md), [troubleshooting guide](docs/troubleshooting.md), [compatibility matrix](docs/compatibility.md), [acceptance audit](docs/acceptance-audit.md) and [local release policy](docs/release.md). Build and lab reproduction instructions are in [development](docs/development.md); source-specific observations are in [testing](docs/testing.md).

## Credits

- Fork maintenance and project direction: [NastySpaghetti](https://github.com/NastySpaghetti). Compatibility work is AI-driven with OpenAI Codex; original authorship remains credited below.

- Original AA Mods implementation and Kotlin/Vector architecture: [ImNoammm](https://github.com/ImNoammm/aa-mods). Existing preference behavior and lineage are retained in this compatibility continuation.
- Searchable flag management and installed-APK discovery inspiration: [HighwindBR and AA-Experiments contributors](https://github.com/HighwindBR/AA-Experiments), GPL-3.0-or-later. See the disclosure above for the scope of reuse.
- The car screen on the phone is ported from [Headunit Revived](https://github.com/andreknieriem/open-headunit),
  which builds on Michael Reid's headunit (AGPL-3.0).
- Icons are Google's [Material Symbols](https://github.com/google/material-design-icons) (Apache License 2.0).

## License

AGPL-3.0, because the car screen on the phone is built on Headunit Revived. See [LICENSE](LICENSE).
