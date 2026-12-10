# Restriction controls and native-feature preservation

Scope: exact analyzed 17.6.663454, 18.2.664624 and 18.3.165004 daily artifacts. This is a contract audit, not a claim that every possible beta restriction has been discovered or tested. Follow the active user requirements in plans/current-goal.md.

| Restriction or behavior | User control | Implementation boundary / evidence |
| --- | --- | --- |
| Driving-status restrictions, parking fusion and interaction moderation | Always parked | Retained. Exact per-build sensor/protobuf/fusion/moderator contracts; beta uses sensor 11/yzh and mwp/nni. With explicit DHU sensors, restrict all and speed 100, GameSnacks is greyed/blocked when off and opens its library when on. Individual game loading encountered an internet error, so full gameplay is not claimed. |
| Phone-app package filtering | Phone apps on the car screen | Retained. Enables native Cradle Phone Apps and replaces its package filter; beta cached Boolean reader m must be hooked. Phone Apps, Clock rendering, native rail and pin order observed. |
| Car-app installer/signature allowlist | Sideloaded car apps | Retained. Keeps the existing automotive declaration boundary while permitting sideloaded declared car apps; native phone apps are handled separately. Declared fixture visible, undeclared counterpart excluded. |
| Required Google packages | No required Google apps | Retained. Package-status and assistant availability overrides; AA's own status is not forged. Missing-package scenarios are not established by registration alone. |
| Play Services dependency and car API certificate compatibility | Use microG instead of Play Services | Retained. Exact GMS availability/Dynamite/signature paths, renamed service/provider routing and framework profile gate. Additional certificate acceptance remains pinned to the original known Google keys. No blanket acceptance of arbitrary signers. |
| Native tabs and Entertainment content | Phone Apps adds its own capability | The old tab-merging/removal hook is removed at the user's request. The beta visibly retains Car Optimized Apps, Entertainment Apps and Phone Apps; GameSnacks remains in Entertainment. |
| Layout/dashboard/rail replacement | Open apps layout | New independent control, defaulting on to preserve the old mod's established layout behavior. Turning it off keeps tracking/recents but omits dashboard suppression, forced widescreen breakpoint and rail shortcut replacement. Native-layout behavior is being validated. |
| Automatic navigation/music at connection | Start on the app launcher | Retained separately from the layout choice. The beta's startup providers changed to tokenless c(). The user can restore native startup behavior by turning this control off. |
| Notification visibility | Mute notifications | Retained, off by default. Deliberately suppresses nonessential categories only when enabled; calls/media/navigation are preserved by semantic category. Messaging on/off evidence exists; positive-category fixtures remain limited. |
| Assistant shortcut visibility | Hide News and Weather | Retained as an intentional existing option. It targets synthetic Assistant actions, not the separate Google News media service. Existing defaults and saved choices are not broadly disabled. |
| Video work and size | Lighter on the phone / resolution picker | Retained as user-selected limits. Frame-rate callbacks and AA's limit observed. Resolution preference does not cap the tested developer connection; no unsupported video mode is forced. |

New beta restrictions should be addressed at their verified enforcement points with clearly described controls. Do not remove a new native feature or force an old interface to avoid analyzing its restriction. Unknown artifacts and failed preflights leave the affected mod feature unavailable with diagnostics; they are not silently treated as supported.

The audit preserves the old mod's capabilities. Native-feature preservation is not a reason to remove always-parked mode, Phone Apps, sideloading, recents, privacy or customization controls. No driving test or physical head-unit certification has been performed.
