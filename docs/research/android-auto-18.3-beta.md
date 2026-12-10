# Android Auto 18.3 beta extension

The user extended the approved goal on 2026-12-10 to include the locally supplied 18.3 daily beta after completing the stable candidate work. Keep the 17.6 and 18.2 profiles; analyze and validate 18.3 independently. No upstream writes are authorized.

## Artifact identity

User-supplied bundle copied into the isolated lab as `artifacts/android-auto-18.3.165004.apkm`; original Downloads file preserved. Bundle SHA-256: `59e0e640bfcd8f408fc91ea37c32ceff3345529d3a80173b221058436b4c401d`.

Extracted base: `artifacts/aa-18.3.165004/base.apk`, 35,804,837 bytes, SHA-256 `b74c3ca57ef47814d9d5f8206a4b5c2eba1603e39b4745e389c87b95cfb2b86e`. Package `com.google.android.projection.gearhead`; manifest versionName `18.3.165004-release.daily`, versionCode `183165004`, minimum SDK 32, target SDK 37. The bundle is ARM64 / Android 12L+; it is a beta, not a replacement stable milestone.

REA MCP inspect_apk_signature parent Evidence `ev_c41d856915cba0bbcc1bd6b36b64b487452d45f74c79f83f3de2dc838a5b67eb`; retained summary `ev_3884c7a3db5fdd87a4aa882b9e87ea55154b8b2b514a26c26d90d009e44eccf2`. REA records declared identities and digest consistency; it does not cryptographically verify signatures. Independent Android SDK apksigner verification succeeds using v3 and verifies the source stamp. Verified signer certificate SHA-256 `1ca8dcc0bed3cbd872d2cb791200c0292ca9975768a82d676b8b424fb65b5295`, consistent with the previously analyzed Google artifacts. The older v2 identity is declared through rotation; do not describe the different scheme certificates as an unexplained signer mismatch.

## Work sequence

1. Retain signature/package Evidence and selected ARM64/en/xxhdpi split identities.
2. Compare each hook's actual DEX prototype, raw class/field name, enum semantics and callers with 18.2; use REA for selected contracts and supplementary JADX exports for discovery. Do not copy a profile based on similar obfuscated names.
3. Add a separate exact-digest profile, with only verified feature groups enabled, and build/check all retained profiles.
4. Install the exact beta in the rooted test VM; verify fresh Vector injection, per-process reports and actual DHU/on-phone projection. Repeat feature cases and retain honest per-feature limits.
5. Update the compatibility matrix, release artifacts/provenance and rollback instructions. Preserve focused local Git history.

The beta is currently under analysis. No support claim is made by this artifact record alone.

## Runtime rejection control

Before adding the beta profile, installed its base plus ARM64/en/xxhdpi splits into the API 36 VM. Fresh AA processes logged the exact beta digest as unsupported, each enabled hook group stayed unavailable, and the welcome page displayed Some hooks unavailable. The already-running system-server gate observed the package replacement and removed its permission hooks, logging unsupported/absent APK. This tests live unknown-build rejection and framework re-evaluation without modifying or re-signing a Google APK.

## Initial contract migration

The supplementary JADX export completed with 260 errors; it is incomplete source coverage, not an absence proof. The candidate-ranking helper normalizes JADX's synthetic `defpackage` display namespace. Rankings are discovery hints only: equal protobuf shapes produce ties, and the highest match for the driving message was the wrong semantic type until the sensor-11 caller was followed. Runtime names are the raw DEX names, not an automatic `defpackage.` prefix.

