# The Unseen: 20 Days — Performance Report (`1.1.0 — NIGHTFALL Weapon Overhaul 2.0`)

## Verified Static Optimizations
- **Zero Per-Frame Heap Allocations in `NightfallAnimController.solve()`:** Writes all root/hand animation offsets directly into reusable static `NightfallAnimController.POSE`.
- **Zero Per-Frame Heap Allocations in `NightfallHudRenderer`:** Pre-cached `AMMO_KEYS`/`WEAPON_KEYS` arrays, shared `StringBuilder`, and cached `lastAmmoStr`, `lastReserveStr`, `lastCondStr`, `lastExoStr` updated only on integer value change; inventory reserve scan throttled to every `8` ticks or ammo-type switch.
- **Zero Per-Frame Heap Allocations in `setupAnim()`:** Verified across all **18** vanilla Java `EntityModel` classes.
- **Zero Per-Frame Heap Allocations in `ClientIllusionRenderer`:** Pooled buffer (`POOL_SIZE = 48`).
- **Bounded Active Projectiles (`MAX_ACTIVE_NIGHTFALL_PROJECTILES`):** Default `64` (configurable `8..256`), tracked by `NightfallProjectileEntity.ACTIVE_COUNT` and reset on `clearAll()`.
- **Configurable VFX Level (`NIGHTFALL_VFX_LEVEL`):** `FULL`, `REDUCED` (scaled muzzle flash, lighter effects), or `MINIMAL` (disables muzzle flash & light pulse).
- **Audio Spatialization Efficiency:** `129` positional `.ogg` sounds (including all `gun_*` weapon fire, reload, foley & impact variations) encoded in **Mono Vorbis**; `11` non-positional ambient/UI/music tracks in **Stereo Vorbis**.
- **Gradle Windows Reliability:** `--no-watch-fs` eliminates Gradle `7.3.3` daemon stalls on Windows (`clean build` completes in `19s`).

## Measured Dev Verification Times
- **Final `clean build`:** `19s` (`12/12` tasks)
- **Dedicated `runServer`:** `Done (4.780s)!` (`42.5s` wall time)
- **Live `runClient` QA Capture (23 PNGs + 4 combat tests):** `1m36s–1m49s`

## Live Profiling (`NOT TESTED`)
Sustained FPS under heavy automatic fire/particle spam, server TPS with 64 concurrent projectiles, GC pause timing, and chunk generation latency were **not** profiled in this session (`NOT TESTED`).
