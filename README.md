<p align="center">
  <img src=".github/icon.svg" width="112" alt="AA Mods">
</p>

<h1 align="center">AA Slop Mods</h1>
<p align="center">An AI-driven compatibility fork of AA Mods, built on Kotlin and Vector.</p>

<p align="center">
  <a href="https://github.com/NastySpaghetti/aa-slop-mods/actions/workflows/build.yml"><img alt="Build and unit checks" src="https://github.com/NastySpaghetti/aa-slop-mods/actions/workflows/build.yml/badge.svg"></a>
  <a href="LICENSE"><img alt="AGPL-3.0" src="https://img.shields.io/badge/license-AGPL--3.0-lightgrey"></a>
</p>

AA Slop Mods adds configurable features to Android Auto on your phone and car screen. This experimental fork continues [ImNoammm's AA Mods](https://github.com/ImNoammm/aa-mods), maintained by [NastySpaghetti](https://github.com/NastySpaghetti) with OpenAI Codex under human direction.

**[Download 0.3.0-dev3 prerelease](https://github.com/NastySpaghetti/aa-slop-mods/releases/tag/v0.3.0-dev3)** · [Release notes](docs/releases/0.3.0-dev3.md) · [Compatibility](#compatibility) · [Setup](#setup) · [Documentation](#documentation)

## What's new in 0.3.0-dev3

- **Searchable flag manager:** discover installed flag names, filter by namespace or saved entries, and add or edit typed overrides. Advanced raw editing remains available.
- **Preferences survive recreation:** fixes settings being reset by rotation or phone-screen entry.
- **Generic phone-screen TLS recognition:** identifies the verified certificate chain through standard interfaces, removing the version-specific TLS class-name lists.
- **Clearer startup diagnostics:** distinguishes root authorization, command failure, timeout and missing acknowledgement.
- **Android Auto 18.3 release support:** retains the newer native Entertainment and Phone Apps tabs alongside the inherited module controls.

This is the exact tested development APK, version code **14**, using the existing signing identity. It is debug-signed and intended for prerelease testing. The [release assets](https://github.com/NastySpaghetti/aa-slop-mods/releases/tag/v0.3.0-dev3) include checksums and provenance. The older [0.2-rc9](https://github.com/NastySpaghetti/aa-slop-mods/releases/tag/v0.2-rc9) targets a different 18.3 daily beta and does not include the flag manager.

## Compatibility

These profiles target exact ARM64 Android Auto artifacts on **Android 12L or newer**. A matching version label alone is insufficient; unsupported APK hashes are rejected.

| Android Auto | Dev3 regression checks |
| --- | --- |
| 17.6.663454 | Preferences/lifecycle, failure and cancellation, phone projection with touch, separate DHU: passed |
| 18.2.664624 release | Same checks passed, including a complete uninterrupted repeat; an earlier VM hang remains unexplained |
| 18.3.665004 release | Preferences/lifecycle, failure and cancellation, phone projection with touch, separate DHU: passed |

**18.3.165004 daily beta is not supported by dev3.** It differs from the release build and is no longer a maintained target in this candidate.

The owner reported successful testing on 17 December 2026. Scenario-level physical coverage and the installed APK digest were not independently captured. These representative checks do not certify every optional feature, audio/USB setup or long-duration session. See the [before/after regression matrix](docs/cross-version-regressions.md) and [exact candidate provenance](docs/0.3-dev3-provenance.json).

## Setup

You need root access, Vector and an exact supported Android Auto build.

1. Back up your current settings and download the [dev3 APK](https://github.com/NastySpaghetti/aa-slop-mods/releases/tag/v0.3.0-dev3). Check its SHA-256 against the release's `SHA256SUMS.txt`.
2. Install the APK. In Vector, enable AA Mods and select Android Auto in its scope.
3. Open AA Mods and complete its root, Vector and Android Auto checks. Grant root access in your root manager when prompted.
4. Restart Android Auto after changing settings. Reboot after changing module scope if required by Vector.

For the microG option when Android Auto was not preinstalled, select System Framework in scope too and reboot. Read [signing, migration and rollback](docs/release.md) before replacing another installation. Updates are installed manually; there is no automatic update channel. Previously lost settings are not automatically reconstructed.

## Features

Settings remain configurable. The native Entertainment and Phone Apps tabs are retained.

| Area | Available controls |
| --- | --- |
| Apps and navigation | Open phone apps in Android Auto; launcher-first startup; recents, app switching and closing; sideloaded car apps |
| Interface | Optional legacy open-apps layout, native dashboard with recents, Always parked and restriction controls |
| Phone projection | Show the Android Auto car screen on the phone itself |
| Performance | Lower frame-rate mode and resolution cap |
| Privacy and notifications | Telemetry controls, notification muting while retaining calls/media/navigation, optional News and Weather hiding |
| Google services | Optional operation without selected Google apps; microG integration |
| Experiments | Searchable flag overrides, custom names, typed values, Advanced raw editor and the UX Prototype web tile |

Feature availability is broader than the representative regression coverage above. Consult the [feature compatibility outcomes](docs/compatibility.md) for individual results and limits.

### Using flag overrides

Open **Flag overrides → Flags**. Search for a name, filter by namespace or saved entries, and select a result to edit. Use **Add flag** for a custom name. Choose the value type and select **Save**; **Cancel** discards the draft. Disable keeps a saved value, while Remove deletes its record. Restart Android Auto to apply changes.

Discovered names are candidates: the app cannot determine their expected types, defaults or effects. The chosen value format is validated, but a discovered flag is not guaranteed to work. See the [flag manager guide](docs/flag-manager.md).

## Documentation

| Topic | Guide |
| --- | --- |
| Current prerelease | [Release notes](docs/releases/0.3.0-dev3.md), [provenance](docs/0.3-dev3-provenance.json) |
| Regression evidence | [Cross-version matrix](docs/cross-version-regressions.md), [generic TLS design](docs/decisions/generic-phone-screen-tls.md) |
| Usage and support | [Flag manager](docs/flag-manager.md), [troubleshooting](docs/troubleshooting.md), [migration and rollback](docs/release.md) |
| Development | [Build and lab setup](docs/development.md), [architecture](docs/architecture.md), [repeatable tests](docs/testing.md) |
| Historical results | [Changelog](CHANGELOG.md), [rc9 release assessment](docs/release-assessment.md), [acceptance audit](docs/acceptance-audit.md) |

The repository underwent a [privacy cleanup](docs/privacy-cleanup.md). Replace clones containing the retired history with a fresh clone so it is not merged back.

### Build from source

Use JDK 17 and the Android SDK; see [development instructions](docs/development.md) for the full setup.

```sh
git clone https://github.com/NastySpaghetti/aa-slop-mods.git
cd aa-slop-mods
./gradlew testDebugUnitTest assembleDebug assembleRelease
```

The installable development APK is under `app/build/outputs/apk/debug/`. Release assembly under `app/build/outputs/apk/release/` is unsigned. A fresh build is a separate artifact from the frozen tested prerelease APK.

## Credits and license

- **Original AA Mods:** [ImNoammm](https://github.com/ImNoammm/aa-mods), including the Kotlin/Vector architecture and original feature implementation. This fork continues baseline `9c8eceb`. [Support the original author](https://www.buymeacoffee.com/Noamm).
- **Fork direction and maintenance:** [NastySpaghetti](https://github.com/NastySpaghetti). Compatibility implementation, analysis, tests and documentation are AI-driven with OpenAI Codex under human direction.
- **Flag-management and local-discovery inspiration:** [HighwindBR and AA-Experiments contributors](https://github.com/HighwindBR/AA-Experiments), GPL-3.0-or-later. The panel and bounded DEX name scanner are independently implemented for this project's Kotlin/Vector architecture; no AA-Experiments source was copied.
- **Phone head unit:** ported from [Headunit Revived](https://github.com/andreknieriem/open-headunit), building on Michael Reid's headunit, under AGPL-3.0.
- **Icons:** Google's [Material Symbols](https://github.com/google/material-design-icons), Apache License 2.0.

This project is licensed under **AGPL-3.0**. See [LICENSE](LICENSE).
