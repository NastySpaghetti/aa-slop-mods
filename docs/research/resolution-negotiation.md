# Resolution negotiation investigation

Checkpoint: frozen rc6, exact beta 18.3.165004 daily base SHA-256 b74c3ca57ef47814d9d5f8206a4b5c2eba1603e39b4745e389c87b95cfb2b86e, 2026-12-10.

The 480p preference persists and the adapter preflights/registers. Existing 1080p DHU rendering with no preference callback is not a successful cap test. Two separate prerequisites matter: the head unit must offer an allowed size (the mod deliberately falls back rather than reject the only usable size), and native AA must reach its developer-preference read for that transport.

## Artifact evidence

JADX 1.5.7 single-class export of defpackage.kew with --raw-cfg retains the exact E(int):boolean control-flow graph outside source Git at artifacts/resolution-analysis/beta-cfg/defpackage/kew_graphs/E(I)Z.raw.dot. Decompiled Java contains duplicated/incorrectly reconstructed branches, so the raw graph is inspected instead of treating its formatted conditions as authoritative.

At raw instruction 0x00fc the native video predicate calls kow.h():int. Instructions 0x0101, 0x0103 and 0x0106 branch for values 4, 0 and 3 to the common result/log block at 0x01a8. Only the fallthrough at 0x0108 reaches SharedPreferences.getString(car_video_resolution, none) at 0x0110. The concrete kow implementation juy.h() returns t.p; juy.as(long,int,CarInfoInternal,klp,boolean) assigns its connection-type argument to that field. Existing setup traces independently identify the tested developer transport as type 3. Thus this native branch bypasses the preference read for that developer connection. This explains why repeatedly changing the DHU's single offered size cannot alone establish the cap. It does not prove a physical transport result or every codec path.

The mod's existing hook deliberately only supplies the preference within the video predicate and when configurations contain a compatible size. It does not force the connection type or replace the head unit's only size. No production code is changed to manufacture a passing developer-transport test.

## Test environment boundary

[Official DHU video configuration](https://developer.android.com/training/cars/testing/dhu#video-configuration) documents one resolution value per display: 800x480, 1280x720 or 1920x1080. Multiple configuration files override preceding keys; a second display is a distinct display, not a second primary-display size offer. The documented interface supplies no primary-display multi-size list. This finding applies to the documented DHU interface, not proof that no custom head-unit implementation can offer alternatives.

A complete behavior check needs an actual eligible transport/head unit (or a faithful protocol harness) offering a lower size alongside a higher size. Compare preference off/480p/720p and the negotiated encoded mode, plus the no-compatible-size fallback. A physical wired or wireless test must record the actual native connection type and offered configurations; merely observing smaller content or changing a DHU window is insufficient. Until that is available, resolution-cap behavior remains unverified. Existing rail/rendering tests on fixed 480p and 1080p offerings remain valid for their own scope.
