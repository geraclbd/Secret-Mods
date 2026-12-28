# WEAPON-PASSPORTS.md — The Unseen 1.1.0: Project NIGHTFALL Weapon Overhaul 2.0

> Every firearm in **Project NIGHTFALL 2.0** is purely fictional, server-authoritative (`NightfallWeaponServerHandler` + `NightfallWeaponActionPacket`), rendered with pure vanilla Java `ModelRenderer` + `ItemStackTileEntityRenderer` (`builtin/entity`, **no** GeckoLib/Fabric/NeoForge), zero-overlap UV atlases (`128×128` / `256×256`), full-bright `*_emissive.png` masks, articulated moving parts (`boltOrSlide`, `magazine`, `trigger`, `feedCover`, `energyCore`), 8 toggleable 3D attachment groups, and 3-variation Mono Vorbis audio.

| ID | Display Name | Archetype | Model Boxes | Texture | Emissive | DMG (×Pellets) | Interval (t) | Mag | Reload (t) | Auto | Spread (°) | Recoil (°) | Noise (m) | Fire Sound (3-var) | Reload Sound |
|---|---|---|---:|---|---|---:|---:|---:|---:|:---:|---:|---:|---:|---|---|
| `nf9_guardian` | NF-9 Guardian | `PISTOL` | 44 | `128×128` | Yes | 7.0 ×1 | 5 | 15 | 30 | No | 1.80 | 0.9 | 22 | `gun_nf9` | `gun_reload_pistol` |
| `nf12_reaper` | NF-12 Reaper | `SHOTGUN` | 56 | `128×128` | Yes | 4.5 ×6 | 16 | 8 | 48 | No | 6.20 | 2.6 | 38 | `gun_nf12` | `gun_reload_shotgun` |
| `nf74_hunter` | NF-74 Hunter | `ASSAULT_AK` | 55 | `128×128` | Yes | 6.5 ×1 | 3 | 30 | 42 | Yes | 2.40 | 1.2 | 32 | `gun_nf74` | `gun_reload_rifle` |
| `nf416_spectre` | NF-416 Spectre | `ASSAULT_M4` | 59 | `128×128` | Yes | 7.8 ×1 | 3 | 30 | 38 | Yes | 1.60 | 1.0 | 28 | `gun_nf416` | `gun_reload_rifle` |
| `nf90_phantom` | NF-90 Phantom | `SMG_TOP` | 45 | `128×128` | Yes | 4.8 ×1 | 2 | 42 | 36 | Yes | 2.80 | 0.7 | 24 | `gun_nf90` | `gun_reload_pistol` |
| `nf308_sentinel` | NF-308 Sentinel | `SNIPER_BOLT` | 62 | `256×256` | Yes | 18.0 ×1 | 24 | 6 | 52 | No | 0.45 | 3.2 | 46 | `gun_nf308` | `gun_reload_rifle` |
| `nf249_cerberus` | NF-249 Cerberus | `LMG_BELT` | 58 | `256×256` | Yes | 6.2 ×1 | 2 | 80 | 72 | Yes | 3.40 | 1.4 | 44 | `gun_nf249` | `gun_reload_heavy` |
| `nfx01_oblivion` | NF-X01 Oblivion | `ENERGY_PULSE` | 56 | `256×256` | Yes | 14.0 ×1 | 8 | 16 | 48 | No | 0.90 | 1.6 | 30 | `gun_nfx01` | `gun_reload_energy` |
| `nfx02_voidbreaker` | NF-X02 Voidbreaker | `VOID_RIFLE` | 64 | `256×256` | Yes | 17.5 ×1 | 7 | 12 | 46 | Yes | 0.55 | 1.9 | 34 | `gun_nfx02` | `gun_reload_energy` |

## Foley & Impact Sound Events (All Mono Vorbis, Real Mojang-Sourced)
- `gun_reload_pistol`, `gun_reload_shotgun`, `gun_reload_rifle`, `gun_reload_heavy`, `gun_reload_energy`, `gun_reload_done`
- `gun_mode_switch`, `gun_inspect`, `gun_bolt_cycle`, `gun_jam`, `gun_impact_flesh`, `gun_impact_stone`
- Legacy fallback set preserved: `gun_pistol`, `gun_shotgun`, `gun_rifle`, `gun_smg`, `gun_sniper`, `gun_lmg`, `gun_oblivion`, `gun_voidbreaker`, `gun_suppressed`, `gun_reload`, `gun_dryfire`

## Ammunition Matrix (8 Fictional Types — Zero Real-World Recipes)
- `ammo_standard` (1.0×), `ammo_armor_piercing` (1.15×), `ammo_ultraviolet` (0.95×), `ammo_silver` (1.05×), `ammo_energy` (1.10×), `ammo_emp` (0.85×), `ammo_anti_paranormal` (1.25×), `ammo_void_energy` (1.35×)

## Toggleable 3D Attachments (8 Modules / 4 NBT Slots)
- **Optic (`AttachOptic`):** `attach_scope` (−35% spread, high zoom), `attach_reflex` (−20% spread)
- **Barrel (`AttachBarrel`):** `attach_suppressor` (−55% noise, −8% spread, −8% dmg, disables muzzle flash), `attach_flashlight`, `attach_laser` (−28% spread)
- **Magazine (`AttachMag`):** `attach_extended_mag` (+50% capacity)
- **Core (`AttachCore`):** `attach_energy_module` (+18% dmg, −18% heat), `attach_anti_paranormal_amp` (+25% dmg, +10% heat)

## Controls, HUD 2.0 & Animations
- `LMB`: Fire (`AUTO` hold / `SEMI` press-edge; blocked during reload) · `RMB`: ADS zoom & sniper scope reticle · `R`: Reload / Clear Jam · `B`: Toggle Fire Mode · `X`: Inspect · `V`: Tactical Bash (cancels reload) · `G`: MK-IV Exo Pulse
- **HUD 2.0:** Compact `148×48` bottom-right panel, dark-slate high-contrast `|SEMI`/`|AUTO` badge, cached reserve ammo, reload progress bar, heat bar, attachment badges (`OPT`/`BRL`/`MAG`/`COR`), hitmarker X (white normal / crimson weakness), 4 configurable crosshair styles (`DYNAMIC`, `DOT`, `TACTICAL`, `MINIMAL`).
- **Two-Handed Animations (`NightfallAnimController`, zero allocs):** `EQUIP`, `IDLE_SWAY`, `WALK_BOB`, `SPRINT_TILT`, `ADS`, `RECOIL` (weapon + reciprocating bolt/slide + trigger), `RELOAD` / `EMPTY_RELOAD` (9 archetype-specific choreography curves), `BOLT_CYCLE` (pump/bolt), `JAM`, `UNJAM`, `MELEE`, `INSPECT`, `MODE_SWITCH`, plus harmonic `energyCore` pulse on `NF-X01`/`NF-X02`.
- **Rendering:** Steve/Alex-aware skin-textured forearm `ModelRenderer`s anchored to `rHand`/`lHand` in FP; `CROSSBOW_HOLD` in TP; 3D rotating oscillated (`±28°`) preview in `NightfallWorkbenchScreen`; `FULL|REDUCED|MINIMAL` VFX config toggle.
