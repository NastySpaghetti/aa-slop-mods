# Cross-version regression goal

Check the preference-reset and phone-projection regressions on every maintained
Android Auto profile: exact 17.6.663454, 18.2.664624 and 18.3.665004 release.
The user's visible success is preliminary feedback; it does not replace
per-version runtime evidence or the outstanding physical-phone obligations.

For each exact supported build:

1. Verify the base APK hash and runtime version. Back up the isolated runtime's
   settings before testing and restore them afterward. Keep proprietary APKs,
   raw logs, settings and device details outside Git.
2. Run the previous candidate to determine whether rotation and phone-screen
   entry reproduce preference loss with a mixed non-default fixture. Test the
   actual phone-screen TLS path separately; record an absent regression as
   absent rather than assuming all versions share the 18.3 mapping defect.
3. Validate the exact fixed APK across rotation/recreation, flag editing,
   phone-screen entry/return, failed startup, cancellation, process restart and
   Android Auto restart. Compare every preference value and type, including
   numeric values, selected apps, text, unknown keys and flag overrides.
4. Verify actual phone-screen TLS, rendered output and interaction, then run
   missing-acknowledgement, cancellation and recovery controls. Exercise DHU
   projection separately. A registered hook or successful root command alone
   does not establish projection success.
5. Fix only evidence-backed regressions, preserving existing features,
   preference compatibility, original author credits and licensing. Maintain
   focused commits and a before/after compatibility matrix with exact artifact
   identities and honest limits. Apply these gates to future supported builds.

Keep the existing phone-specific work: privately back up current settings and
diagnostics before changing the phone, recover only evidence-backed previous
values without overwriting newer choices, and install/validate the fixed APK
when the phone is available. The visible-success report does not establish that
these steps have occurred.

Publish source fixes only to the owner's `NastySpaghetti/aa-slop-mods` fork
under existing authorization. No upstream PR or new binary release without
separate authorization.

The chat's goal tool rejected creation because an unfinished goal already
exists. This document records the requested expanded objective without falsely
marking the existing phone-validation goal complete.