| Group | Verified 18.3 contract / change |
| --- | --- |
| Flags | `xub.ev():Object`, `ew(Context):Object`; field b is the flag name; typed cache readers `xug.m(Context):boolean`, `xum.m(Context):long`, `xuk.l():double`; package filter `adhb` b/c fields |
| Required apps | `mtj.b(Context):int` is status, while a is the version getter; `twt.a(Context):int`; assistant `ldt.c(Context):boolean`; customization `pjg.m(ComponentName):boolean` |
| Video | `keo.a(zfi):int` is frame-rate selection; `kew.E(int):boolean` remains configuration eligibility |
| Launcher | `nqk.invoke(Object)`, raw `$cid` field; entertainment/optimized partitions move to cases 14/15; `hdc.d` is the tab list |
| Native apps | `off` retains both ComponentName and `ofe` constructors with three boolean arguments; `ktp.p(DrawingSpec,kwr):int` now owns density calculation |
| Grid and assistant | `ofo.a(List)` grid input; `ogc.a:ogb`, `ogb.c:off`; `oft.e(siw,boolean):zws`; `zws.o(Collection)` copies the immutable list |
| Defaults/notifications | `rzv.a/b(ofc):ComponentName`; category id h unchanged; `plt.j(String,long,pme)`, `pme.x:pmb`, semantic enum names retained |
| Car declarations | `khx.t(String,sgq,boolean,zxu):boolean`; helper field t:kho; helper a/c signatures retained; category j is NATIVE_APP |
| Connection | `tng` implements X509KeyManager; `lco.d(long,int,Bundle,tpb)`; `tyn.a(Intent)`; shutdown worker `ynp.run` has the server accept loop in raw `$cid` case 2, not 7 |
| microG | `ucq.b(Context,int):int`; `ucr.d(String):ucn`, c:Object holding Context; DynamiteModule's provider permission check moves h→j while legacy-loader flag f stays boolean |
| Driving | `sju.n(int,adet)` and `ktp.r(int,adet)` convert sensors; case 11 reads yzh.b; protobuf parse `addr.A(addr,byte[],addf)` replaces B; fusion `mwp` h/i/j, parking `mwt.b=CAR_PARKED`; `nni.j(nnh)`, d=UNLIMITED |

REA class Evidence: flag base `ev_6cffae221439e09f4c3f2a64e36ded1fd91c9a69b8a6e2164be01810a32dca3e`; merged utility `ev_b09db8c96d3d33f131ed4adbab9b04e3a272e8fc52db743ae1bff504ad2cb5a8` includes raw prototypes `(Lcom/google/android/gms/car/DrawingSpec;Lkwr;)I` and `(ILadet;)Lcom/google/android/gms/car/CarSensorEvent;`; launcher discriminator `ev_b28454431984f02fbf615d52a67d4f9016d1910df577014ef3acf896da9b7747` confirms `$cid:int`. Package parent Evidence is `ev_4465d8a4f4fba75eb50d20e47510d814cb5b718c838a32d5c53214d0557af3d5`; its complete record is retained in the lab alongside the summary.

The initial beta profile enables only these migrated groups. Startup/app tracking/recents stay unavailable pending their separate contract changes and runtime checks. Older profiles retain their original method defaults. A new exact profile and successful reflection preflight do not by themselves establish behavioral passes.

## Startup and recents follow-up

The next adapter revision explicitly maps app tracking to `oeg.k(CarRegionId,off,long)`, singleton b and current-app f; app starter `oeh.a/i/k` with route shu; dashboard suppression targets okm/ojz.p. Startup providers oex/ofa now return their Intent through **c() without the previous token argument**. Autoplay uses neb.get with ndy(ndx,ComponentName), and ndx.e retains NO_AUTOPLAY_USER_OPTED_OUT.

Recents now uses rail pba, model paq, item pdz and category pal.f=RECENT. The binder moves m→l, the four view fields move H/I/J/K→G/H/I/J, and empty-item construction moves to pdx.e(). The model's m factory now takes **ofe + pal + four booleans**, using the verified static ofe.c(ComponentName) key factory, instead of ComponentName + category + three booleans. Screen mun/siz retains s/x/di methods. Car activity manager jwz.u, display state jwl.f and activity jwe H/y/l retain the relevant contracts. Media connection nbe(Context,ComponentName,Bundle) uses nba/ncd states with unchanged semantic CONNECTING and DISCONNECTED_OUT_OF_CONNECTION_LIFECYCLE. Reflection preflight and VM behavior are checked separately.

Cache-path correction: although xug.l/xum.l exist, aedj's generated flag accessors call **m(null)** directly. The first beta run logged Double overrides and rendered Maps but did not establish Boolean/Long overrides or Phone Apps behavior. The revised profile hooks m, covering direct cached calls and calls through l. Similarity and successful registration alone would have missed this distinction.
