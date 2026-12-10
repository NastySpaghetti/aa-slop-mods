# Developer start dispatch after interrupted setup

Status: development trial after frozen rc6. No replacement candidate accepted yet.

## Reproduced failure

Exact rc6 stable18.2 boot27 renders successfully. After normal DHU quit, forwarding returns with activeForwarders0 and PID1734 retained. A controlled empty host TCP client connects through the existing ADB forward at 2026-12-10T21:24:00.619Z and closes at .647Z. Native setup records PROTOCOL_IO_ERROR/READER_CLOSE and tears down, but forwarding stays active. A subsequent interactive DHU connects only at TCP level, with no protocol/TLS/video. The requested SIGQUIT traces09/10 are induced diagnostics: projection1734 waits in sdg.f Binder transact, car2551 waits in sdh.f on its owner's connection monitor. This reproduces the boot26 interrupted-client failure independently from its non-PTY harness mistake.

## Native contract and narrow trial

All three analyzed exact artifacts implement the same contract: rad.f(ral,int,boolean,boolean), sdh.f(sdp,int,boolean,boolean), sqt.f(srb,int,boolean,boolean). Each starts the native setup activity and, only off the main thread, waits until the connection tag is assigned. A setup abort before assignment leaves the tag unset, so the loop continues waiting. The native main-thread branch starts setup asynchronously and returns without that handshake wait.

The trial posts only developer type3 calls with a nonnull descriptor to AA's main handler, invoking the original exact method there. Calls already on main run normally. Other connection types, including USB, are unchanged. The caller waits for the posted native command to complete, not for the projection handshake. The original developer service still owns its socket pumps, joins them and invokes native stop. No private connection tag, monitor or synthetic connected state is written; no native error is swallowed. Existing default-display anchoring, teardown acknowledgement, trust pinning and display-release guard remain.

Preflight resolves the exact method including descriptor interface, int/two Boolean parameters and concrete void return before grouped registration. A stopped main looper rejects the post. Native exceptions are propagated with their original cause. Interrupted waiting callers continue waiting for that already-posted command and restore their interrupt flag; no duplicate command or hidden abandoned start is created. This does not impose a new handshake timeout or certify every possible main-loop stall.

## Required validation

Focused JVM checks cover executor thread/result, original exception propagation, post rejection and interrupted wait without duplicate/abandoned command. Runtime must prove normal handshake/render, empty-client cleanup and next real connection without restarting AA, normal reconnect/handoff and preserved virtual Phone Apps on all three exact profiles. Keep build ID/APK hash separate from frozen rc6 despite the development version label. Do not freeze or claim this trial fixes startup before those checks pass. No production modification to GPS, restriction controls or USB routing is part of this decision.

First trial result: source7cafed9, buildae631f27..., APK3a7da039... passes41 JVM tests/debug assembly. On exact stable18.2, a controlled empty client now returns forwarding in91ms; next actual DHU negotiates and renders without restarting projectionPID6861. Normal480p and later1080p connections pass independent setup-display gates; touchRecents and verticalgeometry/glyphs pass. Remaining profiles, full regression/handoff and replacement freeze are still open. Earlier rc6 framework hooks remain in this boot; no universal startup fix is inferred.

Cross-profile follow-up: legacy and beta also return empty-client forwarding (36/289ms) and next actual DHU renders/touch works with unchanged PID. All three profiles complete active DHU-to-phone handoff/render/touch/cleanup. The evidence gate's ten fixtures pass; it accepts all three trial windows and rejects frozen rc6's stranded runtime. See developer-start-trial-validation.md for exact epochs, identity and framework qualifications. Full regression and immutable replacement acceptance remain open.

Pre-freeze failure-path review: posted native invocation uses reflection, so InvocationTargetException must expose its native cause. The before-hook explicitly assigns param.throwable on any dispatch failure; merely throwing from the callback lets Xposed log/ignore that callback and potentially invoke the original again on Binder. A focused reflected-failure test supplements the existing direct-exception and rejected-post checks. The already archived7cafed9 trial and its runtime results remain unchanged; this refinement needs its own build identity and final candidate verification.
