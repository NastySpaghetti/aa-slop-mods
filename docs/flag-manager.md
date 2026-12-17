# Searchable flag manager

This development feature is inspired by [HighwindBR/AA-Experiments](https://github.com/HighwindBR/AA-Experiments), licensed GPL-3.0-or-later. Its searchable management and local discovery approach informed this AI-driven implementation. The panel, editing model and bounded DEX reader here are independently written; no upstream source was copied. The project retains its existing AGPL license and ImNoammm credits.

The reference checkout consulted was commit [`33dc136907633523f66de0df9d1096db1eb7d853`](https://github.com/HighwindBR/AA-Experiments/tree/33dc136907633523f66de0df9d1096db1eb7d853).

## Use

Open **Flag overrides → Flags**. Search by candidate name or saved value, optionally select a namespace, and tap a result to enter an override. **Add flag** accepts a custom name even when scanning is unavailable. Select an input format to validate text, a strict Boolean, a signed 64-bit integer or a finite decimal. Boolean input uses a dedicated true/false picker and requires a selection before Save. This selection validates user input; it does not discover the flag's actual runtime type.

Save explicitly, then restart Android Auto. Saved values can be edited, disabled while retaining their value, enabled again or removed. Cancel does not write. The **Advanced** editor preserves the existing raw `name=value` format and comments. Other module presets may independently override the same flag; disabling a custom override does not disable a preset or reset Google's configuration.

Discovered names are candidates only. A matching string in the installed APK proves neither that the name is a usable flag nor that the current hooks observe it. The scanner deliberately does not guess defaults, scalar types or feature descriptions. Unknown Android Auto builds remain rejected by the compatibility boundary regardless of catalogue results.

## Architecture and compatibility

- `FlagOverrides` parses existing records with trimmed keys/values, first-equals splitting and last-active-record precedence. Editing one name removes its duplicate records while preserving unrelated comments and malformed legacy lines.
- Disabled entries use `# @aa-mods-disabled name=value`. This is a comment to the unchanged hook parser. Active duplicates always take precedence over disabled comments in the panel, matching hook behavior.
- `FlagCatalog` reads standard DEX 035–040 string tables and extracts bounded ASCII `Namespace__name` candidates. Unknown formats, malformed header/table offsets and invalid length prefixes fail safely. It does not execute or decompile the target.
- `InstalledFlagCatalog` scans installed base/split APKs on a cancellable background executor. Limits are 32 DEX entries, 64 MiB per DEX, 192 MiB total and 50,000 unique candidates. A private atomic names-only cache is keyed by package version/update identity and APK file metadata. Identity is checked again after scanning. Refresh bypasses the cache.
- `FlagPanel` debounces queries by 150 ms, filters on a separate cancellable executor and uses a diffed recycled list. Generation guards reject stale scan/filter callbacks. Dismissing releases workers; the panel does no network requests and requires no new permissions.
- `FlagEditor` keeps explicit draft fields across activity recreation. Search, namespace and saved-only selection are also restored. Editors use a bounded scrollable body and compact dialog margins to keep actions reachable. On very short landscape screens the keyboard may use Android's native full-screen text editor; returning preserves the draft and exposes Save/Cancel. The panel hides secondary controls while the keyboard occupies a short screen and pads only the remaining keyboard overlap.
- Existing `Prefs.FLAGS`, built-in preset precedence, exact-artifact selection and hook conversion behavior remain unchanged. No hooking API or exported component is added.

## Local verification

The initial debug build passed 53 JVM tests, including seven new parser/scanner tests; the expanded suite passes **55 tests**, including nine new cases. A rooted API 36 VM running the exact supported 18.2 artifact discovered 1,150 candidates and rendered the panel. The ADB smoke test passed add/search, namespace filtering, disable with value retention, process-restart persistence, Cancel without writes, re-enable and removal. The compact 360 × 640 dp runtime also passed explicit observed landscape/portrait draft restoration. Portrait search and editor keyboard captures were inspected for visible results/actions; an actual landscape capture showed the native full-screen editable draft. The final compact-screen regression passed add/search, namespace filtering, observed rotation, disable/re-enable, process-restart persistence, Cancel without writes and removal on the hardened debug build. Release migration and affected projection flows remain under validation; these UI results are not final candidate acceptance.

Run JVM tests with the existing build wrapper. For an isolated English-language runtime with the development APK installed and onboarding completed:

```sh
python scripts/test_flag_panel.py --adb <adb-executable> --serial <test-runtime>
```

The script uses a unique temporary override and removes it. It does not change other preferences. Add `--rotate` to check observed landscape/portrait orientation and draft restoration; the original rotation policy is restored. Raw UI captures, installed APKs, logs and lab-specific paths stay outside Git. Final validation must additionally cover malformed input, refresh/cache invalidation, compact/landscape screens, keyboard behavior and affected 18.3 Vector/DHU flows.

Full debug lint is a separate check from the passing unit-test/build results: the earlier run exposed inherited API/private-API errors in `Entry.kt`. The new catalogue API-level error was corrected with `PackageInfoCompat`; no lint baseline was added to conceal the existing findings.


A subsequent full-size release-runtime repetition exposed intermittent Boolean draft loss on rotation after earlier compact passes. The editor now stores the Boolean choice explicitly and disables competing automatic hierarchy restoration for manually restored draft controls. The smoke harness additionally requires a selected Boolean and enabled Save before rotating, and provides `--draft-only --rotate` for isolated repetition. The focused full-size release-runtime draft test passed after the restoration change. A separate fast-cache completion race was then corrected: results are accepted after view creation even before Dialog.show(), preventing a discarded callback and permanently spinning progress. The focused test now also requires settled catalogue results after rotation; the follow-up build passed this additional check, Boolean draft restoration in both observed orientations, and cancellation without saving. The release scanner produced 1,092 candidate names after the package update. Full mutation/keyboard regression on the final candidate remains separate.


The release-side full mutation flow subsequently passed on build `43d58e69ddcb241c1fc712df354cb721b1bcd49b394a2e34d01178bd6970f52a`: observed rotation, namespace filtering, add/search, disable with value retention, process-restart persistence, Cancel, re-enable and removal. Later lint cleanup preserves this UI code; final-candidate checks remain separately identified.

The five inherited full-debug-lint errors were addressed after that run: API 26/27 use the legacy certificate API, while the modern branch retains SigningInfo. Narrow `SuppressLint` annotations explain intentional checked Xposed framework reflection and the signature-permission-restricted pre-33 receiver branch. Debug/release assembly, 56 JVM tests, release vital lint and full debug lint then passed, with warnings retained and no lint baseline.

The inline-error editor build passed the expanded UI validation mode: malformed names, unset Boolean values, signed-64-bit integer overflow and non-finite decimal input were rejected without saving. The earlier floating error popup was replaced because it covered the next control and was not consistently exposed through the UI hierarchy. Inline errors clear when the corresponding field is edited.


## Gate for each newly supported artifact

Before adding an artifact to the maintained compatibility set, repeat discovery and the ADB edit/rotation flow on an isolated installed runtime, the `--validation-only` and `--raw-only` modes, and portrait search/editor plus observed-landscape keyboard captures. Inspect the images in addition to numeric bounds. Record the exact APK, module build ID and results in that artifact's validation record. UI automation requires an English isolated fixture; raw mode refuses a nonempty raw fixture, and routine temporary entries are removed. A saved real-flag probe must be removed after the affected hook/restart check. Run the separate projection/rail/controller/glyph/reconnect gates for the changed mapping. CI runs parser/scanner/compatibility tests and both lint checks; it does not claim emulator UI or DHU coverage without those local observations.
