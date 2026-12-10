# Mapping investigation

Targets: 17.6.663454 / 176663454, Android 12L+ arm64 variant, base SHA-256 `fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc`; and 18.2.664624 / 182664624, base SHA-256 `978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934`.

Static evidence is not runtime verification. Original source says 17.6 without specifying the full build; this acquired 17.6 artifact matches its flag symbols, but the complete original symbol inventory still needs validation.

Legacy developer-server shutdown follow-up: REA method inspection `ev_f71aef49a5ae72bdce4a196f736eaa14cb8d611c2c241fb17a63432a82eb9168` (parent `ev_11ce3ed2a1177dc1b2784ff798fbf5f5f4b980f7e99b4e4f2d43558f4e68ff36`) identifies runtime default-package `wuj.run(): void`, implementing Runnable. Its context field is `a: Object`, branch field `b: int`, and branch 13 is the developer-server accept loop. The service constructs `wuj(this, 13, null)`; shutdown closes then clears service field `c: ServerSocket`, while the worker rereads `c.isClosed()`. This matches the observed 17.6 shutdown NPE. The exact legacy profile now supplies this worker to the existing narrow race predicate, which requires the shutdown marker, missing socket, matching NPE text and worker run stack frame. Other branches and unrelated errors remain visible. Entry preflights the declared fields/method and service type before registering the group. Runtime validation is recorded separately in testing.md.

| Logical operation | Original | New observation | Status |
| --- | --- | --- | --- |
| Phenotype access | `wck.fE(): Object`, `wck.fF(Context): Object`; field `b: String` | `xgs.ew(): Object`, `xgs.ex(Context): Object`; field `b: String` | Structurally checked using REA class inventories and offline code |
| Primitive Phenotype reads | General accessors in original implementation | `xgy.l(Context): boolean`, `xhe.l(Context): long`, `xhc.k(): double` bypass `ew/ex` | Cache fast paths observed offline; additional getter hooks required |
| Package-filter protobuf | `absk`, has-bits `b`, mode `c` | `acsy`, equivalent normalized class structure | Candidate pending targeted validation |
| Density selection | `fyq.e(DrawingSpec,jkr): int` | `$AdjustNumericDeviceStateItemByPercentageParamsFactory.v(DrawingSpec,klj): int` | Offline call-flow observation; raw DEX owner still to confirm |
| Sensor conversion | `fyq.f(int,abpy): CarSensorEvent` | Same factory's `x(int,acqn): CarSensorEvent` | Offline switch matches sensor cases; raw DEX owner still to confirm |
| Secondary sensor conversion | `qtd.n(int,abpy)` | `rwg.n(int,acqn)` | Candidate from code and signature |
| Rail click category | `nkf.g` corresponds to `RECENT` at ordinal 6 | `omw.f` corresponds to `RECENT` at ordinal 5; category set changed | Explicit semantic adaptation required |
| Empty rail item | `kfn.h(): nne` | `kfn`'s bitmap helpers map to `lgm`, but its rail helper moved elsewhere | Unresolved; class-wide renaming is insufficient |

REA evidence:

- 17.6 `wck` inventory: `ev_e103f008e5a87b9e3adb2979d7a24ab58fe77c2c5060c63bd6cb1853ab826d42`.
- 18.2 `wck` inventory: `ev_b09acb11cfef3ef3332ec4ccc2b54ca92ae9ebf122d4bf8109f37acdd5665d3e`. This is now an unrelated class, with no `fE`/`fF` methods or flag fields.
- 18.2 `xgs` inventory: `ev_30189391e2a0e396ff33e868f3a77e00dbd9f7d53839680822d5bd7ab3eedd62`.

The original `hookAllMethods` registrations can return an empty set on the wrong class without throwing. Therefore logging an override count after those calls does not establish that any flag hooks were installed. The compatibility installer must require nonempty, exact registrations.

## Runtime correction: typed cache paths

With the initial two object accessors installed, DHU projection still rendered the stock launcher without Phone Apps. Offline review showed that 18.2 Boolean/long/double callers use specialized getters that read their own primitive cache, bypassing `ew/ex`. Mapping the old names to those two new object methods alone was incomplete. The adapter now resolves and tracks all five getters. String/protobuf values still use the object accessors. The cache's shared slow path is not a suitable sole hook because already-cached reads bypass it.

Follow-up tracing observed Boolean, Long and Double override callbacks during a real DHU session, including telemetry sampling/logging and the widescreen breakpoint. All five process reports coexist after serialized bridge writes. The trace logs flag names/types once per process, without logging user-supplied values. Phone Apps behavior still requires the newer-OS test below.

