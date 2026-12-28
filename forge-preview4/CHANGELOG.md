# 1.3.0-preview4-p0.1 · кандидат в исходниках

У кампании появился отдельный счётчик. Устранён серверный вызов удаления животных. Добавлены проверки переходов финала и возврата игроков, дополнительные источники брони и согласие на голос для каждого подключения.

---

# The Unseen: 20 Days — Changelog

## `[1.1.0]` — *NIGHTFALL Weapon Overhaul 2.0* (2026-12-24)

### Overhauled
- **9 Articulated Vanilla Java 3D Weapon Models (`AbstractNightfallWeaponModel` + `NightfallWeaponModels`):** Replaced static JSON weapons with pure `ModelRenderer` + `ItemStackTileEntityRenderer` (`builtin/entity`, zero GeckoLib/Fabric/NeoForge): `nf9` (`44` boxes, `128×128`), `nf12` (`56`, `128×128`), `nf74` (`55`, `128×128`), `nf416` (`59`, `128×128`), `nf90` (`45`, `128×128`), `nf308` (`62`, `256×256`), `nf249` (`58`, `256×256`), `nfx01` (`56`, `256×256`), `nfx02` (`64`, `256×256`). Zero UV overlaps, full-bright `*_emissive.png` masks, moving `boltOrSlide`/`magazine`/`trigger`/`feedCover`/`energyCore`, and 8 toggleable 3D attachment groups.
- **Two-Handed FPS & TP Animations (`NightfallAnimController`, zero allocs):** 9 archetype-specific reload/bolt/pump/sprint/inspect/jam/unjam/melee curves, look-sway inertia, camera pitch recoil, Steve/Alex skin-textured forearm `ModelRenderer`s anchored to `rHand`/`lHand`, and `CROSSBOW_HOLD` third-person stance.
- **Server-Authoritative Reload State Machine (`NightfallWeaponServerHandler`):** Strictly blocks firing during active reload, ticks reloads on server, safely cancels on swap/drop/death/logout/melee with zero ammo duping, refunds remaining rounds on ammo-type change, and clamps `NightfallEffectCuePacket` parameters.
- **Audio Overhaul (+21 Events / 39 New Mono Vorbis OGGs):** 9 dedicated 3-variation fire sounds (`gun_nf9`..`gun_nfx02`) + 12 foley/impact events (`gun_reload_*`, `gun_mode_switch`, `gun_inspect`, `gun_bolt_cycle`, `gun_jam`, `gun_impact_*`). Totals: `110` events / `140` OGGs (`129` Mono + `11` Stereo).
- **Tactical HUD 2.0 & Config:** Compact `148×48` panel with high-contrast dark-slate `|SEMI`/`|AUTO` badge, cached reserve ammo, reload progress bar, heat/durability bars, hitmarker X (normal/weakness), sniper scope reticle, 4 crosshair styles (`DYNAMIC`, `DOT`, `TACTICAL`, `MINIMAL`), and `NIGHTFALL_VFX_LEVEL` (`FULL|REDUCED|MINIMAL`) exposed in `UnseenConfigScreen`.
- **Dedicated-Server Isolation:** `ClientNightfallBootstrap` isolates `setISTER` strictly on `Dist.CLIENT` via `DistExecutor`.
- **Automated Live Verification (`NightfallQaHarness`):** Inert unless `-Dtheunseen.qaCapture=true`; captured 23 in-game screenshots (`docs/screenshots/`) and verified live firing, reload locking, and `FrenziedEntity` combat damage.

### Fixed (QA Cycles 1–3)
- Removed redundant `ms.scale(0.0625F)` in `AbstractNightfallWeaponModel.render()` (in MC `1.16.5`, `ModelRenderer.compile()` already scales voxels by `0.0625F`); recalibrated FP/TP/GUI/Workbench/forearm scales so weapons render at true crisp proportions.
- Fixed framebuffer alpha corruption & hard oval cutout in `ClientHorrorEvents.renderTexturedVignette` by disabling `GL_ALPHA_TEST` and using `blendFuncSeparate(SRC_ALPHA, ONE_MINUS_SRC_ALPHA, ZERO, ONE)`.
- Regenerated `vignette_blood.png` & `vignette_frost.png` as smooth feathered edge gradients (removed starburst artifacts).
- Replaced oversized `pr.renderRightHand()` FP arms with sleek skin-textured forearm `ModelRenderer`s; raised FP weapon above bottom-right HUD.
- Fixed `NightfallHudRenderer` `SEMI`/`AUTO` badge contrast and width overlap with `NF-X02 Voidbreaker`.
- Fixed `NightfallWorkbenchScreen` depth/lighting/Z-flip and added gentle `±28°` 3/4 side oscillation so the weapon never rotates edge-on.

## `[1.1.0]` — *Project NIGHTFALL* (2026-12-23)

