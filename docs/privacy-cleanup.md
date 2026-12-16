# Published-history privacy cleanup

The repository owner requested removal of workstation-specific paths and personal device/field-report context from the current files and published Git history. The cleanup rewrites affected historical documentation and commit messages, removes the personal report document throughout history, and removes related private-field metadata entries. Portable checkout placeholders replace workstation locations. Public technical VM/DHU validation remains separately documented.

The complete application tree is unchanged. The original upstream baseline commit, author attribution, AGPL license and ImNoammm/Headunit Revived/Michael Reid/Material Symbols credits remain intact. Generic OS-version comments and technical source paths are not personal-device reports and are retained.

Rewritten commit IDs differ. Historical artifact source IDs and hashes in technical evidence describe the builds originally tested; they are not current branch tips. Evidence-index entries for removed personal-field artifacts have been pruned; older recorded index counts describe their historical checks, not the current sanitized count. No removed personal data is reproduced in this cleanup note.

The rewrite is pushed with an explicit expected-old-head lease to avoid overwriting unrelated remote changes. Anyone with an existing checkout should clone the cleaned repository afresh rather than merge the old branch back into it. GitHub may retain unreachable objects, cached views or copies outside the published branch history; those require separate host-side handling and are not erased by a Git force-push.
