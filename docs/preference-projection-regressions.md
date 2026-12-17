# Preference preservation and phone projection investigation

## Confirmed preference regression

Settings rows reused the same `toggle` view ID. Android saved one hierarchy value
for that ID and restored it into every row after activity recreation. The change
listeners then persisted those restored values over unrelated preferences.
Flag overrides use separate storage and restoration, explaining their survival.

Opening the phone screen forces landscape, so entering from portrait triggers
this path without the user rotating the device manually. On the previous
candidate, a mixed fixture lost seven enabled Boolean preferences on rotation
and on entering phone projection. Merely opening Settings preserved them.

Repeated rows now opt out of parent hierarchy restoration, including hierarchy
state produced by the previous APK. Their switches also disable state saving.
Preferences remain the authoritative source for their initial values.

`scripts/test_preference_preservation.py` requires an isolated rooted emulator,
backs up its preferences, installs a mixed fixture, compares every key and type,
and restores the original file and rotation policy in `finally`. Evidence must
be outside the checkout. Run it with `--adb`, `--serial`, `--prefs-file`, and a
new `--evidence-dir`; omit `--cases` to run all cases.

Observed results on the rooted Android test runtime with Android Auto
18.3.665004 release:

| Case | Previous candidate | Preference fix |
| --- | --- | --- |
| Initial Settings open | Pass | Pass |
| Portrait / landscape recreation | Fail: seven values changed | Pass |
| Phone-screen entry and return | Fail: seven values changed | Pass |
| Restart Android Auto button | Not separately assessed | Pass for preservation |
| Module process restart | Not separately assessed | Pass |
| Flag add, search, disable, cancel, rotation, process restart, remove | Not assessed with mixed settings | Pass |

The earlier acceptance tests did not compare mixed non-default preferences
across these transitions. Uniform values concealed the shared-ID restoration
problem. The new test closes that gap. Preservation checks do not establish
projection or restart success.

## Separate phone projection startup failure

The test runtime successfully executed the developer-server shutdown request
and received its acknowledgement. Android Auto subsequently rejected the
phone-screen TLS client certificate with `Trust anchor for certification path
not found`; the module then received EOF during TLS setup.

The previous activity labeled every pre-connection failure as a root-access
problem. That is inaccurate for this observed TLS failure. Startup errors now
retain the per-session stage: initial local link, TLS, or video startup. Initial
link guidance mentions module activation and authorization without claiming
either is the established cause; TLS errors no longer blame root access.
Root execution now probes the effective UID before running the command, drains
output, retains no command output, and bounds execution to fifteen seconds.
Distinct results cover an unavailable shell, unconfirmed authorization, a
nonzero command exit after confirmed root, and timeout. Phone-screen startup
publishes the relevant failure before closing its descriptor; missing teardown
acknowledgements have a separate message. Request generations still fence stale
callbacks. Restart Android Auto uses the same structured command result.

Four host subprocess tests exercise launch failure versus authorization,
authorized command failure versus success, output beyond pipe capacity, and a
hung command's deadline and termination. All sixty JVM tests pass on the
diagnostics checkpoint. These are command-runner tests, not simulations of a
particular root manager's authorization UI.

Android Auto 18.3 release has two TLS paths. The old mapping recognized `tup`
(the `tss`/`tur` path), but the observed `CAR.GAL.SECURITY.LITE` startup uses
`krd.d(Context, kre, String)` and its distinct `krb` key manager. The SSLContext
hook correctly ignored this unrecognized key manager. Adding the exact `krb`
mapping makes the existing pinned certificate wrapper execute on this path.
The earlier 17.6 and 18.2 alternate paths use their already mapped `rvx` and
`szm` classes; their key-manager lists remain unchanged.

The rooted test runtime subsequently negotiated TLS 1.2 with the bundled client
certificate and displayed the Android Auto launcher in the actual
`HeadUnitActivity`. A screenshot and runtime logs are retained privately. The
trust wrapper itself is unchanged: unrelated certificates still go through
Google's validation. A constructor-hook experiment did not address the missing
mapping and was discarded; no broader trust exemption is introduced.