### Hotfix — Live TLauncher Crash (`IllegalStateException: Already building!`)
- Fixed `ClientIllusionRenderer`: pre-scans active pool for `hasEyes` / `hasSolids` before starting any `BufferBuilder` pass and calls `end()` + `discard()` in `finally` (in MC `1.16.5`, bare `BufferBuilder.discard()` leaves `building == true`, poisoning `Tessellator` and crashing `HorrorPostProcessor` and `IngameGui`).
- Applied the same `abortIfBuilding()` (`end()` + `discard()`) fix to `UnseenSkyRenderer`, plus defensive `try/finally` guards in `HorrorPostProcessor.applyPostProcessing` and `NightfallWeaponRenderer.renderMuzzleFlash`.
- Removed unused `InSize` / `Time` uniforms and `oneTexel` varying from `horror_glitch.json`, `horror_glitch.vsh`, and `horror_glitch.fsh` to eliminate `ShaderInstance` warnings.

### Added (Full Fictional Tactical Arsenal, Armor, Gadgets & Military Sites)
- **9 Fictional Weapons (`forge:separate-perspective`):** `NF-9 Guardian` (`56` el.), `NF-12 Reaper` (`60` el.), `NF-74 Hunter` (`66` el.), `NF-416 Spectre` (`69` el.), `NF-90 Phantom` (`57` el.), `NF-308 Sentinel` (`75` el.), `NF-249 Cerberus` (`69` el.), `NF-X01 Oblivion` (`81` el.), `NF-X02 Voidbreaker` (`83` el.) with `64×64` metallic atlases, polished `32×32` 2D icons, 12 client animations + muzzle flash, server-authoritative NBT state, overheat/wear jams, and `CreatureWeaknessEngine`.
- **8 Fictional Ammo Types & 8 Attachments:** Zero real-world recipes; 4 NBT slots (`OPTIC`, `BARREL`, `MAGAZINE`, `CORE`) with `NIGHTFALL Workbench` 3D rotating preview, live stat calculation, round-robin cycling, and field repair.
- **7 Tactical Grenades:** `FRAG` (safe default `Explosion.Mode.NONE`), `FLASHBANG`, `SMOKE`, `UV`, `EMP`, `STASIS`, `VOID`.
- **4 Custom 3D Armor Sets (`MK-I`..`MK-IV`):** `NightfallArmorModel` + unique `64×64` layer 1/2 textures, sculpted 2D icons, full-set bonuses, MK-III sanity-drain resistance (`−60%`), MK-IV `ExoEnergy` & `[G]` Exo Pulse.
- **14 Functional Gadgets & 2 Blocks:** NV goggles, thermal visor, paranormal detector, UV/tactical flashlights, tactical radio, motion sensor, portable radar, medkit, protective goggles, gas mask, entity scanner, 27-slot tactical backpack (blocks nesting), `protective_beacon`, and `nightfall_workbench`.
- **7 Military Structures & Loot Tables:** `nightfall_outpost`, `nightfall_armory`, `nightfall_research_complex`, `nightfall_secret_lab`, `nightfall_command_center`, `nightfall_supply_drop`, `nightfall_final_bunker` + 16 fictional recipes + `/unseen nightfall kit <tier1|tier2|tier3|tier4>`.
- **16 Real Mojang-Sourced Mono `.ogg` Sounds:** Mastered via `ffmpeg loudnorm`; total now `101` OGGs / `89` events.
- **Localization & Docs:** Expanded `en_us.json` and `ru_ru.json` to **`695 / 695`** keys (100% parity); added `WEAPON-PASSPORTS.md` & `ARMOR-PASSPORTS.md`.

### Fixed (QA Cycles 1–3)
- Added `ModNetworking.sendToServer(Object)`; changed `NightfallProjectileEntity` superclass from protected `ProjectileEntity` to `ThrowableEntity`.
- Replaced 1.17+ `ParticleTypes.ELECTRIC_SPARK` with `ParticleTypes.SOUL_FIRE_FLAME` and `Blocks.DEEPSLATE_TILES` with `Blocks.POLISHED_BASALT`.
- Isolated `NightfallWorkbenchBlock` & `NightfallGadgetItem` through `ClientPacketBridge` (zero direct client imports in common logic).
- Fixed `NightfallWorkbenchScreen` to round-robin all attachments per slot (filtering to owned modules in Survival) and display installed labels.
- Fixed `SEMI` fire mode in `NightfallClientEvents` to trigger strictly on fresh click edge (`attackDown && !wasAttackDown`).
- Added remaining-round ammo refund when switching magazine ammo types; added `NightfallProjectileEntity.ACTIVE_COUNT.set(0)` in `clearAll()`.
- Cached steady-state HUD strings in `NightfallHudRenderer` for zero per-frame String allocations.
- Added 16 missing `message.theunseen.nf_*`, `weakness.theunseen.*`, and `death.attack.theunseen.nightfall_shot*` keys.
- Redrew all 16 armor 2D icons and 9 weapon 2D silhouettes for crisp recognizable shapes.

