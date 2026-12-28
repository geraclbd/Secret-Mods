# 1.3.0-preview4-p0.1 · кандидат в исходниках

Изменений геометрии и анимаций нет. Для Бога ужаса и НИЧТО проверяются UUID и однократный зачёт победы. Визуальная приёмка не проводилась.

---

# The Unseen: 20 Days — Entity Passports (`1.1.0 — Advanced Entity Expansion`, 18 Entities)

All **18 entities** use **vanilla Java `EntityModel` / `ModelRenderer`** (no GeckoLib, Fabric, or NeoForge), verified **0 UV overlaps**, **0 heap allocations in `setupAnim()`**, and dedicated fullbright `*_eyes.png` emissive render layers (except `OtherYou`, which dynamically resolves the target player's cached skin).

---

## Original 6 Entities (Retained & Enhanced)
1. **The Unseen (`theunseen:unseen`)** — `0.6F × 2.6F`, `UnseenModel` (`256×256`, `unseen_eyes.png` 22 px). Stalker/gaze entity, `Shadow Remnant` drop.
2. **The Frenzied (`theunseen:frenzied`)** — `0.75F × 2.45F`, `FrenziedModel` (`256×256`, `frenzied_eyes.png` 28 px). Sound/sight hunter, `Frenzied Claw` drop.
3. **The God of Horror (`theunseen:horror_god`)** — `2.2F × 6.5F`, `HorrorGodModel` (`256×256`, `horror_god_eyes.png` 56 px). 4-phase Day 20 boss.
4. **The Crawler (`theunseen:crawler`)** — `0.95F × 0.95F`, `CrawlerModel` (48 parts, `128×128`, `crawler_eyes.png` 14 px). Underground wall/ceiling climber.
5. **The Mimic (`theunseen:mimic`)** — `0.65F × 1.95F`, `MimicModel` (44 parts, `128×128`, `mimic_eyes.png` 38 px). Deceptive vanilla-sound stalker (no mic recording).
6. **The Watcher (`theunseen:watcher`)** — `0.70F × 3.25F`, `WatcherModel` (44 parts, `128×128`, `watcher_eyes.png` 22 px). Glass-piercing sanity-draining observer.

---

## 12 New Advanced Entity Expansion Creatures (Shared 10-State `HorrorAIState` FSM)

All 12 extend `AbstractAdvancedHorrorEntity` with distance-scaled AI tick throttling (`1t <16m`, `4t 16..48m`, `10t >48m`), `PushReaction.IGNORE`, anti-boat/minecart/cobweb/berry/name-tag guards, `HorrorDifficulty` behavioral scaling, `RayTraceContext.BlockMode.VISUAL` gaze detection, and full NBT state persistence.

### 7. The Faceless (`theunseen:faceless`)
- **Size / Model / Texture:** `0.75F × 3.95F` · `FacelessModel` (**46 parts**, `256×256` UV, `faceless.png` + `faceless_eyes.png`).
- **Day / Spawn:** Day 4+ (surface, rare weight `3`).
- **Mechanic — *Don't Look Away*:** Freezes like a statue when watched (even through window glass), remembers `homePos`, creeps closer ONLY when unobserved, retreats behind cover on early encounters if stared down (no permanent camera lock!).
- **Sounds:** `faceless_breath`, `faceless_creak`, `faceless_step`.
- **Counterplay / Damage / Testing:** Hold gaze or break line of sight behind solid walls · `theunseen.faceless_terror` · Compiled/loaded (`PASS`); interactive AI (`NOT TESTED`).

### 8. The Hollow (`theunseen:hollow`)
- **Size / Model / Texture:** `0.80F × 2.35F` · `HollowModel` (**44 parts**, `256×256` UV, `hollow.png` + `hollow_eyes.png`).
- **Day / Spawn:** Day 6+ underground (weight `4`).
- **Mechanic — *False Miner*:** Plays approaching directional pickaxe knocks behind walls (`hollow_pickaxe`) that abruptly drop to silence before flanking through caves. Never breaks player blocks.
- **Sounds:** `hollow_pickaxe`, `hollow_idle`, `hollow_attack`.
- **Counterplay / Damage / Testing:** Listen for sudden silence, crouch to reduce noise · `theunseen.hollow_strike` · Compiled/loaded (`PASS`); interactive AI (`NOT TESTED`).

### 9. The Smiling One (`theunseen:smiling_one`)
- **Size / Model / Texture:** `0.68F × 2.20F` · `SmilingOneModel` (**44 parts**, `256×256` UV, `smiling_one.png` + `smiling_one_eyes.png`).
- **Day / Spawn:** Day 8+ (weight `3`).
- **Mechanic — *The Distance*:** Uses `PlayerEncounterMemory` so stalking distance shrinks per encounter (`34m → 24m → 16m → 10m → 6m ambush`), pausing in silence before sudden sprint pursuit.
- **Sounds:** `smiling_whisper`, `smiling_lunge`.
- **Counterplay / Damage / Testing:** Keep doorways secured, prepare flashbangs on repeat encounters · `theunseen.smiling_pursuit` · Compiled/loaded (`PASS`); interactive AI (`NOT TESTED`).

### 10. The Ceiling Dweller (`theunseen:ceiling_dweller`)
- **Size / Model / Texture:** `0.95F × 0.85F` · `CeilingDwellerModel` (**49 parts**, 6 three-segment gripping limbs, `256×256` UV).
- **Day / Spawn:** Day 9+ (weight `4`).
- **Mechanic:** Real `ClimberPathNavigator` + solid surface-normal checks (`FACE_FLOOR..FACE_EAST`, **NO fake flight**). `CeilingDwellerRenderer` rotates model to match clinging surface. Bright light (`>= 13`) forces it off the ceiling.
- **Sounds:** `ceiling_scrape`, `ceiling_click`, `ceiling_drop`.
- **Counterplay / Damage / Testing:** Light ceilings & doorways · `theunseen.ceiling_ambush` · Compiled/loaded (`PASS`); interactive climbing (`NOT TESTED`).

### 11. The Sleepless (`theunseen:sleepless`)
- **Size / Model / Texture:** `0.72F × 2.55F` · `SleeplessModel` (**41 parts**, `256×256` UV).
- **Day / Spawn:** Day 10+ (weight `2`) & inside `FalseAwakeningManager`.
- **Mechanic — *False Awakening*:** Sleep interception (cooldown-gated) moves player to a warped shelter copy inside `theunseen:nightmare_realm` (`X = -600 - slot*160`, original base untouched!). Ignite 3 Soul Lantern anchors to wake up cleanly.
- **Sounds:** `sleepless_twitch`, `sleepless_awake`.
- **Counterplay / Damage / Testing:** Find and activate all 3 resonance lanterns; logout/death recovery via `SavedReturnPosition` · `theunseen.sleepless_nightmare` · Compiled/loaded (`PASS`); interactive dream sequence (`NOT TESTED`).

### 12. The Rootborn (`theunseen:rootborn`)
- **Size / Model / Texture:** `0.95F × 3.45F` · `RootbornModel` (**59 parts**, bark ridges + foliage tufts, `256×256` UV).
- **Day / Spawn:** Day 11+, Forest & Taiga biomes (weight `4`).
- **Mechanic — *The Moving Forest*:** Freezes in tree-disguise pose (`setSpecialFlag(1)`) when watched; shifts closer unobserved and sends temporary `ILLUSION_SHADOW_TREES` visual cues (never moves real trees).
- **Sounds:** `rootborn_snap`, `rootborn_creak`.
- **Counterplay / Damage / Testing:** Watch moving silhouettes between trunks · `theunseen.rootborn_snare` · Compiled/loaded (`PASS`); interactive AI (`NOT TESTED`).

### 13. The Thousand Eyes (`theunseen:thousand_eyes`)
- **Size / Model / Texture:** `0.90F × 3.20F` · `ThousandEyesModel` (**56 parts**, 18 independently rotating eye nodes, `256×256` UV).
- **Day / Spawn:** Day 12+ (weight `2`).
- **Mechanic — *Everything Watches*:** Sustained gaze drains Sanity and triggers `WorldIllusionPacket(ILLUSION_EYES)` projecting eyes onto surfaces (`illusion_eye.png` billboard); walking within `3.5m` dispels them.
- **Sounds:** `thousand_eyes_hum`, `thousand_eyes_blink`.
- **Counterplay / Damage / Testing:** Break eye contact, approach illusion eyes to dispel · `theunseen.thousand_eyes_gaze` · Compiled/loaded (`PASS`); interactive VFX (`NOT TESTED`).

### 14. The Error (`theunseen:error_entity`)
- **Size / Model / Texture:** `0.78F × 2.50F` · `ErrorModel` (**43 parts**, fractured dual heads + floating shards, `256×256` UV).
- **Day / Spawn:** Day 13+ (weight `2`).
- **Mechanic — *Reality Corruption* (100% in-game safe):** Sends `ILLUSION_FALSE_BLOCKS`, `ILLUSION_LIGHT_DIM`, and photosensitivity-respecting damped glitch cues. **Zero OS/file/save access.**
- **Sounds:** `error_glitch`, `error_corrupt`.
- **Counterplay / Damage / Testing:** Enable Photosensitivity Safe Mode or Visual Distortions toggle if desired · `theunseen.error_corruption` · Compiled/loaded (`PASS`); interactive VFX (`NOT TESTED`).

### 15. The Weeping Mother (`theunseen:weeping_mother`)
- **Size / Model / Texture:** `0.68F × 2.75F` · `WeepingMotherModel` (**40 parts**, layered hair curtains + veiled gown, `256×256` UV).
- **Day / Spawn:** Day 14+ (weight `2`).
- **Mechanic — *Follow the Cry*:** Spatial 3D Mono sobbing lures exploration, abruptly cuts to silence (`weeping_sob_stop`) when approached, and hunts if cornered. Reacts to doors & voicechat.
- **Sounds:** `weeping_cry`, `weeping_sob_stop`.
- **Counterplay / Damage / Testing:** Back away when crying stops · `theunseen.weeping_grasp` · Compiled/loaded (`PASS`); interactive AI (`NOT TESTED`).

### 16. The Colossus (`theunseen:colossus`)
- **Size / Model / Texture:** `4.50F × 14.0F` hitbox (**rendered 3.0× → ~40 blocks tall**) · `ColossusModel` (**45 parts**, `512×512` UV).
- **Day / Spawn:** Day 17+ horizon events only (`canNaturalSpawn = false`, spawned in **already-loaded chunks only**).
- **Mechanic — *Something Beyond the Forest*:** Walks tangentially across the horizon emitting deep horn + heavy footstep tremors (`CUE_COLOSSUS_TREMOR`, respects `disableCameraShake`). Zero block destruction, zero chunk loading.
- **Sounds:** `colossus_horn`, `colossus_step`.
- **Counterplay / Damage / Testing:** Unkillable distant omen · None · Compiled/loaded (`PASS`); horizon visual (`NOT TESTED`).

### 17. The Other You (`theunseen:other_you`)
- **Size / Model / Texture:** `0.60F × 1.80F` · `OtherYouModel` (**12 parts**, `64×64` player-skin compatible + unfolding horror jaw & claws).
- **Day / Spawn:** Secret encounters / `/unseen spawn other_you`.
- **Mechanic — *You Are Not Alone*:** Resolves target player's cached skin via `NetworkPlayerInfo` (safe `DefaultPlayerSkin` fallback), copies cosmetic held/armor stacks with **`0.0F` drop chance** (never duplicates items!), replays bounded recent route (`MAX_ROUTE_SAMPLES = 16`), transforms smoothly when approached.
- **Sounds:** `other_you_shift`.
- **Counterplay / Damage / Testing:** Keep distance or strike first · `theunseen.other_you_betrayal` · Compiled/loaded (`PASS`); interactive skin/replay (`NOT TESTED`).

### 18. The Nothing (`theunseen:the_nothing`) — **Secret Day 21 Final Boss**
- **Size / Model / Texture:** `1.40F × 4.20F` · `NothingModel` (**64 parts**, void heart + 24 orbiting shadow ring fragments, `256×256` UV).
- **Day / Spawn:** Secret Day 21 (`THE DAY THAT NEVER ENDS`) or `/unseen spawn the_nothing`.
- **Mechanic — *Absolute Silence*:** 3 distinct phases (`Silence & Observation` 100–65% HP, `Formless Fracture` 65–30% HP, `Event Horizon` <30% HP) with purple `ServerBossInfo`, shadow blinks, and temporary non-persistent ambient audio dampening (never changes saved `GameSettings`). Defeating triggers **Secret Ending IV — Beyond the Endless Day** and restores dawn.
- **Sounds:** `ambient_day21_void`, `music_nothing_boss`, `god_hurt`, `god_death`.
- **Counterplay / Damage / Testing:** Watch boss bar phase shifts & stay mobile · `theunseen.nothing_void` · Compiled/loaded (`PASS`); interactive boss fight (`NOT TESTED`).

---

## Project NIGHTFALL — Creature Weakness Matrix (`CreatureWeaknessEngine`)

| Creature | Vulnerable Ammo / Weapon | Multiplier / Effect | Standard Ammo Penalty | Gunfire Alert Reaction |
|---|---|---|---|---|
| **Unseen** | UV Rounds | `1.55×` + Slow II + Glowing | `0.65×` | Investigates gunfire radius |
| **Frenzied** | Standard / AP | `1.30×` + Slow II | `1.00×` | `alertSoundNearby(r)` rush |
| **Crawler / Ceiling Dweller** | EMP / UV / AP | `1.30×` + Slow III | `1.00×` | `alertSoundNearby(r * 0.85)` |
| **Faceless** | Anti-Paranormal / EMP | `1.35×` | `0.50×` | `onNoiseHeard` FSM |
| **Hollow** | Silver / AP / Standard | `1.35×` | `1.35×` | `onNoiseHeard` FSM |
| **Rootborn** | Energy / UV | `1.50×` + Ignite (3 s) | `0.70×` | `onNoiseHeard` FSM |
| **Error** | EMP | `1.65×` + Slow III | `0.55×` | `onNoiseHeard` FSM |
| **Thousand Eyes** | UV / Energy | `1.45×` + Blindness + `RETREATING` | `1.00×` | `onNoiseHeard` FSM |
| **Colossus** | `NF-X01 Oblivion` / `NF-X02 Voidbreaker` only | `0.25×` | `0.00×` (immune msg) | `onNoiseHeard` FSM |
| **Horror God** | Anti-Paranormal (`1.40×`) / Void Energy (`1.25×`) | High dmg | `0.45×` | Combat aggro |
| **The Nothing** | Void Energy (`1.60×`) / Anti-Paranormal (`1.10×`) | Phase damage | `0.25×` (resist msg) | Boss aggro |
