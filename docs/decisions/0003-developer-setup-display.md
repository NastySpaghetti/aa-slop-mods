# Developer setup display anchoring

Status: implemented in frozen rc6 and retained in rc7 and the rc8 follow-up. Exact source-specific placement/rendering results are in [candidate validation](../candidate-validation.md) and [rc7 runtime validation](../rc7-runtime-validation.md). The original investigation below predates those freezes; it is outside immutable rc5. Later native initialization and VM startup failures remain separate open issues.

## Observed failure

Exact rc5 on stable 18.2 with native layout and stock Play Services renders Maps/media, retains native shortcuts and Recents, passes horizontal geometry/controller/glyph checks, and returns to dashboard/launcher without Back. An immediate 1080p reconnect then stalls before protocol negotiation with the same projection PID 8167. Display release is observed at 19:56:36.461 local and the guard reports ready at .492, but Window Manager launches a new START_DUPLEX FirstActivityImpl task on removed display 24 at .625. The prior 1×1 CarVirtualDeviceActivityVD used display 24. Projection waits in sdg.f (IConnectionController transaction 11), and car Binder waits in sdh.f on jkc.q while jkc.r remains unset; car main is idle. Requested SIGQUIT traces are diagnostics, not new spontaneous ANRs.

This demonstrates that DisplayManager removal alone is not a Window Manager launch-readiness barrier. The scenario exposes the race; it does not prove that native layout or stock GMS is its sole cause.

## Narrow decision

Retain the bounded display-release guard and specify Display.DEFAULT_DISPLAY for the exact native developer setup trampoline. Match action com.google.android.gms.carsetup.START_DUPLEX, package com.google.android.projection.gearhead, class com.google.android.apps.auto.carservice.gmscorecompat.FirstActivityImpl, connection_type 3 and presence of connection_fd. Identity is checked before extras are read. Other actions/components and non-3 connection types are excluded by policy tests.

The existing exact-profile phone-screen group preflights ContextImpl.startActivity(Intent, Bundle) and hidden ActivityOptions.fromBundle(Bundle), including return/static/concrete shape, before atomic installation. Decode any existing options and change only launch display; retain native intent contents and other options. Native phone-app display management is not hooked. This is a focused developer setup choice, not a global activity-routing policy. Actual native Phone Apps coexistence must still be repeated at runtime.

## Artifact evidence

The three reviewed controllers share this intent/extras path: legacy rad.f(ral,int,boolean,boolean), stable sdh.f(sdp,int,boolean,boolean), beta sqt.f(srb,int,boolean,boolean). Component factories iuf.c → imy case 4, jsq.c → jku case 4 and kdn.c → kdm case 3 select AA FirstActivityImpl on SDK >=30; all accepted artifacts require SDK >=32. Existing developer forwarding supplies connection type 3. Cached exact-artifact JADX source is the documented fallback; the current REA Android operation still reports missing REA_JADX_MCP_JAR.

## Verification boundaries

The first compile fails because fromBundle is hidden from SDK stubs; the corrected implementation explicitly preflights and invokes it reflectively. Debug build and all 37 JVM tests pass. Three added policy tests cover the exact request, nondeveloper types/missing descriptor and other/incomplete targets. Ten source-only display-evidence fixtures pass, including requested display 0 with actual placement 24. CI runs these fixtures; actionlint passes. Hosted CI has not run.

Debug setup-display-test records source/profile, requested old/new display and timestamp. scripts/Test-DeveloperSetupLaunch.ps1 requires a fresh exact-source probe plus independent Window Manager OPEN TaskInfo placement on display 0 within ten seconds, using epoch logcat. Requested options alone cannot pass. Run in a single controlled connection scenario; protocol/TLS, actual rendering, rail/input and native-feature checks are separate requirements. Repeat on all supported artifacts before freezing a replacement candidate.

Stable trial result: guest hash matches c3066de6..., and the native-layout/stock-routing scenario now completes two immediate orientation reconnects with PID 10836, protocol/TLS and independently observed display-0 placement. Both rail orientations, visible activation, glyph checks and Phone Apps → Clock on virtual display 51 pass. Other exact profiles and clean replacement-candidate acceptance remain pending; this does not repair or certify cold startup.
Additional trial observations: beta and legacy also pass initial plus immediate orientation reconnect with independent default-display placement and unchanged projection PID. Legacy H/V full rail checks and beta V settled ring/glyph/activation pass; beta H and final replacement-byte acceptance remain pending. See testing.md and candidate-validation.md for exact boundaries.
Beta trial now also passes horizontal rail/ring/glyph/activation after a second immediate orientation reconnect. Clock remains on a virtual display and representative restricted-sensor touch gameplay responds. These complete the trial slice, not replacement-byte acceptance.