### Changed
- `ModNetworking.PROTOCOL_VERSION` bumped to `"6"`.

## `[1.1.0]` — *Advanced Entity Expansion* (2026-12-23)

### Added (12 New Entities + AI + Secret Day 21 + 20 Events)
- **Shared AI Framework (`com.theunseen.entity.ai`):** 10-state `HorrorAIState` FSM, `PlayerEncounterMemory` (UUID-only bounded route/encounter/habit memory persisted to NBT), and `AbstractAdvancedHorrorEntity` with distance-scaled tick throttling (`1t/4t/10t`), visual raycast gaze checks, cover/light analysis, and anti-cheese guards.
- **4 Behavioral Difficulty Modes (`HorrorDifficulty`):** `ATMOSPHERIC`, `NORMAL`, `NIGHTMARE`, `UNSEEN` (backward-compatible aliases `MILD`/`STANDARD`). Changes patience, hearing radius, stalking aggression, synergy chance, secret event chance, and cooldowns.
- **12 New Horror Entities** (all vanilla Java `EntityModel`/`ModelRenderer`, 0 UV overlaps, 0 `setupAnim()` allocations, emissive `*_eyes.png` layers, spawn eggs, loot tables, advancements):
  - `The Faceless` (`46` parts, *Don't Look Away*), `The Hollow` (`44` parts, *False Miner*), `The Smiling One` (`44` parts, *The Distance*), `The Ceiling Dweller` (`49` parts, 6-limb solid-surface climber), `The Sleepless` (`41` parts, *False Awakening* warped shelter copy in `theunseen:nightmare_realm`), `The Rootborn` (`59` parts, *The Moving Forest*), `The Thousand Eyes` (`56` parts, 18 independent eyes + *Everything Watches* billboards), `The Error` (`43` parts, 100% safe in-game *Reality Corruption*), `The Weeping Mother` (`40` parts, *Follow the Cry*), `The Colossus` (`45` parts, `512×512` UV, `3.0×` rendered horizon titan), `The Other You` (`12` parts, `64×64` player-skin compatible + unfolding jaw/claws, zero item duping), `The Nothing` (`64` parts, 3-phase Secret Day 21 boss with *Absolute Silence*).
- **Cross-Entity Synergy (`EntitySynergyDirector`):** 5 rare joint events (Watcher+Unseen, Hollow+Ceiling Dweller, Faceless→Smiling One, Error→Nothing, Colossus Herald).
- **20 Atmospheric Paranormal Events (`ParanormalEventDirector`):** Formal registry with conditions, cooldowns, durations, and safe teardown.
- **Secret Day 21 (`Day21EndlessDirector`):** *THE DAY THAT NEVER ENDS* twilight lock, `CUE_DAY21_SKY`, `NothingEntity` boss fight, and **Secret Ending IV — Beyond the Endless Day**.
- **Temporary World Illusions (`WorldIllusionPacket` + `ClientIllusionRenderer`):** Pooled zero-alloc rendering for `ILLUSION_EYES`, `ILLUSION_FALSE_BLOCKS`, `ILLUSION_SHADOW_TREES`, and `ILLUSION_LIGHT_DIM`.
- **26 New Mastered Real Mojang `.ogg` Sounds:** Total now **85 Vorbis OGGs** across **73 sound events** (74 Mono 3D + 11 Stereo non-positional).
- **Advancements, Journal & Localization:** 6 new advancements, Horror Journal expanded to 18 entities + Day 21 + 4 Endings (`SyncJournalPacket` extended with `advancedUnlockedMask`), `en_us.json` and `ru_ru.json` expanded to **535 keys each** (100% parity).
- **Commands:** `/unseen event <1..20>`, `/unseen day21`, `/unseen false_awakening`, `/unseen difficulty <mode>`, and `/unseen spawn` covering all 15 expansion/new entities.

### Fixed
- Removed invalid `@Override` of `getMaxDeathRotation()` from `AbstractAdvancedHorrorEntity` (Forge `1.16.5` defines `getFlipDegrees` on `LivingRenderer`, not `Entity`).
- Earlier `1.1.0 — The Awakening` fixes preserved: Mixin `@Accessor` replacement for reflection, Cycle 1 compile fixes, Cycle 2 eye mask enrichment, `UnseenWorldLoadScreen` zero-alloc cache, and 7-viewport responsive menu fixes.

### Changed
- `ModNetworking.PROTOCOL_VERSION` bumped from `"4"` to `"5"`.
- `HorrorWorldData.CURRENT_DATA_VERSION` bumped from `2` to `3` (backward-compatible with `v1`/`v2` saves).
