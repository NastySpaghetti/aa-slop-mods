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

The activity currently labels every pre-connection failure as a root-access
problem. That is inaccurate for this observed TLS failure. Root authorization,
command execution, shutdown acknowledgement, bridge transport and TLS require
separate diagnosis. The existing certificate hook and accurate error reporting
remain under investigation. Certificate acceptance must stay pinned to the
bundled phone-screen certificate and retain Google's validation for other peers.

DHU projection exercises a different certificate path and did not verify this
module's phone-screen TLS client. A passing DHU test alone is insufficient.

The reported physical phone has not been backed up or examined for this
incident. Its exact connection failure and recovery of previously lost settings
remain unverified. Raw logs and preference backups are retained privately,
outside Git; no personal preference values or device identifiers belong here.