Phone Apps also has a genuine OS prerequisite: `nbs.b(rvi,boolean)` returns false for `Build.VERSION.SDK_INT < 35`, and `ntq.b(Intent)` chooses the legacy launcher if that native-app check fails. API 34 can validate projection and many hooks, but cannot establish Phone Apps behavior. Validate that feature on an API 35+ VM rather than defeating the OS prerequisite.

REA 18.2 typed Boolean accessor inventory: `ev_1001f6f825a6117f5fa1d4f9974da8342ec0d637053c7ad6e7dc3cefd8ad4369`; its `l(Context)` method Evidence: `ev_959500b0c43006019c7a65c35cc2ba361b6833e01a7278e02484e3bd399e1a2a`.

## Offline discovery helper

`scripts/class_candidates.py` ranks normalized Java-token/string similarity for original class literals. It produced 63 candidate rows for this pair of artifacts. It does not generate or approve a runtime profile. Several rows are deliberately ambiguous or incomplete, including protobufs with identical shapes and static helpers split across owners.

JADX 1.5.7 full offline exports finished with 238 errors for 17.6 and 263 for 18.2; output is partial and specific method bodies may require REA smali fallback. Decompiled display owners can differ from raw DEX names. Do not copy these exports into Git or assume an unresolved text search establishes absence.

The script, sanitized mapping findings, and exact artifact identities are tracked. Full decompilation and generated candidate lists remain local outside Git.

## Required-app checks: 18.2 migration

The package requirement status checks map to `mhq.b(Context): int` and `tiz.a(Context): int`, each with package-name field `a: String`. In `mhq`, method `a(Context)` returns the installed version code and must not be used as the status check merely because its signature matches. Assistant availability moved from `jrl.b(Context)` to static `ksf.c(Context): boolean`; launcher customization remains static `ovt.k(ComponentName): boolean` (old `nsn.k`). Offline bodies preserve the package-manager checks and Maps exclusion semantics. All four exact methods and both package fields are resolved before registration, with reverse-order rollback on registration failure. Runtime behavior remains pending; successful compilation and unit tests do not establish feature behavior.

## Video frame-rate mapping

The existing 30 fps cap maps from static `ivf.a(xqe): int` to static `jtq.a(yrt): int`. The new body chooses 30/60 based on advertised configuration and encoder/device limits; the adapter preserves the lower result with `minOf(original, 30)`. Exact parameter, return type, and static modifier are checked before registration. Registration is tracked and exceptions from the original are preserved. The debug build and five unit tests pass; advertised/negotiated 30 fps behavior still needs DHU evidence.

Resolution is **not** migrated by class renaming: old `ivn.B(int)` corresponds to a different method in 18.2 (`jty.E(int)` is the observed configuration check; `jty.B` now takes `yrm`). Keep this feature unavailable until its complete method/field contract is validated.

## Launcher migration observations

The synthetic partition lambda changed from `mcz` cases 9/10 to `nfa` cases 13/14. Its discriminator is now raw DEX field `$cid`, not old field `a`. REA inventory `ev_6604adc50455f1b7d0280df2157ad2ecf58d40dab1aae2fffa71defd071d9671` confirms that exact raw name. The cases still select parked-only apps and their complement respectively. The TabTemplateInternal builder maps from `gnc` to `gwf`, retaining list field `d` and constructor use. Native ProjectionApp maps to `nti(nth, ntf, boolean, boolean, boolean)`, retaining isImmersiveApp / isNativeApp positions 3/4. Both feature registrations now preflight exact members and roll back on failure. Behavioral checks follow installation.

The validator has changed more substantially: old `iyh.z` had six arguments and helper methods on the same owner, whereas new `jwz.v(String,rtb,boolean,zjt)` delegates resource/uses checks to `jwr`. Renaming the owner while preserving the old signature would fail. Phone Apps discovery requires this migration before the empty tab can establish useful support.

API 36 runtime follow-up: the migrated partition/template hooks execute, and an inspected DHU frame shows two tabs (Car Optimized Apps and Phone Apps), with GameSnacks now included in the optimized grid and the separate Entertainment tab removed. The native-app constructor callback also executes. This establishes launcher rearrangement behavior; native app launch and retained rail still need validation after the discovery adapter is installed.