DHU projection exercises a different certificate path and did not verify this
module's phone-screen TLS client. A passing DHU test alone is insufficient.

The preservation harness now explicitly brings Settings to the front with
`CLEAR_TOP` and verifies its restart control before asserting a return. Merely
starting the task can leave the phone-screen surface in front. Two intermediate
successful-projection runs preserved settings but failed that return assertion;
they do not count as complete return/restart test passes. The scripted return
tests activity teardown via Settings; it does not certify every head-unit Back
or rotary-controller interaction.

## Exact local handoff candidate

Version `0.3.0-dev2` (code 13), source `2cd7961`, module build
`d0d34175715458f2864a07c5c2a375d09c718dd98147c7ba8738feca759216db`
passes all sixty JVM tests in fourteen suites, debug/release assembly, release
vital lint and debug lint (31 warnings, no errors). All 42 existing source
evidence fixtures pass. [Sanitized provenance](0.3-dev2-provenance.json) records
the APK SHA-256, size and unchanged signing certificate.

The complete mixed-preference UI suite passes on these exact installed bytes:
initial open, both rotations, full flag editing/draft/persistence flow,
phone-screen entry, explicit return to Settings, Android Auto restart, and
process recreation. Test fixture preferences and rotation are restored.
The earliest original VM settings are subsequently restored byte for byte.

With that original VM fixture, the exact APK negotiates phone-screen TLS 1.2
and renders a Maps/media dashboard. An earlier loading capture is excluded as
complete-content evidence. DHU 2.1 separately negotiates protocol 1.7/TLS 1.2,
reports certificate verification OK and renders its 800x480 dashboard. This is
representative transport coverage, not a repeat of all historical rail and
optional-feature acceptance tests. The first DHU attempt raced the pending
phone-screen teardown; only the restart after observed teardown counts.

Two attempted disabled-service negative controls still received AA teardown
acknowledgements and therefore did not induce command failure; neither counts
as a negative integration pass. Their component override was restored. Root
failure differentiation is verified by host subprocess tests; root-manager
prompt behavior still needs physical-device negative coverage.
The preserved-setting failure path was exercised earlier with the preference
fix while the TLS rejection remained present.

A later valid negative control disables the module's bridge provider only in
the isolated emulator. Root commands and AA injection remain active; the
injected shutdown hook logs the failed acknowledgement delivery. The exact
dev2 APK then reaches its bounded `ACK` failure rather than a root failure.
All mixed preference values/types remain intact through failure and return.
The captured screen falls during the orientation transition and does not
visually certify the toast's wording; the observed failure stage and activity's
resource mapping establish its reporting path.

With the same bridge control, returning to Settings before the deadline
destroys the pending phone-screen activity. After waiting beyond the ACK
deadline, no late startup failure is emitted, and every fixture value remains
unchanged. Both tests restore the bridge's original default state, original
preference bytes and rotation policy. Use `--cases phone --phone-control
missing-ack` and `--cases phone --phone-control cancel-startup` with separate
private evidence directories to repeat these cases on each supported build.
After both controls, the installed APK is independently re-hashed against the
candidate, the bridge default state and original preferences are checked, and
a fresh attempt negotiates TLS 1.2 and renders the Maps/media dashboard again.
The negative controls introduce no production changes or replacement APK.

Runtime coverage on retained 17.6 and 18.2 profiles has not been repeated for
this candidate. Their mappings and certificate match criteria are preserved.
The local candidate is a signed debug build for testing; unsigned release
assembly is a separate build check. No new public binary release is authorized.

The reported physical phone has not been backed up or examined for this
incident. Its exact connection failure and recovery of previously lost settings
remain unverified. Raw logs and preference backups are retained privately,
outside Git; no personal preference values or device identifiers belong here.
