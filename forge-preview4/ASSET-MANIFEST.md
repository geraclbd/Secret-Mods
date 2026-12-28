# The Unseen: 20 Days — Asset Manifest (`1.1.0 — NIGHTFALL Weapon Overhaul 2.0`)

## Summary (Final Audited Build)
- **Sound Events (`sounds.json`):** 110 (+21 Overhaul 2.0 weapon/foley events)
- **Audio Files (`.ogg`, Vorbis):** 140 (129 Mono 3D + 11 Stereo non-positional; 0 missing, 0 corrupt, all `gun_*.ogg` verified Mono)
- **PNG Textures:** 200 (0 corrupt; includes 9 × `128×128`/`256×256` zero-overlap articulated weapon atlases + 9 × `*_emissive.png` glow masks, feathered `vignette_blood.png`/`vignette_frost.png`, armor layers, icons, entities, blocks, UI)
- **JSON Resources:** 273 (0 syntax errors; all 9 `models/item/nf*.json` migrated to `builtin/entity` ISTER roots, legacy `*_2d.json`/`*_3d.json` removed)
- **Localization Keys:** `en_us.json` = **698**, `ru_ru.json` = **698** (100% parity)
- **Verified In-Game Screenshots:** 23 PNGs in `docs/screenshots/`

## Nightfall Weapon Overhaul 2.0 Audio Events (+21 Events, 39 New Real Mojang-Sourced Mono Vorbis OGGs)
- **9 Dedicated 3-Variation Fire Events:** `gun_nf9`, `gun_nf12`, `gun_nf74`, `gun_nf416`, `gun_nf90`, `gun_nf308`, `gun_nf249`, `gun_nfx01`, `gun_nfx02`
- **12 Foley & Impact Events:** `gun_reload_pistol`, `gun_reload_shotgun`, `gun_reload_rifle`, `gun_reload_heavy`, `gun_reload_energy`, `gun_reload_done`, `gun_mode_switch`, `gun_inspect`, `gun_bolt_cycle`, `gun_jam`, `gun_impact_flesh`, `gun_impact_stone`

## Previous Project NIGHTFALL v1 Audio Files (16 Mono Vorbis)
`gun_pistol.ogg`, `gun_shotgun.ogg`, `gun_rifle.ogg`, `gun_smg.ogg`, `gun_sniper.ogg`, `gun_lmg.ogg`, `gun_oblivion.ogg`, `gun_voidbreaker.ogg`, `gun_suppressed.ogg`, `gun_reload.ogg`, `gun_dryfire.ogg`, `grenade_pin.ogg`, `grenade_frag.ogg`, `grenade_flash.ogg`, `grenade_emp.ogg`, `detector_ping.ogg`

---

## Previous Entity Expansion Summary (`1.1.0 — Advanced Entity Expansion`)

