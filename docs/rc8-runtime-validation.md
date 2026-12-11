# Exact archived rc8 runtime validation

Current checkpoint: **in progress**, not full release acceptance. Source7010277, version0.2-rc8/code10, module build `87386b85c3530cbd10aff5bf02820310f43e2e63d18ac57937d8b2c59f1f34c7`, debug APK SHA-256 `4dd60534ca668e34ce9f4cf87f5bd7fb0a0c507e647ec1647ff900a4c01a6310`. Both VM guest module APKs independently match the immutable archive. Earlier trial and rc7 results retain their own identities.

## Beta18.3 native-layout rail and reconnect

Rooted API36 emulator-5584, exact18.3.165004 daily, Open apps layout OFF; fresh AA projection24769 loads archived rc8. Existing system_server773 retains older frozen-rc7 framework hooks. Its Android boot counter is29. This is a warm configured environment, not fresh rc8 framework boot or physical transport evidence.

Initial480p DHU negotiates protocol1.7/TLS1.2. Setup probe1796944825811 passes independent Window Manager OPEN placement on display0. A settled Maps frame with three separate rail controls renders. Horizontal geometry1796944926241, ordered microphone→Recents→launcher→Recents traversal, visible selected Recents ring and all three glyph checks pass. Dial activation reaches a populated Maps Open apps list. Native Apps touch returns to a settled Maps/media dashboard, without hardware Back or closing apps as a workaround.

After normal quit, actual1080p DHU reconnects with the same24769, negotiates1.7/TLS1.2 and passes independent display0 placement1796945006745. After fresh vertical readiness, geometry1796945041128, ordered controller traversal, visible ring and glyph checks pass. The first down input precedes a new focus observation; the next reaches microphone and the ordered traversal is then verified, rather than counting a stale horizontal focus event. Dial activation reaches the populated list. Native Apps touch returns through dashboard to the rendered three-tab launcher, preserving Car-optimized, Entertainment and Phone Apps. Normal quit retains24769.

Five process registration reports in `rc8-beta-first-state.xml` identify exact beta digest/profile and rc8 loaded build. All groups are installed or intentionally disabled. An initial assertion incorrectly used the later projection-service marker as cutoff and rejected shared/car reports that had registered during installation. The correct package-update cutoff1796944754715 accepts all five; their timestamps postdate both module and AA installation, and the known boot generation matches. These remain retained registration reports, not proof of process liveness or behavior. No production freshness rule is changed.

The crash buffer still contains the historical4065 native initialization failure; it is retained rather than cleared or described as empty. This bounded case establishes the surviving projection PID and observed flows; it is not continuous crash/ANR monitoring, a clean cold-start pass, or an exhaustive feature matrix.

## Acceptance scope

Legacy17.6 and stable18.2 core projection checks are now recorded below. Final diagnostics UI/export on rc8 and broader required lifecycle/native-app/optional-feature cases remain open. The archived trial's all-profile rail ownership result is not reassigned to rc8 bytes. Cold-start, resolution, hardware/audio and other acceptance gaps remain in [release assessment](release-assessment.md) and [the acceptance audit](acceptance-audit.md).

## Legacy17.6 rails, empty return and active phone handoff

Exact archived rc8 on rooted API34 emulator-5582, projection2131; existing system_server601 retains older rc6 framework hooks. Saved defaults keep Open apps layout/Recents/Start on launcher enabled; saved microG flag has no installed target package. Guest module hash matches the archive. Five reports match the legacy base digest/profile/current rc8 build and postdate package-update cutoff1796944723973; registration-only qualification remains.

Actual480p DHU negotiates1.7/TLS1.2 and independent setup placement1796945184268 passes. Native grid renders; horizontal geometry1796945229421, ordered controller traversal, visible Recents ring and glyph checks pass. Dial activation reaches No open apps. From that empty screen, down focuses Recents, left rotation focuses native launcher, visible ring is captured, and dial click returns to the native grid without hardware Back or closing apps.

Actual1080p reconnect retains2131, negotiates1.7/TLS1.2 and independently places setup on display0 at1796945319460. The grid renders. Left navigation reaches microphone before the ordered vertical traversal; geometry1796945373411, selected ring/glyphs and dial activation pass. Native Apps touch returns the empty list to the grid without Back.

Starting phone HeadUnitActivity while that DHU is active causes expected disconnect/exit0, acknowledges prior forwarding stop and creates the replacement. Independent setup placement1796945465448 passes. A2400×1080 native grid renders; phone touch80,850 opens No open apps.2131 survives. After the case, three Android Back events clean up; the listener is closed and the retained crash buffer has zero bytes. Back here is post-case cleanup, not no-Back navigation proof. These are warm configured-runtime results, not fresh rc8 framework boot, physical USB/audio or exhaustive feature acceptance.

## Stable18.2 rails, interrupted-client cleanup and recovered input

Exact archived rc8 on rooted API36 emulator-5584, Open apps layout OFF; fresh projection28781 and car/shared/provider/watchdog reports match stable base digest/profile/current build. All five report timestamps postdate package-update cutoff1796945649291. System_server773 retains older frozen-rc7 framework hooks; this is warm configured-runtime evidence.

Actual480p DHU negotiates1.7/TLS1.2 and independent setup placement1796945679164 passes. A settled Maps/media dashboard renders. Horizontal geometry1796945728409, ordered controller traversal, visible Recents ring and glyph checks pass. Dial activation reaches a populated Maps list; native Apps touch returns to a settled dashboard without Back.

