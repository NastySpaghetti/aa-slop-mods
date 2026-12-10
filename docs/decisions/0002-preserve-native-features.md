# Preserve native Android Auto features while adding mod functionality

Status: required by the user on 2026-12-10.

The original module merged parked-only games into Car Optimized Apps and removed Entertainment when enabling Phone Apps. That behavior was initially preserved during compatibility migration. The user explicitly requested keeping Entertainment and clarified that the purpose of the mod is to add features while retaining Android Auto's new beta functionality.

Remove the tab-merging/removal hook and its obsolete mapping fields. Let Android Auto own its native tab partitions while the Phone Apps flag adds the extra launcher capability. Update the settings description and validate the resulting tabs in projection.

The user further clarified that native-feature preservation must not weaken the old mod: Phone Apps, always-parked mode and restriction-removal options are retained. Intentional hiding/muting/layout controls stay available. Preserve existing defaults and saved choices rather than broadly disabling old capabilities.

Keep tracking needed by recents separate from the optional layout that shows only opened apps. Add a clearly described layout choice while keeping the legacy layout behavior available, so recents can also coexist with the native dashboard and recommendations. Investigate newly added AA restrictions and offer verified controls rather than removing newer features to avoid their code paths.

Earlier test screenshots showing a removed Entertainment tab are historical evidence of the prior behavior, not acceptance evidence for the revised requirement. Existing preference keys and original source lineage are preserved.
