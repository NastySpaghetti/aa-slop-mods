# Searchable flag manager

This development feature is inspired by [HighwindBR/AA-Experiments](https://github.com/HighwindBR/AA-Experiments), licensed GPL-3.0-or-later. Its searchable management and local discovery approach informed this AI-driven implementation. The panel, editing model and bounded DEX reader here are independently written; no upstream source was copied. The project retains its existing AGPL license and ImNoammm credits.

## Use

Open **Flag overrides → Flags**. Search by candidate name or saved value, optionally select a namespace, and tap a result to enter an override. **Add flag** accepts a custom name even when scanning is unavailable. Select an input format to validate text, a strict Boolean, a signed 64-bit integer or a finite decimal. This selection validates user input; it does not discover the flag's actual runtime type.

Save explicitly, then restart Android Auto. Saved values can be edited, disabled while retaining their value, enabled again or removed. Cancel does not write. The **Advanced** editor preserves the existing raw `name=value` format and comments. Other module presets may independently override the same flag; disabling a custom override does not disable a preset or reset Google's configuration.

Discovered names are candidates only. A matching string in the installed APK proves neither that the name is a usable flag nor that the current hooks observe it. The scanner deliberately does not guess defaults, scalar types or feature descriptions. Unknown Android Auto builds remain rejected by the compatibility boundary regardless of catalogue results.

## Architecture and compatibility

- `FlagOverrides` parses existing records with trimmed keys/values, first-equals splitting and last-active-record precedence. Editing one name removes its duplicate records while preserving unrelated comments and malformed legacy lines.
- Disabled entries use `# @aa-mods-disabled name=value`. This is a comment to the unchanged hook parser. Active duplicates always take precedence over disabled comments in the panel, matching hook behavior.
- `FlagCatalog` reads standard DEX 035–040 string tables and extracts bounded ASCII `Namespace__name` candidates. Unknown formats, malformed header/table offsets and invalid length prefixes fail safely. It does not execute or decompile the target.
- `InstalledFlagCatalog` scans installed base/split APKs on a cancellable background executor. Limits are 32 DEX entries, 64 MiB per DEX, 192 MiB total and 50,000 unique candidates. A private atomic names-only cache is keyed by package version/update identity and APK file metadata. Identity is checked again after scanning. Refresh bypasses the cache.
- `FlagPanel` debounces queries by 150 ms, filters on a separate cancellable executor and uses a diffed recycled list. Generation guards reject stale scan/filter callbacks. Dismissing releases workers; the panel does no network requests and requires no new permissions.
- `FlagEditor` keeps explicit draft fields across activity recreation. Search, namespace and saved-only selection are also restored. Editors use a scrollable body to keep actions reachable with the keyboard.
- Existing `Prefs.FLAGS`, built-in preset precedence, exact-artifact selection and hook conversion behavior remain unchanged. No hooking API or exported component is added.

## Local verification

The initial debug build passed 53 JVM tests, including seven new parser/scanner tests. A rooted API 36 VM running the exact supported 18.2 artifact discovered 1,150 candidates and rendered the panel. The ADB smoke test passed add/search, disable with value retention, process-restart persistence, Cancel without writes, re-enable and removal. Further UI refinements and the release migration are still under validation; these initial results are not final candidate acceptance.

Run JVM tests with the existing build wrapper. For an isolated English-language runtime with the development APK installed and onboarding completed:

```sh
python scripts/test_flag_panel.py --adb <adb-executable> --serial <test-runtime>
```

The script uses a unique temporary override and removes it. It does not change other preferences. Raw UI captures, installed APKs, logs and lab-specific paths stay outside Git. Final validation must additionally cover namespace selection, malformed input, refresh/cache invalidation, draft restoration, compact/landscape screens, keyboard behavior and affected 18.3 Vector/DHU flows.