Actual1080p reconnect retains28781, negotiates1.7/TLS1.2 and independently places setup on display0 at1796945804096. Fresh vertical geometry1796945846962, ordered traversal, visible Recents ring/glyphs and dial activation pass. Early down-input log reads still show the previous horizontal event and are not counted as current focus; the later fresh vertical microphone event establishes the new traversal. The first second-touch launcher capture is blank and excluded as a settled destination. Normal quit retains28781.

After normal forwarding returns active0, an owned empty TCP client connects through host5277 and closes without application data. The isolated evidence gate accepts one start/return in71ms for exact rc8/stable identity. The next actual480p DHU negotiates1.7/TLS1.2 and independently places setup on display0 at1796946092706, without AA restart. The first recovered frame has Maps and media placeholders, so it is not complete media-content acceptance. Recents touch produces a settled populated Maps list. Native Apps touches return through dashboard to a fully rendered three-tab launcher, preserving Entertainment and Phone Apps. This later frame supplies destination proof missing from the earlier blank transition. Normal quit retains28781/system_server773. Historical crash bytes remain retained rather than described as empty. This fixes neither the separate cold startup-abort crash nor VM GNSS failures.

## Current final-byte coverage boundary

The archived rc8 APK now has H/V rail/controller/glyph/activation/representative native-return/reconnect evidence on all three supported exact AA profiles, current registration reports, legacy active phone handoff/touch/cleanup, and stable interrupted-client cleanup followed by real protocol/render/input recovery. Broader lifecycle/native-app/optional-feature evidence remains tied to the earlier source identities where recorded. Clean cold startup, physical USB/audio/calls, microG-only firmware and eligible resolution negotiation are not certified. Full milestone acceptance remains open rather than inferred from these core checks.

## Current diagnostics UI and document export

On the same exact rc8/stable18.2 installation, Settings identifies0.2-rc8. Compatibility status opens and scrolls through the final watchdog report; retained top/end frames show readable text and an accessible OK button. The UI explicitly distinguishes registered hooks from live processes or exercised behavior. Save compatibility report opens Android DocumentsUI. A unique document is saved and independently pulled after the asynchronous write completes; the first immediate pull was empty and is not accepted. The final5275-byte `evidence/rc8-stable-diagnostics-export.json` parses successfully, identifies the exact current build/profile, reports current installation matching, and contains five process reports postdating the installation cutoff, with installed/disabled statuses only. This completes the current-build diagnostics UI/export check, without extending optional-feature or startup acceptance.

## Full rc8 framework boot: failures retained, recovered projection observed

A full reboot replaces kernel boot ID with f8cc02ee-906b-407a-b5ff-89d235d195c4, Android boot_count30, system_server768. Vector's retained module log shows this new system-server loading Entry from the installed module path at01:05:35; guest SHA independently matches archived rc8 debug4dd60534.... Framework provenance is now current rc8 rather than warm older hooks.

This is not a clean boot pass: initial epoch evidence contains SystemUI1034 ANR (SystemUIService25604ms), Phone safety-center broadcast and repeated Phone process-startup ANRs, and Play Services persistent safety-center ANR. Representative early and final Phone ANR traces are retained, alongside an immutable snapshot of Vector module logs. Their causes are not proved independent of the module. Boot-complete alone is not acceptance.

After boot, projection4297 loads rc8/stable18.2 and opens the loopback listener. Actual480p DHU negotiates1.7/TLS1.2. First logo and later full-width Maps-without-rail frames are excluded as settled projection proof. A later dashboard shows separated microphone/Recents/native Apps, Maps and a loading media tile; it is rail/render evidence, not media playback acceptance. The first Recents-touch capture still shows dashboard and is excluded as destination proof. After another touch and settling, the retained Open apps frame shows Maps and the full rail. Normal DHU quit retains4297 and system_server768. These are recovered current-framework rendering/touch observations, not reliable unattended cold startup or an exhaustive rerun of the H/V matrix. No ANR prompt was manually dismissed during this case.

## Independent API34 stable startup attempt: boot succeeds, projection ANR

The restored enabled API36 boot produces system_server759/kernel49d93173-3cc8-4579-b341-16db1dd2491d. It reaches boot complete but again records Phone safety-center and SystemUI Keyguard ANRs; retained `rc8-restored-boot-*` evidence does not establish a repaired environment.

For an independent OS environment, upgrade emulator-5582 in place from legacy to exact stable18.2 with preserved data/settings, retain exact rc8 guest APK, and fully reboot. Kernel04ab032b-335d-46c2-9a19-b13822e6af50/system_server610; Vector module snapshot identifies new framework Entry loading. The retained boot event interval reaches screen enablement99351ms without am_anr. Saved microG=true has no target package; this is not microG-only firmware or an otherwise identical primary-VM configuration. Existing legacy evidence remains bound to its old installation.

Fresh projection2758 accepts stable profile. Actual480p DHU through host5278 negotiates1.7/TLS1.2, but projection develops an ANR at1796948474706 executing GhAppLauncherService. The978327-byte trace has projection main waiting in HardwareRenderer.setStopped / RenderProxy::setStopped during ViewRootImpl.performDraw. RenderThread waits during ART JNI CallVoidMethodV from FrameCommitWrapper.onFrameCommit; this identifies blocked rendering paths, not ultimate causality. Initial logo is excluded; later native grid is obscured by Android Auto isn't responding with Close app/Wait. No prompt is dismissed and no successful settled/input acceptance is claimed. DHU is normally quit; the failed attempt remains retained. This environment comparison supplies a concrete different failure rather than a blanket API34 stability claim.
