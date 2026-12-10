# Source lineage and delivery-boundary review

Reviewed at `37b4f95` against upstream baseline `9c8eceb620e1a5bbec05e574217805b75fa5d68a`, 2026-12-10.

- Git blob identities are unchanged for LICENSE, the production AndroidManifest.xml and assets/xposed_init. The application manifest introduces no new permissions or exported components in this branch.
- All 20 original Prefs string constants retain their names and values. Open apps layout is an additional setting; the original default-off set is unchanged in the baseline diff. AppState adds diagnostic generation fields separately from settings.
- Kotlin, Vector/Xposed API 82, application ID, SDK levels and production dependency versions are retained. The app adds JUnit only as a test dependency. Existing credits remain in README, including the original author and phone-screen lineage.
- Release assembly no longer uses the debug signing configuration. UPDATE_REPOSITORY is empty, the settings screen recognizes a disabled channel, and Updates.latest rejects use before constructing a network connection when disabled. This review does not certify future signing continuity or an external update channel.
- The tracked-file inventory contains no APK/APKM/AAB, EXE, ZIP, keystore/JKS, VM image/disk or raw .log file. No mode-160000 Git links are tracked. Proprietary artifacts, raw evidence and downloaded tools remain outside source Git. This is a file-inventory check, not a comprehensive secret scan or security audit.
- The 24 selected files in the evidence index still match their recorded byte counts and SHA-256 values.

The baseline-to-branch diff at this point spans 60 files, including implementation, fixtures, CI, scripts and documentation. This review verifies the boundaries above; it is not a complete semantic review of every changed hook, every dependency combination or every optional feature. Final clean-checkout build/install verification and the open acceptance items remain required. The amended request concerning driving-safeguard bypasses remains an unresolved delivery-scope conflict; no final candidate is being prepared pending the user's scope decision.
