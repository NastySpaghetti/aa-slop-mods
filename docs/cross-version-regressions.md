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
| 18.2.664624 | Pending reproduction | Pending reproduction |
| 18.3.665004 release | Reproduced in the original incident trials | Reproduced: the lite TLS manager was not recognized; peer rejected the module client certificate |

On 17.6, a fresh portrait baseline followed by phone-screen entry/return
preserved the mixed fixture in one trial, even though explicit rotation
reproduced the defect. Do not equate every phone entry with an identical
background activity recreation sequence. A separate reused-task setup also
lost values before the intended action; that does not count as a clean
phone-entry reproduction.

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
| 18.2.664624 | Pending | Pending | Pending | Pending |
| 18.3.665004 release | Pending on dev3 | Pending on dev3 | Pending on dev3 | Pending on dev3 |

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
