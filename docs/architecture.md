# Implemented compatibility architecture

This describes the implementation at immutable rc5 source `040b9f4`; the approved planning documents remain historical snapshots. See [acceptance audit](acceptance-audit.md) for requirements not yet implemented or verified.

## Runtime entry and identity

`Entry.handleLoadPackage` retains the upstream Vector/Xposed API 82 entry point. Android Auto initialization accepts only the first application callback and runs once per module instance, avoiding a secondary hosted application's class loader replacing the AA loader. Framework integration has a separate system-server lifecycle.

`compat/Compatibility.kt` binds reviewed symbol profiles to exact base APK SHA-256 values for 17.6.663454, 18.2.664624 and 18.3.165004 daily beta. Labels and version families are not sufficient identities. Unknown digests do not receive speculative obfuscated hooks. The analyzed ARM64/split combinations and runtime coverage are recorded in [compatibility](compatibility.md).

Profiles contain logical groups for flags, app validation, launcher metadata, application UI, connection handling, navigation/startup, recents and framework-related integration. Parameter, return, field and constructor checks in `Entry` resolve the prerequisites used by the migrated adapters before registration. A symbol's existence is not semantic evidence; reviewed call-flow evidence remains in the research notes. There is no runtime DEX-scanning dependency.

## Registration and stateful features

`Registration.install` rejects an empty operation set, retains newly created unhook handles and rolls back in reverse order when installation fails. Rollback failures are attached to the original failure. It cannot reverse callbacks or side effects that have already happened; restarting affected processes remains necessary. The retained legacy path is not a claim that every older helper has been redesigned transactionally.

Open-app tracking is required by launcher startup or recents. The independent Open apps layout preference controls the legacy dashboard/rail replacement. With that layout disabled, recents can track applications while AA owns its native dashboard and shortcuts. The preference defaults to the prior layout behavior. The former Entertainment-merging hook and its mapping fields were removed; AA owns the three native tab partitions.

Phone-screen projection retains the existing HeadUnitActivity, local socket transport, decoder/rendering path and bridge. Client-certificate handling pins the bundled phone-screen identity rather than trusting unrelated clients. The shutdown guard recognizes the observed worker branch and null-socket shutdown condition; it does not suppress arbitrary AA exceptions. Unit and rendered lifecycle evidence are separate checks.

Framework integration waits for system readiness and evaluates the installed AA artifact before enabling its permission hooks. Package add/replace/remove events cause re-evaluation and removal of hooks for unsupported artifacts. Removing hooks does not undo permissions already granted; rollback guidance documents that distinction.

## Diagnostics and trust boundaries

On-phone startup now sends a generation-specific shutdown nonce to AA's developer server and waits up to twenty seconds for successful service destruction and completion of all tracked accepted-connection forwarding calls before requesting a replacement service. Root commands run serially off the UI thread. The existing AA-only bridge delivers the acknowledgement; stale nonces cannot release a newer request, and cancellation closes the pending socket pair. This avoids reusing the stale car Binder observed after a DHU session. The service destruction and a(Socket) forwarding methods are preflighted and registered atomically with the other phone-screen hooks. The latter is verified on each exact artifact and runs the native remote-stop path before returning. Only nonce-bearing module-owned shutdown closes tracked accepted sockets; ordinary native shutdown is retained. ServerTeardown tests both completion orders, multiple connections, failures and arrivals during shutdown. Native forwarding return is not independent proof of the remote asynchronous connection-tag reset. Failure to acknowledge cancels startup rather than suppressing AA connection exceptions.

Native forwarding return can precede removal of AA’s temporary CarVirtualDeviceActivityVD display. On a subsequent accepted developer-server connection, the worker waits for that exact display name to disappear, polling at 25 ms up to a monotonic five-second deadline. If it persists or the new socket closes, the new accepted socket closes and native forwarding is skipped; existing routing/display ownership is retained. The first accepted connection is unchanged. This narrow guard addresses a measured start-duplex Binder wait during immediate reconnect; it does not hook USB projection or reroute native activities. The local head-unit session has a separate sixty-second startup/protocol watchdog, including cold process initialization. Timeout and cancellation remain visible failures, not broad exception suppression. See testing.md for immediate reconnect and the synthetic display-timeout/recovery control.

`AndroidAutoBridge` retains the caller-package restriction to Android Auto for reports, the phone link and app-stop requests. Report input has limits on process names, digests, profile identifiers, feature counts and encoded sizes. App-stop requests validate package syntax and exclude AA and the module itself. Concurrent Binder report updates are serialized.

Private module state retains reports separately per process. Each report records digest, selected profile, timestamp, PID and registration status by feature. Reports from an old or missing module source-build ID are rejected. AA/module update times and Android boot count invalidate older generations. A retained report is not proof that its process is still alive.

The welcome screen checks version, source-build identity, boot and package update identity before showing loaded state. Unavailable enabled hooks produce a distinct status. The screen does not certify projection or per-feature behavior; those observations are recorded explicitly in the compatibility matrix. Settings offers a readable Compatibility status dialog and an explicit document-picker export from the same allowlisted build/per-process snapshot. Both omit preferences, installed-app lists, raw errors and logs, and mark stale generations. The scrollable dialog groups installed, disabled, unsupported, dependency-blocked, failed and unreported hooks per process, with an explicit registration-only explanation. Behavior verification remains separate documentary evidence and is never inferred from registration.

Welcome and export freshness use a single AppState predicate, with `compat/ReportIdentity` providing the independently tested comparison. A report must match version, source, both package-update identities and a known current boot; its timestamp must postdate both installations. Six negative/positive generation tests supplement the earlier VM stale/current export controls.

## Build, lineage and delivery

The application remains Kotlin with its original application ID, Vector architecture, preference keys, AGPL license and credits. New native-feature behavior is documented in decision record 0002. Production-source and relevant build-configuration bytes determine MODULE_BUILD_ID; this identifies loaded source, not a signing authority or reproducible APK guarantee.

Debug builds use the workstation's development key. Release assembly is unsigned. The local branch has an empty update repository, so the updater makes no request for an unrelated upstream release. Artifact hashes, source identity and signing constraints are recorded in [release policy](release.md). All work remains local; publication and upstream changes are outside the current authorization.
