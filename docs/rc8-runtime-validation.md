# Exact archived rc8 runtime validation

Current checkpoint: **in progress**, not full release acceptance. Source7010277, version0.2-rc8/code10, module build `87386b85c3530cbd10aff5bf02820310f43e2e63d18ac57937d8b2c59f1f34c7`, debug APK SHA-256 `4dd60534ca668e34ce9f4cf87f5bd7fb0a0c507e647ec1647ff900a4c01a6310`. Both VM guest module APKs independently match the immutable archive. Earlier trial and rc7 results retain their own identities.

## Beta18.3 native-layout rail and reconnect

Rooted API36 emulator-5584, exact18.3.165004 daily, Open apps layout OFF; fresh AA projection24769 loads archived rc8. Existing system_server773 retains older frozen-rc7 framework hooks. Its Android boot counter is29. This is a warm configured environment, not fresh rc8 framework boot or physical transport evidence.

Initial480p DHU negotiates protocol1.7/TLS1.2. Setup probe1796944825811 passes independent Window Manager OPEN placement on display0. A settled Maps frame with three separate rail controls renders. Horizontal geometry1796944926241, ordered microphone→Recents→launcher→Recents traversal, visible selected Recents ring and all three glyph checks pass. Dial activation reaches a populated Maps Open apps list. Native Apps touch returns to a settled Maps/media dashboard, without hardware Back or closing apps as a workaround.

After normal quit, actual1080p DHU reconnects with the same24769, negotiates1.7/TLS1.2 and passes independent display0 placement1796945006745. After fresh vertical readiness, geometry1796945041128, ordered controller traversal, visible ring and glyph checks pass. The first down input precedes a new focus observation; the next reaches microphone and the ordered traversal is then verified, rather than counting a stale horizontal focus event. Dial activation reaches the populated list. Native Apps touch returns through dashboard to the rendered three-tab launcher, preserving Car-optimized, Entertainment and Phone Apps. Normal quit retains24769.

Five process registration reports in `rc8-beta-first-state.xml` identify exact beta digest/profile and rc8 loaded build. All groups are installed or intentionally disabled. An initial assertion incorrectly used the later projection-service marker as cutoff and rejected shared/car reports that had registered during installation. The correct package-update cutoff1796944754715 accepts all five; their timestamps postdate both module and AA installation, and the known boot generation matches. These remain retained registration reports, not proof of process liveness or behavior. No production freshness rule is changed.

The crash buffer still contains the historical4065 native initialization failure; it is retained rather than cleared or described as empty. This bounded case establishes the surviving projection PID and observed flows; it is not continuous crash/ANR monitoring, a clean cold-start pass, or an exhaustive feature matrix.

## Remaining exact-byte checks

Legacy17.6 and stable18.2 rc8 projection checks, final diagnostics/release reconciliation, and any required lifecycle/native-app cases still need their own evidence. The archived trial's all-profile rail ownership result is not reassigned to rc8 bytes. Cold-start, resolution, hardware/audio and other acceptance gaps remain in [release assessment](release-assessment.md) and [the acceptance audit](acceptance-audit.md).

## Legacy17.6 rails, empty return and active phone handoff

Exact archived rc8 on rooted API34 emulator-5582, projection2131; existing system_server601 retains older rc6 framework hooks. Saved defaults keep Open apps layout/Recents/Start on launcher enabled; saved microG flag has no installed target package. Guest module hash matches the archive. Five reports match the legacy base digest/profile/current rc8 build and postdate package-update cutoff1796944723973; registration-only qualification remains.

Actual480p DHU negotiates1.7/TLS1.2 and independent setup placement1796945184268 passes. Native grid renders; horizontal geometry1796945229421, ordered controller traversal, visible Recents ring and glyph checks pass. Dial activation reaches No open apps. From that empty screen, down focuses Recents, left rotation focuses native launcher, visible ring is captured, and dial click returns to the native grid without hardware Back or closing apps.

Actual1080p reconnect retains2131, negotiates1.7/TLS1.2 and independently places setup on display0 at1796945319460. The grid renders. Left navigation reaches microphone before the ordered vertical traversal; geometry1796945373411, selected ring/glyphs and dial activation pass. Native Apps touch returns the empty list to the grid without Back.

Starting phone HeadUnitActivity while that DHU is active causes expected disconnect/exit0, acknowledges prior forwarding stop and creates the replacement. Independent setup placement1796945465448 passes. A2400×1080 native grid renders; phone touch80,850 opens No open apps.2131 survives. After the case, three Android Back events clean up; the listener is closed and the retained crash buffer has zero bytes. Back here is post-case cleanup, not no-Back navigation proof. These are warm configured-runtime results, not fresh rc8 framework boot, physical USB/audio or exhaustive feature acceptance.
