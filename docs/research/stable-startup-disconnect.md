# Stable18.2 startup/disconnect investigation

## Failed rc7 attempt

Exact18.2.664624/rc7, boot28, projection4065: the connection had negotiated protocol1.7/TLS1.2 and passed default-display placement, but the retained frame was still the AA logo. The DHU was explicitly quit during initialization. Car service logs CONNECTED→DISCONNECTING at1796941857521, then DISCONNECTED at1796941858419. At1796941860115–137 the projection main thread fails while RailStatusBarFragment.onViewCreated constructs native dependencies: `per` → `nss.l` → `lhs.c` → car sensor Binder, with toll-card-status/OutOfCarLifecycle.

Cached exact-artifact JADX source shows `per` conditionally constructs its toll-status provider using `nss.l(rvi)`. That method invokes the native client operation through the `lhs.c` error wrapper. `pph.v` maps the exact remote IllegalStateException message OutOfCarLifecycle to `spd`; `lhs.c` promotes that to `ljs` with the toll-status message. Thus the failure is a native rail initialization query after disconnect. These observations establish ordering and an error path, not whether the module caused late initialization or whether every native startup has the same race. No broad exception suppression or fabricated toll status is added.

## One AA-process-unhooked comparison

Keep the same AA APK/data, rooted API36 VM and existing system-server773. Temporarily remove only `com.google.android.projection.gearhead/0` from AA Mods' Vector scope, retain `system/0`, and force-stop AA so its new processes cannot retain the previous AA hooks. Scope-before and restored JSON are retained. The control begins at1796942546836; native listener is `*:5277` rather than the module's loopback replacement. Projection9212 loads without AA module probe evidence.

An actual480p DHU negotiates protocol1.7/TLS1.2. Its accepted capture shows a partial Maps startup without a settled rail/dashboard; it is not a full native projection pass. The DHU is explicitly quit at the observation marker1796942586045. At1796942587078 native CarSensorReader logs OutOfCarLifecycle as a warning, but9212 survives the immediate observation and the retained crash-buffer SHA-256 is unchanged (`7f038eece7e0d5a3bb5658a2cf42e71683c4d3206c178100298390b5494f80ac`). The fatal toll-status construction path does not reproduce in this one control.

The original AA/system scope is restored and independently compared equal; AA is force-stopped to prevent the unhooked control process being mistaken for rc7 injection. No active DHU remains from the control.

## Interpretation and next boundary

The control confirms native sensor calls can race disconnect and be handled without a process crash. It does not exonerate or identify an individual module hook: startup timing differs, and the control retains prior framework hooks, permission grants, app data and warm OS state. It is not a pristine stock-ROM or matched cold-boot baseline. Source inspection and the one comparison narrow the open issue to late native rail dependency construction during interrupted startup. Any repair needs a reproduced, scoped lifecycle condition; returning invented sensor values or hiding native features would not satisfy feature preservation.

This is a bounded investigation checkpoint, not a new successful startup acceptance claim. See [the release assessment](../release-assessment.md) for all remaining acceptance items.

## Exact rc8 bounded warm restart attempts

These attempts retain exact rc8/stable18.2 with older rc7 system_server773; neither is a cold Android boot or a matched replacement for failed4065 initialization.

1. Restart AA and connect actual480p DHU. Projection5214 negotiates1.7/TLS1.2. Native RailStatusBarFrag logs Show cell signal at1796947115904; explicit console quit is followed by CONNECTED to DISCONNECTING1796947119487 and DISCONNECTED1796947119664.5214/773 survive. Disconnect follows native status initialization, missing the failed ordering.
2. Restart AA and automate console quit immediately when DHU stdout reports SSL negotiation success. The retained event records device time1796947158154 and DHU exits0. Projection5785 returns forwarding active0 at1796947158277 after start1796947155271, with exact current module/profile probes, and survives beside773. No new rail-status initialization or connected-state transition is observed in the retained post-marker window: this attempt aborts too early to reproduce the fatal path. It is not a rendering pass.

Source inspection separates native RailStatusBarFragment from mapped launcher rail njv. Recents insertion and owner tracking run after njv.onViewCreated; the native status-fragment constructor path remains unchanged. This distinction narrows instrumentation targets but does not establish that other hooks cannot affect scheduling. A useful reproduction must observe native status initialization beginning after disconnect, ideally with matched cold environment/timing. Ordinary settled reconnect checks cannot answer that question. No native sensor result, exception or tab is overridden to conceal the failure.