## Audio Files (`.ogg`)
| File | Codec | Channels | Sample Rate | Duration | Bytes |
|---|---|---|---|---|---|
| `ambient_blood_moon.ogg` | vorbis | Stereo | 44100 Hz | 104.00s | 1,041,679 |
| `ambient_day21_void.ogg` | vorbis | Stereo | 44100 Hz | 6.40s | 45,770 |
| `ambient_deep_paranoia.ogg` | vorbis | Stereo | 44100 Hz | 98.00s | 1,235,742 |
| `ambient_eye_moon.ogg` | vorbis | Stereo | 44100 Hz | 106.00s | 1,181,242 |
| `ambient_nightmare_realm.ogg` | vorbis | Stereo | 44100 Hz | 110.00s | 1,110,645 |
| `ambient_radio_tower.ogg` | vorbis | Mono | 44100 Hz | 3.60s | 27,745 |
| `ambient_structure_creak.ogg` | vorbis | Mono | 44100 Hz | 2.80s | 20,638 |
| `ceiling_click.ogg` | vorbis | Mono | 44100 Hz | 0.98s | 11,162 |
| `ceiling_drop.ogg` | vorbis | Mono | 44100 Hz | 1.96s | 16,812 |
| `ceiling_scrape.ogg` | vorbis | Mono | 44100 Hz | 0.69s | 10,574 |
| `colossus_horn.ogg` | vorbis | Mono | 44100 Hz | 33.80s | 132,300 |
| `colossus_step.ogg` | vorbis | Mono | 44100 Hz | 6.90s | 28,623 |
| `crawler_ambush.ogg` | vorbis | Mono | 44100 Hz | 1.50s | 14,432 |
| `crawler_crawl.ogg` | vorbis | Mono | 44100 Hz | 0.74s | 13,779 |
| `crawler_death.ogg` | vorbis | Mono | 44100 Hz | 1.90s | 16,867 |
| `crawler_hurt.ogg` | vorbis | Mono | 44100 Hz | 0.80s | 10,843 |
| `crawler_idle.ogg` | vorbis | Mono | 44100 Hz | 1.21s | 12,179 |
| `cursed_disc_day1.ogg` | vorbis | Mono | 44100 Hz | 82.00s | 633,964 |
| `cursed_disc_day15.ogg` | vorbis | Mono | 44100 Hz | 90.00s | 1,026,865 |
| `cursed_disc_mine.ogg` | vorbis | Mono | 44100 Hz | 86.00s | 1,032,039 |
| `error_corrupt.ogg` | vorbis | Mono | 44100 Hz | 1.74s | 15,708 |
| `error_glitch.ogg` | vorbis | Mono | 44100 Hz | 16.90s | 155,608 |
| `eye_activate.ogg` | vorbis | Mono | 44100 Hz | 4.20s | 31,678 |
| `faceless_breath.ogg` | vorbis | Mono | 44100 Hz | 1.69s | 12,881 |
| `faceless_creak.ogg` | vorbis | Mono | 44100 Hz | 29.50s | 66,112 |
| `faceless_step.ogg` | vorbis | Mono | 44100 Hz | 1.11s | 9,902 |
| `flashbang_blast.ogg` | vorbis | Mono | 44100 Hz | 2.40s | 32,382 |
| `footstep_anomaly_1.ogg` | vorbis | Mono | 44100 Hz | 1.24s | 20,788 |
| `footstep_anomaly_2.ogg` | vorbis | Mono | 44100 Hz | 1.00s | 13,847 |
| `footstep_anomaly_3.ogg` | vorbis | Mono | 44100 Hz | 1.19s | 17,566 |
| `footstep_anomaly_4.ogg` | vorbis | Mono | 44100 Hz | 1.34s | 16,380 |
| `frenzied_dash.ogg` | vorbis | Mono | 44100 Hz | 1.90s | 16,393 |
| `frenzied_idle_1.ogg` | vorbis | Mono | 44100 Hz | 3.09s | 29,536 |
| `frenzied_idle_2.ogg` | vorbis | Mono | 44100 Hz | 3.01s | 32,610 |
| `frenzied_idle_3.ogg` | vorbis | Mono | 44100 Hz | 3.10s | 33,930 |
| `frenzied_shriek_1.ogg` | vorbis | Mono | 44100 Hz | 2.90s | 32,092 |
| `frenzied_shriek_2.ogg` | vorbis | Mono | 44100 Hz | 2.90s | 34,235 |
| `frenzied_shriek_3.ogg` | vorbis | Mono | 44100 Hz | 2.90s | 32,922 |
| `god_ambient.ogg` | vorbis | Mono | 44100 Hz | 5.20s | 28,578 |
| `god_death.ogg` | vorbis | Mono | 44100 Hz | 5.00s | 33,833 |
| `god_hurt.ogg` | vorbis | Mono | 44100 Hz | 1.65s | 13,811 |
| `god_roar_1.ogg` | vorbis | Mono | 44100 Hz | 4.90s | 62,819 |
| `god_roar_2.ogg` | vorbis | Mono | 44100 Hz | 4.90s | 57,096 |
| `heartbeat.ogg` | vorbis | Stereo | 44100 Hz | 1.50s | 10,785 |
| `hollow_attack.ogg` | vorbis | Mono | 44100 Hz | 3.20s | 21,092 |
| `hollow_idle.ogg` | vorbis | Mono | 44100 Hz | 0.96s | 8,801 |
| `hollow_pickaxe.ogg` | vorbis | Mono | 44100 Hz | 0.75s | 8,965 |
| `journal_page.ogg` | vorbis | Mono | 44100 Hz | 0.70s | 10,280 |
| `mimic_death.ogg` | vorbis | Mono | 44100 Hz | 2.50s | 21,250 |
| `mimic_hurt.ogg` | vorbis | Mono | 44100 Hz | 1.00s | 11,786 |
| `mimic_lure.ogg` | vorbis | Mono | 44100 Hz | 0.79s | 10,445 |
| `mimic_reveal.ogg` | vorbis | Mono | 44100 Hz | 1.78s | 17,458 |
| `music_horror_god_boss.ogg` | vorbis | Stereo | 44100 Hz | 20.00s | 148,046 |
| `music_nothing_boss.ogg` | vorbis | Stereo | 44100 Hz | 26.50s | 220,856 |
| `music_pursuit.ogg` | vorbis | Stereo | 44100 Hz | 10.50s | 77,937 |
| `other_you_shift.ogg` | vorbis | Mono | 44100 Hz | 1.75s | 14,686 |
| `radio_static_1.ogg` | vorbis | Mono | 44100 Hz | 1.50s | 21,066 |
| `radio_static_2.ogg` | vorbis | Mono | 44100 Hz | 1.50s | 22,698 |
| `radio_static_3.ogg` | vorbis | Mono | 44100 Hz | 1.50s | 23,645 |
| `ritual_complete.ogg` | vorbis | Mono | 44100 Hz | 3.50s | 29,206 |
| `rootborn_creak.ogg` | vorbis | Mono | 44100 Hz | 13.60s | 52,576 |
| `rootborn_snap.ogg` | vorbis | Mono | 44100 Hz | 0.94s | 8,730 |
| `salt_burn.ogg` | vorbis | Mono | 44100 Hz | 1.06s | 20,306 |
| `screamer.ogg` | vorbis | Stereo | 44100 Hz | 2.40s | 25,567 |
| `sleepless_awake.ogg` | vorbis | Mono | 44100 Hz | 2.05s | 15,847 |
| `sleepless_twitch.ogg` | vorbis | Mono | 44100 Hz | 0.94s | 10,580 |
| `smiling_lunge.ogg` | vorbis | Mono | 44100 Hz | 1.43s | 13,206 |
| `smiling_whisper.ogg` | vorbis | Mono | 44100 Hz | 23.50s | 144,833 |
| `static_hit.ogg` | vorbis | Stereo | 44100 Hz | 1.55s | 17,605 |
| `thousand_eyes_blink.ogg` | vorbis | Mono | 44100 Hz | 1.31s | 12,427 |
| `thousand_eyes_hum.ogg` | vorbis | Mono | 44100 Hz | 9.30s | 50,513 |
| `trap_snap.ogg` | vorbis | Mono | 44100 Hz | 1.20s | 20,936 |
| `unseen_attack_1.ogg` | vorbis | Mono | 44100 Hz | 1.41s | 17,026 |
| `unseen_attack_2.ogg` | vorbis | Mono | 44100 Hz | 1.50s | 21,128 |
| `unseen_attack_3.ogg` | vorbis | Mono | 44100 Hz | 1.50s | 19,466 |
| `unseen_death.ogg` | vorbis | Mono | 44100 Hz | 3.20s | 25,302 |
| `unseen_hurt.ogg` | vorbis | Mono | 44100 Hz | 1.35s | 12,399 |
| `watcher_appear.ogg` | vorbis | Mono | 44100 Hz | 2.60s | 15,767 |
| `watcher_stare.ogg` | vorbis | Mono | 44100 Hz | 3.00s | 24,754 |
| `watcher_vanish.ogg` | vorbis | Mono | 44100 Hz | 1.47s | 14,656 |
| `weeping_cry.ogg` | vorbis | Mono | 44100 Hz | 1.28s | 11,860 |
| `weeping_sob_stop.ogg` | vorbis | Mono | 44100 Hz | 2.04s | 14,350 |
| `whisper_1.ogg` | vorbis | Mono | 44100 Hz | 3.70s | 33,248 |
| `whisper_2.ogg` | vorbis | Mono | 44100 Hz | 3.50s | 42,310 |
| `whisper_3.ogg` | vorbis | Mono | 44100 Hz | 3.80s | 40,836 |

