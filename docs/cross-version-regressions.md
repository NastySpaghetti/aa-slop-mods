# Cross-version regression validation

The active scope is [the cross-version goal](plans/cross-version-regression-goal.md).
The original incident and exact dev2 evidence remain in
[the regression record](preference-projection-regressions.md).

## Exact artifacts

| Artifact | Version / SHA-256 |
| --- | --- |
| Previous module candidate | 0.3.0-dev / `97eb7af133d81d53a841e2caa3ab0e6fea204b9089d3be3248f4defc02261f27` |
| AA 17.6.663454 base | `fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc` |
| AA 18.2.664624 base | `978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934` |
| AA 18.3.665004 release base | `9f05c25427842b0aed6527fd5059a87e44e7dff07b25e0fe642d21e37f631b3a` |

Base hashes were checked before the new trials. The isolated runtime's module
preferences and AA data were privately backed up before switching versions.
Original app data is retained during package updates/downgrades. All results
below concern a rooted test runtime, not a personal phone certification.

## Previous-candidate observations

| Android Auto | Preference restoration defect | Phone-screen TLS failure |
| --- | --- | --- |
| 17.6.663454 | Reproduced: rotation changed the same seven enabled Boolean keys to false; flag override retained | The 18.3 certificate-mapping failure is absent in the observed trial: pin wrapper executed, dashboard rendered and Maps zoom responded to touch |
| 18.2.664624 | Reproduced: rotation changed the same seven enabled keys to false; flag override retained | The 18.3 certificate-mapping rejection is absent in the observed trial: previous module build confirmed, client pin configured and settled Maps/media dashboard rendered |
| 18.3.665004 release | Reproduced again with the previous candidate: rotation changed the same seven enabled keys to false; original fixture and rotation policy restored | Reproduced again with the previous injected build verified: lite service TLS startup rejected the client certificate with an untrusted-chain error |

On 17.6, a fresh portrait baseline followed by phone-screen entry/return
preserved the mixed fixture in one trial, even though explicit rotation
reproduced the defect. Do not equate every phone entry with an identical
background activity recreation sequence. A separate reused-task setup also
lost values before the intended action; that does not count as a clean
phone-entry reproduction.

On 18.2, a separate old-candidate setup lost the same seven values during the
initial Settings launch/recreation, before the intended phone action. It is
retained as restoration-defect evidence, not counted as an isolated phone-entry
trial. Direct phone-screen startup was checked separately with the old module
build ID verified. Its early loading capture is excluded as complete-content
evidence; the subsequent settled dashboard is retained.

The harness now settles portrait while the app is stopped and uses a fresh
task for the initial baseline only. Later lifecycle/process transitions retain
real restoration behavior. It verifies portrait before counting entry. Earlier
unqualified orientation trials are not used to establish absence of a defect.
An initial unsupported CLI flag attempt restored the fixture and is excluded.

## Fixed-candidate gate

The new candidate uses [generic certificate-identity recognition](decisions/generic-phone-screen-tls.md)
rather than an expanding list of obfuscated TLS manager classes. No dev2 result
is silently reassigned to dev3.

Exact dev3 candidate: version code 14, production source checkpoint `602a167`,
module build `6ec34812da782f0ac2fff462bf515b993fabe3358bb501e63da566ae5295d3ba`,
APK SHA-256 `b07f41746bf24c5c42e3d494399e81873ddd924a873c8ce08d37d63b8c461a0d`.
It passes 67 JVM tests in 15 suites, debug/release assembly, release vital lint
and debug lint. The 42 existing evidence-verifier fixtures also pass. The
signing certificate is unchanged from dev2.