## Connected-transition trigger reproduces a current rc8 initialization crash

Restart AA with unchanged settings; projection5951 opens the loopback listener. A host reader monitors current CAR.SERVICE logcat while actual480p DHU negotiates protocol1.7/TLS1.2. Native car5990 reports PREFLIGHT->CONNECTED at1796947261331. The harness observes that exact event and sends console quit at device1796947261404 (73ms later); DHU exits0. DISCONNECTING1796947261690 and DISCONNECTED1796947261728 precede native initialization errors. Projection5951 dies with main-thread `ljs: Unable to access car` at1796947262573, caused by `spd`/OutOfCarLifecycle. Native stack: lhs.c/d -> maw.dy -> mkj.a -> yae.d -> mkq.k -> mkg.a -> ljp.s -> ybi.a -> rwy.f -> rxe.run. This is a new initialization failure, not the earlier per/nss toll-status stack. The service restarts projection6222; PID replacement is not successful recovery evidence.

The host event/native/DHU files were saved before a host logcat decoding error. The all-buffer capture was then recovered separately with explicit UTF-8 output; the original process outcome is not rerun or replaced. Retained files use prefix `rc8-stable-connected-abort-`. This single timing-triggered failure establishes current-byte reproducibility within the warm configured VM, not native-only causality or a measured failure rate. The next comparison should use the identical Connected-trigger harness with AA-process scope disabled and restored, rather than a different manual quit window. No exception suppression or production change is made from the stack alone.

## Matching Connected-trigger control without AA-process hooks

The reusable `scripts/probe_connected_abort.py` captures a fresh native Connected event, sends console quit, retains native/DHU/event/all-buffer logs and refuses existing output paths. Unlike the exploratory host snippet, its subprocess text handling explicitly uses UTF-8. It changes no scope or settings; scope isolation/restoration is owned by the outer lab command.

Temporarily remove AA/0 only, retain system/0, force-stop AA and start the native foreground service. Control projection6368 contains no AAMods probe lines in the retained buffer. The same480p DHU/config negotiates protocol1.7/TLS1.2. CAR.SERVICE reports PREFLIGHT->CONNECTED at1796947397362; quit is sent at1796947397463 (101ms later).6368 crashes at1796947397814 and is replaced by6626. The fatal native `ljs: Car no longer connected` stack passes lhs.c -> lif.d -> pmf.a -> ljp.s -> ybi.a -> rwy.f -> rxe.run. It shares the pending native connection-initialization callback with the hooked5951 failure, but its final failing operation/message differs. This is native initialization-after-abort evidence without AA-process hooks, not an identical toll-status reproduction.

The original scope is restored in a finally block and independently JSON-compared equal; AA is then force-stopped to prevent the control process being mistaken for hooked validation. Current system_server773 still retains earlier framework hooks, permission grants and the configured VM environment. Therefore the comparison demonstrates that AA-process hooks are not necessary for this Connected-triggered native startup failure in this environment; it does not prove stock-device behavior or that all module/framework effects are irrelevant. No broad native catch or fabricated car state is justified by these data. The separate cold attach/GNSS failures and original toll-status stack retain their own unresolved status.

## Full module-disabled boot control

The rc8 enabled boot's Phone3411 ANR main stack waits on IPackageManager.hasSystemFeature while AudioManager constructs CallNotifier. Its earlier system-server768 trace waits on ServiceManager/telephony subscription discovery during GNSS startup. These are native blocked paths; the traces alone do not identify their origin.

Disable the entire AA Mods module through Vector, confirm disabled JSON, and reboot: new system_server757, retained new kernel ID and boot_count are in `rc8-disabled-boot-*`. This excludes fresh module injection in AA and framework, unlike the earlier scope-only control. Persisted grants/app data, Vector, rooted image and lab environment remain, so it is not pristine stock firmware.

Boot reaches enable-screen at1796948150116 (107066ms since boot). An initial event sample has no ANR, but the later retained all-buffer capture includes SystemUI1069 KeyguardService ANR at1796948179429, waited29328ms. Therefore this control is not a clean boot pass and shows that at least one boot ANR occurs without fresh module injection. The enabled run's repeated Phone failures are not observed in this captured control window; it does not prove equal failure rate, exonerate module loading overhead or isolate the Phone cause. The original enabled-state JSON is restored and independently compared equal before rebooting again. No production exception suppression or arbitrary timeout increase is introduced.
