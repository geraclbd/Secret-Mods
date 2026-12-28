# 1.3.0-preview4-p0.1 · кандидат в исходниках

В P0.1 есть 16 прямых путей к деталям через сундуки, восемь кузнечных улучшений. Список в README-P0.md. Баланс и ношение в игре ожидают проверки.

---

# ARMOR-PASSPORTS.md — The Unseen 1.1.0: Project NIGHTFALL

> All 4 tactical armor sets use custom 3D `BipedModel<LivingEntity>` geometry (`NightfallArmorModel`) with unique `64×64` layer 1 & layer 2 textures (`nightfall_mk1..4_layer_1/2.png`).

| Tier | Material | Durability Mult | Defense (H/C/L/B) | Toughness | KB Resist | Visual 3D Additions | Full-Set Bonus |
|---|---|---:|---|---:|---:|---|---|
| **MK-I** | `nightfall_mk1` | 18 | 2 / 5 / 6 / 2 | 0.0 | 0.00 | Tactical visor, top brim, chest rig, backpack, pauldrons, knee guards, toe caps | **Mobility:** Speed I |
| **MK-II** | `nightfall_mk2` | 30 | 3 / 6 / 8 / 3 | 2.0 | 0.08 | MK-I + comms ear pod & whip antenna | **Heavy Assault:** Resistance I + minor Slowness |
| **MK-III** | `nightfall_mk3` | 34 | 3 / 7 / 8 / 3 | 2.5 | 0.12 | MK-II + dual optical goggles | **Anti-Paranormal:** −60% Sanity drain, Blindness/Dread Paralysis immunity, Resistance I |
| **MK-IV** | `nightfall_mk4` | 42 | 4 / 8 / 10 / 4 | 3.5 | 0.20 | MK-III + exo-spine struts & glowing power core | **Exoskeleton:** Recharging `ExoEnergy` (0..1000), Jump I, Resistance II, Fall Immunity, −35% dmg vs `Horror God` / `The Nothing` (35 energy), **[G] Exo Pulse** (200 energy, 7 m knockback + slow) |

## Tactical Gadgets (14 Items / Blocks)
1. `night_vision_goggles` — Toggle Night Vision (90 s)
2. `thermal_visor` — Toggle phosphor thermal overlay HUD
3. `paranormal_detector` — Approximate bearing & distance band (`~N m [N/S/E/W]`) within 36 m
4. `uv_flashlight` — UV cone damaging `Unseen` & `ThousandEyes` (14 m)
5. `tactical_flashlight` — Blinds/slows `CeilingDweller` & `ThousandEyes`
6. `tactical_radio` — Day-tiered NIGHTFALL emergency broadcasts
7. `motion_sensor` — Detects any moving entity within 20 m
8. `portable_radar` — Wide-band horror sweep (32 m)
9. `medkit` — Heals 5 hearts, clears `DREAD_PARALYSIS`, Poison, Weakness (4 uses)
10. `protective_goggles` — Clears Blindness + brief Night Vision
11. `gas_mask` — Clears Poison/Nausea + Resistance I (15 s)
12. `entity_scanner` — Logs scanned entity's weakness into the Horror Journal
13. `tactical_backpack` — 27-slot container (`TacticalBackpackContainer`), blocks nested backpacks
14. `protective_beacon` — Deployable block pushing & slowing nearby horrors (`noOcclusion()`, light 12)
