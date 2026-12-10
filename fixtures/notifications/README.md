# Local Android projection fixtures

These APKs are test tools, excluded from the production project. They have no network permission, account setup, real messages, or call capability. Notification actions only dismiss local test notifications. The silent media service exposes an empty library and a synthetic track.

Build with the repository's existing Gradle wrapper/toolchain:

```powershell
./scripts/Invoke-Build.ps1 -JdkHome 'ABSOLUTE_JDK_17_PATH' -Tasks @('-p', 'fixtures/notifications', 'assembleDeclaredDebug', 'assembleUndeclaredDebug')
```

The declared variant (`uk.noammm.aamods.fixture.declared`) declares car media support in its manifest XML; the undeclared variant (`uk.noammm.aamods.fixture.undeclared`) exposes the same media service without that declaration. Compare car-app discovery with the sideload setting enabled/disabled. Native phone-app discovery is a separate feature and may legitimately list both launcher activities.

Install only into an explicitly selected task VM and grant POST_NOTIFICATIONS there. Start the activity with `--es kind message`, `call`, `media`, `navigation`, or `cancel`. Reply/call action intents remain entirely local. Record which notifications actually reach AA's notification pipeline; a posted Android notification alone does not establish projection or filtering.

The builds use a local debug signing key. Do not publish these APKs as part of AA Mods.

Android 16 rejects an incoming CallStyle notification without a foreground service, user-initiated job or full-screen intent. The call fixture now declares USE_FULL_SCREEN_INTENT and targets a local, immediately finishing placeholder activity. In this task VM only, allow the `USE_FULL_SCREEN_INTENT` app-op before the call test. This adds no real calling capability. An OS-posted CallStyle still needs to reach AA before it counts as a call retention test.

The initial synthetic message used only the media declaration and a platform reply action. Android posted it, but that did not establish eligibility for AA's messaging path. The fixture now also declares notification support and uses AndroidX MessagingStyle with reply/mark-as-read actions handled by a local IntentService. AndroidX Core 1.16.0 matches the production project's already resolved transitive version. Contract reference: https://developer.android.com/training/cars/communication/notification-messaging . No production dependency was changed. The fixture has no network permission and no real communication capability.
