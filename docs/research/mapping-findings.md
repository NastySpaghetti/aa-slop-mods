# Mapping investigation

Targets: 17.6.663454 / 176663454, Android 12L+ arm64 variant, base SHA-256 `fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc`; and 18.2.664624 / 182664624, base SHA-256 `978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934`.

Static evidence is not runtime verification. Original source says 17.6 without specifying the full build; this acquired 17.6 artifact matches its flag symbols, but the complete original symbol inventory still needs validation.

| Logical operation | Original | New observation | Status |
| --- | --- | --- | --- |
| Phenotype access | `wck.fE(): Object`, `wck.fF(Context): Object`; field `b: String` | `xgs.ew(): Object`, `xgs.ex(Context): Object`; field `b: String` | Structurally checked using REA class inventories and offline code |
| Package-filter protobuf | `absk`, has-bits `b`, mode `c` | `acsy`, equivalent normalized class structure | Candidate pending targeted validation |
| Density selection | `fyq.e(DrawingSpec,jkr): int` | `$AdjustNumericDeviceStateItemByPercentageParamsFactory.v(DrawingSpec,klj): int` | Offline call-flow observation; raw DEX owner still to confirm |
| Sensor conversion | `fyq.f(int,abpy): CarSensorEvent` | Same factory's `x(int,acqn): CarSensorEvent` | Offline switch matches sensor cases; raw DEX owner still to confirm |
| Secondary sensor conversion | `qtd.n(int,abpy)` | `rwg.n(int,acqn)` | Candidate from code and signature |
| Rail click category | `nkf.g` corresponds to `RECENT` at ordinal 6 | `omw.f` corresponds to `RECENT` at ordinal 5; category set changed | Explicit semantic adaptation required |
| Empty rail item | `kfn.h(): nne` | `kfn`'s bitmap helpers map to `lgm`, but its rail helper moved elsewhere | Unresolved; class-wide renaming is insufficient |

REA evidence:

- 17.6 `wck` inventory: `ev_e103f008e5a87b9e3adb2979d7a24ab58fe77c2c5060c63bd6cb1853ab826d42`.
- 18.2 `wck` inventory: `ev_b09acb11cfef3ef3332ec4ccc2b54ca92ae9ebf122d4bf8109f37acdd5665d3e`. This is now an unrelated class, with no `fE`/`fF` methods or flag fields.
- 18.2 `xgs` inventory: `ev_30189391e2a0e396ff33e868f3a77e00dbd9f7d53839680822d5bd7ab3eedd62`.

The original `hookAllMethods` registrations can return an empty set on the wrong class without throwing. Therefore logging an override count after those calls does not establish that any flag hooks were installed. The compatibility installer must require nonempty, exact registrations.

## Offline discovery helper

`scripts/class_candidates.py` ranks normalized Java-token/string similarity for original class literals. It produced 63 candidate rows for this pair of artifacts. It does not generate or approve a runtime profile. Several rows are deliberately ambiguous or incomplete, including protobufs with identical shapes and static helpers split across owners.

JADX 1.5.7 full offline exports finished with 238 errors for 17.6 and 263 for 18.2; output is partial and specific method bodies may require REA smali fallback. Decompiled display owners can differ from raw DEX names. Do not copy these exports into Git or assume an unresolved text search establishes absence.

The script, sanitized mapping findings, and exact artifact identities are tracked. Full decompilation and generated candidate lists remain local outside Git.