## Textures (`.png`)
| File | Resolution | Mode | Bytes |
|---|---|---|---|
| `textures/block/luminous_bear_trap.png` | `64x64` | `RGBA` | 1,625 |
| `textures/block/reinforced_runic_door_bottom.png` | `64x64` | `RGBA` | 758 |
| `textures/block/reinforced_runic_door_top.png` | `64x64` | `RGBA` | 841 |
| `textures/block/salt_line.png` | `64x64` | `RGBA` | 453 |
| `textures/block/unseen_altar_core.png` | `16x16` | `RGBA` | 177 |
| `textures/block/unseen_altar_rune.png` | `16x16` | `RGBA` | 524 |
| `textures/block/unseen_altar_stone.png` | `16x16` | `RGBA` | 492 |
| `textures/block/ward_totem_cracked.png` | `16x16` | `RGBA` | 635 |
| `textures/block/ward_totem_crystal.png` | `16x16` | `RGBA` | 549 |
| `textures/block/ward_totem_face.png` | `16x16` | `RGBA` | 575 |
| `textures/block/ward_totem_wood.png` | `16x16` | `RGBA` | 526 |
| `textures/entity/ceiling_dweller.png` | `256x256` | `RGBA` | 7,543 |
| `textures/entity/ceiling_dweller_eyes.png` | `256x256` | `RGBA` | 372 |
| `textures/entity/colossus.png` | `512x512` | `RGBA` | 31,404 |
| `textures/entity/colossus_eyes.png` | `512x512` | `RGBA` | 1,162 |
| `textures/entity/crawler.png` | `128x128` | `RGBA` | 4,078 |
| `textures/entity/crawler_eyes.png` | `128x128` | `RGBA` | 242 |
| `textures/entity/error_entity.png` | `256x256` | `RGBA` | 9,698 |
| `textures/entity/error_entity_eyes.png` | `256x256` | `RGBA` | 552 |
| `textures/entity/faceless.png` | `256x256` | `RGBA` | 9,639 |
| `textures/entity/faceless_eyes.png` | `256x256` | `RGBA` | 382 |
| `textures/entity/frenzied.png` | `256x256` | `RGBA` | 2,090 |
| `textures/entity/frenzied_eyes.png` | `256x256` | `RGBA` | 402 |
| `textures/entity/hollow.png` | `256x256` | `RGBA` | 8,812 |
| `textures/entity/hollow_eyes.png` | `256x256` | `RGBA` | 417 |
| `textures/entity/horror_god.png` | `256x256` | `RGBA` | 4,946 |
| `textures/entity/horror_god_eyes.png` | `256x256` | `RGBA` | 469 |
| `textures/entity/mimic.png` | `128x128` | `RGBA` | 5,013 |
| `textures/entity/mimic_eyes.png` | `128x128` | `RGBA` | 198 |
| `textures/entity/other_you.png` | `64x64` | `RGBA` | 185 |
| `textures/entity/rootborn.png` | `256x256` | `RGBA` | 16,019 |
| `textures/entity/rootborn_eyes.png` | `256x256` | `RGBA` | 389 |
| `textures/entity/sleepless.png` | `256x256` | `RGBA` | 7,115 |
| `textures/entity/sleepless_eyes.png` | `256x256` | `RGBA` | 386 |
| `textures/entity/smiling_one.png` | `256x256` | `RGBA` | 8,745 |
| `textures/entity/smiling_one_eyes.png` | `256x256` | `RGBA` | 448 |
| `textures/entity/the_nothing.png` | `256x256` | `RGBA` | 13,796 |
| `textures/entity/the_nothing_eyes.png` | `256x256` | `RGBA` | 590 |
| `textures/entity/thousand_eyes.png` | `256x256` | `RGBA` | 10,007 |
| `textures/entity/thousand_eyes_eyes.png` | `256x256` | `RGBA` | 393 |
| `textures/entity/unseen.png` | `256x256` | `RGBA` | 1,625 |
| `textures/entity/unseen_eyes.png` | `256x256` | `RGBA` | 397 |
| `textures/entity/watcher.png` | `128x128` | `RGBA` | 4,443 |
| `textures/entity/watcher_eyes.png` | `128x128` | `RGBA` | 222 |
| `textures/entity/weeping_mother.png` | `256x256` | `RGBA` | 10,042 |
| `textures/entity/weeping_mother_eyes.png` | `256x256` | `RGBA` | 376 |
| `textures/environment/blood_moon.png` | `512x512` | `RGBA` | 276,177 |
| `textures/environment/eye_moon.png` | `512x512` | `RGBA` | 281,738 |
| `textures/gui/corrupted_toast.png` | `160x32` | `RGBA` | 8,110 |
| `textures/gui/horror_journal_bg.png` | `256x256` | `RGBA` | 39,147 |
| `textures/gui/screamer_frenzied.png` | `1024x1024` | `RGBA` | 243,688 |
| `textures/gui/screamer_god.png` | `1024x1024` | `RGBA` | 230,876 |
| `textures/gui/screamer_overlay.png` | `1024x1024` | `RGBA` | 182,539 |
| `textures/gui/vignette_blood.png` | `1024x1024` | `RGBA` | 350,734 |
| `textures/gui/vignette_frost.png` | `1024x1024` | `RGBA` | 487,060 |
| `textures/gui/menu/layer_fog_sheet.png` | `512x256` | `RGBA` | 27,832 |
| `textures/gui/menu/layer_forest_far.png` | `1024x512` | `RGBA` | 225,829 |
| `textures/gui/menu/layer_forest_near.png` | `1024x512` | `RGBA` | 17,620 |
| `textures/gui/menu/layer_ruins_far.png` | `1024x512` | `RGBA` | 12,529 |
| `textures/gui/menu/layer_ruins_near.png` | `1024x512` | `RGBA` | 6,340 |
| `textures/gui/menu/layer_sanctum_arch.png` | `1024x512` | `RGBA` | 6,846 |
| `textures/gui/menu/silhouette_crawler.png` | `512x256` | `RGBA` | 9,151 |
| `textures/gui/menu/silhouette_frenzied.png` | `256x256` | `RGBA` | 16,701 |
| `textures/gui/menu/silhouette_horror_god.png` | `512x512` | `RGBA` | 51,704 |
| `textures/gui/menu/silhouette_unseen.png` | `256x512` | `RGBA` | 16,402 |
| `textures/gui/menu/silhouette_watcher.png` | `256x512` | `RGBA` | 6,032 |
| `textures/gui/menu/title_logo.png` | `1024x256` | `RGBA` | 120,706 |
| `textures/item/abyssal_heart.png` | `16x16` | `RGBA` | 344 |
| `textures/item/abyssal_lantern.png` | `32x32` | `RGBA` | 337 |
| `textures/item/abyssal_lantern_3d.png` | `64x64` | `RGBA` | 2,182 |
| `textures/item/anomaly_radio.png` | `32x32` | `RGBA` | 325 |
| `textures/item/anomaly_radio_3d.png` | `64x64` | `RGBA` | 1,680 |
| `textures/item/cursed_disc_day1.png` | `32x32` | `RGBA` | 412 |
| `textures/item/cursed_disc_day15.png` | `32x32` | `RGBA` | 416 |
| `textures/item/cursed_disc_mine.png` | `32x32` | `RGBA` | 412 |
| `textures/item/eclipse_blade.png` | `32x32` | `RGBA` | 410 |
| `textures/item/eclipse_blade_3d.png` | `64x64` | `RGBA` | 1,949 |
| `textures/item/eye_of_horror_god.png` | `32x32` | `RGBA` | 1,833 |
| `textures/item/eye_of_horror_god_3d.png` | `32x32` | `RGBA` | 1,558 |
| `textures/item/flashbang_lantern.png` | `32x32` | `RGBA` | 276 |
| `textures/item/flashbang_lantern_3d.png` | `64x64` | `RGBA` | 1,668 |
| `textures/item/frenzied_claw.png` | `16x16` | `RGBA` | 245 |
| `textures/item/frenzied_scythe.png` | `32x32` | `RGBA` | 313 |
| `textures/item/frenzied_scythe_3d.png` | `64x64` | `RGBA` | 1,902 |
| `textures/item/horror_journal.png` | `16x16` | `RGBA` | 184 |
| `textures/item/rock_salt.png` | `32x32` | `RGBA` | 318 |
| `textures/item/shadow_remnant.png` | `16x16` | `RGBA` | 273 |
| `textures/item/ward_shield.png` | `32x32` | `RGBA` | 356 |
| `textures/item/ward_shield_3d.png` | `64x64` | `RGBA` | 1,803 |
| `textures/mob_effect/dread_paralysis.png` | `18x18` | `RGBA` | 473 |
| `textures/particle/blood_mist_0.png` | `16x16` | `RGBA` | 555 |
| `textures/particle/blood_mist_1.png` | `16x16` | `RGBA` | 569 |
| `textures/particle/blood_mist_2.png` | `16x16` | `RGBA` | 583 |
| `textures/particle/blood_mist_3.png` | `16x16` | `RGBA` | 486 |
| `textures/particle/shadow_smoke_0.png` | `16x16` | `RGBA` | 544 |
| `textures/particle/shadow_smoke_1.png` | `16x16` | `RGBA` | 488 |
| `textures/particle/shadow_smoke_2.png` | `16x16` | `RGBA` | 515 |
| `textures/particle/shadow_smoke_3.png` | `16x16` | `RGBA` | 408 |
| `textures/vfx/illusion_eye.png` | `64x64` | `RGBA` | 502 |

## JSON Resource Breakdown
| Directory | Count |
|---|---|
| `.` | 1 |
| `assets/theunseen` | 1 |
| `assets/theunseen/blockstates` | 5 |
| `assets/theunseen/lang` | 2 |
| `assets/theunseen/models` | 67 |
| `assets/theunseen/particles` | 2 |
| `assets/theunseen/shaders` | 2 |
| `data/forge/loot_modifiers` | 1 |
| `data/forge/tags` | 2 |
| `data/theunseen/advancements` | 41 |
| `data/theunseen/dimension` | 1 |
| `data/theunseen/dimension_type` | 1 |
| `data/theunseen/loot_modifiers` | 7 |
| `data/theunseen/loot_tables` | 32 |
| `data/theunseen/recipes` | 13 |
| `data/theunseen/tags` | 3 |