The discovery adapter successfully populated the Phone Apps grid on API 36, and Google Clock launched on a projection display and rendered in DHU. The car XML helper also executed, with exception handling returning false. The Clock frame did not retain the rail despite a constructor callback; this behavior remains under investigation and is not certified. A follow-up adapter intercepts both the key-based constructor and the directly called ComponentName overload to cover inlined constructor delegation; that explanation remains a hypothesis until a controlled runtime check.

Follow-up runtime check: intercepting the directly called `nti(ComponentName,ntf,boolean,boolean,boolean)` constructor in addition to the `nth` overload restored the rail beside Clock. An inspected frame shows launcher/dashboard, microphone, Maps, media, phone, and settings controls while Clock remains rendered. This supports constructor delegation/inlining as the observed gap; it does not prove which optimizer transformation was responsible. Both exact constructors are preflighted and registered atomically. The current debug build and all five unit tests pass.

## Preference control migration

Density maps from `fyq.e(DrawingSpec,jkr)` to raw DEX owner `com.android.appfunctions.schema.devicestate.v1.$AdjustNumericDeviceStateItemByPercentageParamsFactory.v(DrawingSpec,klj)`. REA `ev_fea4d6749ad07419e4a97d42c3f6ce2bd41b8b23cedf14b02d06f8b7c577b6db` confirms the raw owner and prototypes (the display class alias has a `C` prefix that must not be used at runtime).

Pinned-grid construction is now `nts.a(List)` with `nug.a: nuf`, `nuf.c: nti`, `nti.a(): ComponentName`. Stable package ordering is retained. Assistant shortcuts are produced by static `ntx.e(rvi,boolean): zis`, with immutable-list copy `zis.o(Collection)` and the same projection-app field. Default apps use `rmi.a(ntf)` / `rmi.b(ntf)`, retaining numeric category field `ntf.h` (1 navigation / 3 media). No selection is now explicitly reported disabled. Notifications enter `oyf.j(String,long,oyq)` with `oyq.x: oyn`; the required call/media/navigation enum names are checked before registration rather than assuming ordinals. All of these adapters preflight their accessed members and use tracked registration. Behavioral checks follow installation.

## Primary application initialization

Native-app hosting caused a second load-package callback for AA inside the existing projection process, on a worker thread with a package-context loader lacking AA's internal classes. The module previously replaced its mutable loader and appended failed registrations/reports on that second callback. `Entry` now requires `isFirstApplication` and an atomic once-per-process claim before initialization. This also keeps package-context loads in other app processes from registering AA hooks. The debug build and five unit tests pass; re-hosting a native app after a fresh process start is the runtime regression check.

## Driving-status adapter migration

The otherwise identical small protobuf candidates were disambiguated by call sites: `yqh` carries speed (converted with `* 0.001f`), `ymq` is a key-binding response, and `yls` is explicitly logged/converted as driving status. Thus the previous `xkg` maps to `yls`, not the first structurally similar candidate. The two event converters are `rwg.n(int,acqn)` and the verified raw factory's `x(int,acqn)`. Protobuf parse is `acpm.B(acpm,byte[],acpa)`. Parking fusion maps to `mkx.a()` retaining fields `h: mlb`, `i: boolean`, `j: int`; `mlb.b` is semantically CAR_PARKED. Moderator input maps to `nbp.j(nbo)`, with `nbo.d` semantically UNLIMITED. The new adapter resolves all members/enum semantics before registering the entire five-hook group, with rollback. Controlled stationary VM runtime checks remain pending.

Assistant-tile investigation correction: the visible News entry is an independent media app, `com.google.android.googlequicksearchbox/com.google.android.libraries.assistant.auto.tng.media.mediabrowser.NewsMediaBrowserService`, confirmed by querying MediaBrowserService registrations. It is not `NewsAssistantAction`. The original preference only hides the two synthetic Assistant shortcuts and does not hide this news media app. Runtime producer counts show one shortcut removed (Weather; the producer suppresses its News shortcut when the media provider exists). The experimental final-grid filter removed zero items and is unnecessary; it has been removed. Preserve the original feature boundary rather than hiding a media app by label.

## Phone-screen and USB mappings

The developer network service keeps its named `onStartCommand(Intent,int,int)`. TLS key manager `rvx` maps to `szm`, retaining X509KeyManager and the same two context-construction call patterns. Connection setup maps to `kra.d(long,int,Bundle,tbg)` (old `jqk.d(...,rxr)`), and USB state handler to `tku.a(Intent)` (old `shi.a`). Phone-screen hooks now preflight all three target methods and key-manager interface before installation; USB handling preflights both methods. Registration is tracked and rolled back on failure. Loopback-only binding and the existing Google trust plus exact additional certificate policy are preserved. A successful DHU connection alone does not test the module's own on-phone head-unit path.