| Android Auto | Mixed preference lifecycle / flags | Failure / cancellation / recovery | Actual phone projection | Separate DHU |
| --- | --- | --- | --- | --- |
| 17.6.663454 | Pass: both rotations, full flag workflow, phone entry/return, restart, process recreation; original XML restored | Pass: bridge-disabled missing ACK, cancellation beyond deadline without late error, restored bridge and successful subsequent projection | Generic identity match logged; settled Maps/media dashboard; map zoom responds to explicit default-display touch | Pass after observed listener readiness: protocol 1.7, TLS 1.2, verification OK, rendered 800x480 dashboard |
| 18.2.664624 | Pass on a subsequent complete uninterrupted sequence: both rotations, full flag workflow, phone entry/return, restart and process recreation; original XML restored | Pass after recovery: missing ACK, cancellation beyond deadline, restored bridge and subsequent projection | Generic identity match logged; settled Maps/media dashboard; explicit default-display touch changes map zoom | Pass after observed listener readiness: protocol 1.7, TLS 1.2, verification OK, rendered 800x480 dashboard |
| 18.3.665004 release | Pass: both rotations, full flag workflow, phone entry/return, restart and process recreation; original XML restored | Pass: missing ACK, cancellation beyond deadline without late error, restored bridge and subsequent projection | Generic identity match and exact injected build verified; settled Maps/media dashboard; explicit default-display touch changes map zoom | Pass after observed listener readiness: protocol 1.7, TLS 1.2, verification OK, rendered 800x480 dashboard |

The first 17.6 DHU attempt reached neither protocol negotiation nor an accepted
backend socket. Runtime stacks showed idle main loops and no recognizer frame;
that observation alone is not proof of cause. After verifying an active
developer listener and no established client, a new DHU client negotiated and
rendered successfully without changing AA or the module. The failed attempt
remains excluded; unguarded cold-start readiness is not certified by the retry.

Raw settings, logs, stacks and screenshots remain private. Module preferences
are checked byte for byte against the pre-switch backup after the accepted
phone/DHU trials. Physical-phone behavior and all optional feature combinations
are not certified by these representative runs.

## 18.2 runtime interruption and fixture recovery

The first dev3 18.2 run passed rotation and flag-editing checks, then timed out
reading preferences during phone-screen startup. Logcat collection timed out
too. Subsequent guest shell, raw exec and emulator-console probes did not
respond despite a live emulator process and cached ADB transport status. Its
graceful shutdown request did not respond; the specifically identified test VM
was stopped and restarted with the same data and host GPU configuration. No
data wipe occurred. The underlying hang's cause is not established, and this
interrupted run is not accepted as a complete projection pass.

The retained on-disk fixture after reboot matched every expected preference
value/type. The pre-trial original was manually restored and verified byte for
byte. The failed trial had not durably recorded its rotation policy; recovery
explicitly established a portrait test baseline rather than inventing a saved
policy. The harness now records that policy before modifying the fixture.

This also exposed a harness cleanup defect: failed auxiliary log collection
could bypass restoration. Cleanup now independently attempts both app stops,
bridge restoration, preference restoration when both apps are confirmed stopped,
and rotation restoration. A private cleanup report states what actually
succeeded. Capture failure remains a failed evidence run even when restoration
succeeds. It never silently claims a successful restore when the runtime is
unavailable. The new live cleanup-failure probe injects a logcat timeout while
using the real app process-recreation case; original preferences and policy are
restored and the observation failure is reported. The post-recovery phone,
restart and process cases pass, but do not erase the earlier hang.

A subsequent complete 18.2 sequence on the same frozen dev3 APK passed all
rotation, flags, phone entry/return, restart and process-recreation checks
without interruption. Its cleanup report contains no capture or restoration
failures, and original preferences match the pre-switch backup byte for byte.
This establishes one complete passing repetition; it does not identify the
earlier hang or establish long-duration reliability. No production change or
VM restart was made between the accepted 18.3 run and this 18.2 repeat.

## Owner test report — 17 December 2026

After receiving the dev3 candidate, the owner reported that testing looked good
and requested the GitHub update. This is a successful user-reported test, in
addition to the controlled runtime results above. The report does not enumerate
the scenarios exercised or independently establish the installed APK digest,
so it is not assigned the full automated matrix's coverage. No personal device
identifiers, settings or raw diagnostics are published.

The private phone backup and evidence-backed recovery assessment have not been
performed by the agent. Installation by the agent and an instrumented physical
validation remain unverified; the successful user report is retained without
claiming those separate steps occurred. The subsequent prerelease publication was separately authorized on the same
date; see the [release notes](releases/0.3.0-dev3.md).
