# Source lineage and delivery-boundary review

Refreshed at `6af9547` against upstream baseline `9c8eceb620e1a5bbec05e574217805b75fa5d68a`, 2026-12-10.

- Git blob identities are unchanged for LICENSE, the production AndroidManifest.xml and assets/xposed_init. The application manifest introduces no new permissions or exported components in this branch.
- All 20 original Prefs string constants retain their names and values. Open apps layout and supported-build update retention are additional settings; existing preference defaults are preserved, and update retention is explicitly default-off. AppState adds diagnostic generation fields separately from settings.
- Kotlin, Vector/Xposed API 82, application ID, SDK levels and production dependency versions are retained. The app adds JUnit only as a test dependency. Existing credits remain in README, including the original author and phone-screen lineage.
- Release assembly no longer uses the debug signing configuration. UPDATE_REPOSITORY is empty, the settings screen recognizes a disabled channel, and Updates.latest rejects use before constructing a network connection when disabled. This review does not certify future signing continuity or an external update channel.
- The tracked-file inventory contains no APK/APKM/AAB, EXE, ZIP, keystore/JKS, VM image/disk or raw .log file. No mode-160000 Git links are tracked. Proprietary artifacts, raw evidence and downloaded tools remain outside source Git. This is a file-inventory check, not a comprehensive secret scan or security audit.
- The 72 selected files in the evidence index still match their recorded byte counts and SHA-256 values.