## Resolution adapter

The video configuration predicate moved from `ivn.B(int): boolean` to `jty.E(int): boolean`; `jty.B(yrm)` now performs an unrelated UI update. The offered-configuration list remains `i`, and each `yrt.c` holds the resolution code. Codes 1/2/6 retain 800x480, 1280x720, and 720x1280 meanings. The adapter preserves the user's existing 480p/720p options and only answers `car_video_resolution` inside the configuration check when the head unit offers an allowed size. It now resolves both hooks/list/size fields before registration and uses a thread-local stack so nested checks restore the previous context. Unrecognized preference values fail explicitly rather than reporting an empty successful registration. Runtime negotiation/fallback checks remain pending.

## Startup and open-app tracking migration

State tracking maps to `nsj.k(CarRegionId,nti,long)`, with `nsj.b()/f()` for current app state, and launching to `nsk.a()/i(Intent)` plus dashboard-marked launch `nsk.k(Intent,rue)`. Dashboard controllers `nxu`/`nxk` retain `p(boolean,ProjectionWindowAnimationParams)`. Both controllers and all accessed state/category methods are preflighted before the complete four-hook group is registered. Category names are read as enum names rather than ordinal guesses.

Startup providers map to `nta.b(rvi)` (navigation-region startup) and `ntd.b(rvi)` (application-region startup); autoplay uses `msg.get()` and `msd(msc,ComponentName)`, with `msc.e` verified as NO_AUTOPLAY_USER_OPTED_OUT. The three startup hooks are registered atomically. Startup and recents now require installed open-app tracking; a missing dependency is reported blocked and contributes to the unavailable status. The debug build and eight unit tests pass. Runtime startup/default-toggle behavior remains to check.

## Recents migration

Rail fragment/model/item map to `onm` / `ona` / `oqj`; item creation moved from model `k(...)` to `m(...)`, and empty items moved from `kfn.h()` to `dro.s()`. Recent category `omw.f` is verified by enum name RECENT, not its changed ordinal. The HVAC screen maps to `miu`; its lifecycle base is `rvl`, with intent accessor `s()`, view setter `x(View)`, and finish `di()` rather than the old `q/w/ew`. Media connection `mpl` adds a Bundle constructor argument; its state/status are `mpi`/`mql`. Activity manager/display manager/activity map to `jmd`/`jlp`/`jlj` and retain the inspected u/f map path and H/y/l stop/finish contracts.

Recents preflights its callback helpers, fields, enum meanings and lifecycle methods, then queues all constructor/method hooks for one atomic registration. No rail/UI/receiver hooks install if a later setup contract fails; successful registration is tracked for rollback. The original framework-view RecentsScreen and preference semantics are retained. The debug build and eight unit tests pass; runtime recents/closing checks follow installation.

## microG adapter and system-access gate

AA 18.2 Play-services availability maps to `toy.b(Context,int)`. Signature verification moved from `slj.f(String): slf` to `toz.d(String): tov`; the verifier context moved from `d: Context` to `c: Object` (the stored object is a Context), while `tov.b` and static accepted result `tov.a` retain their meaning. DynamiteModule's `h(Context)`/`f` contract remains. The adapter now resolves these prerequisites and all concrete framework/provider groups before one tracked registration; missing groups no longer silently install partially. Existing limited Google certificate fingerprints and provider/service-resolution checks are retained.

System access is now scheduled after ActivityManagerService.systemReady, when the installed AA package can be identified. It selects the exact APK profile, preflights permission/role targets, and installs them atomically. AA package-add/replacement events re-evaluate the digest and unregister the old permission/role hooks for unsupported artifacts. Runtime permissions already granted are not automatically revoked. User-choice flags remain respected. This does not claim that every Android framework version is validated; runtime system-access checks must be recorded separately from AA-process routing checks.

The optional lab microG artifact is MorpheApp/MicroG-RE 7.6.0, package `app.revanced.android.gms`, versionCode 255070334, universal APK SHA-256 `f645712eabd351449636ec7c67b6438082d33916160620ca8e4b8670b08a77d1`. The official GitHub release API's digest matches the download; apksigner verification passes with certificate SHA-256 `0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7`. Source: https://github.com/MorpheApp/MicroG-RE/releases/tag/7.6.0 . No microG APK or extracted source is committed.
