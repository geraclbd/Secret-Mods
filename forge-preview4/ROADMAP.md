# The Unseen: 20 Days — Roadmap

## Completed in `1.1.0 — The Awakening`
- Full `1.16.5` / Forge `36.2.42` / Java 8 codebase hardening (zero Fabric/NeoForge/GeckoLib).
- Replaced fragile screen/shader reflection with 4 `@OnlyIn(Dist.CLIENT)` Mixin `@Accessor`s + failsafe fallback to vanilla screens.
- Restored vanilla Main Menu features (Demo Mode, Realms, Accessibility, Forge update notification badge, clickable Mojang copyright credits) while keeping the cinematic horror redesign and 5 environments (added `Cursed Cathedral`).
- Hardcore death screen safety, Pause screen **Horror Journal** button, and 3-way `Mods | Feedback | Report Bugs` footer.
- Config accessibility toggles (`disableCameraShake`, `disableVisualDistortions`, `enableVoicechatIntegration`) and difficulty presets (`MILD`/`STANDARD`/`NIGHTMARE`/`CUSTOM`).
- **3 new horror creatures:** `The Crawler` (wall/ceiling hunter), `The Mimic` (deceptive vanilla-sound stalker), `The Watcher` (window/horizon sanity-draining observer).
- **Horror God 2.0:** 4-phase boss fight (`Awakening`, `Space Warp`, `Arena Shatter`, `God's Agony`).
- **Horror Director 2.0 (7 phases)**, **Sanity System**, **Horror Journal** (5 tabs, 40-bit sync mask), **20-Day Chronicle** overhaul, **Rituals**, **3 Endings** (`Banishment`, `True Seal`, `Abyssal Ascension`), **New Game+**, **Anomalous Weather** (`Ash`, `Crimson Calm`), **8 Cursed Structures** with thread-safe marker queue & chest loot tables.
- **Nightmare Dimension 2.0:** 7-chamber labyrinth with shifting wall, echo room, false exit trap, midpoint checkpoint, and 3-rune resonance gate.
- **Sound Engine 2.0:** 18 newly mastered real Mojang `.ogg` sounds (59 total OGGs across 47 events) + 3D raycast sound occlusion muffling.
- Full `en_us.json` / `ru_ru.json` localization parity (413 keys each), 11 new advancements, and dev diagnostic commands (`/unseen diag`, `ngplus`, `sanity`, `spawn`, `ending`, `journal unlock_all`, `weather`).

## Planned Post-`1.1.0` Ideas (Not Yet Implemented)
- **Live Interactive QA & Balancing Pass:** Full 20-day playthrough tuning for Crawler spawn density, Mimic reveal radius, Sanity drain curve, and NG+ stat scaling.
- **Simple Voice Chat Live Integration Testing:** Verify PCM noise dispatch against an actual `voicechat` mod build on a LAN/dedicated server.
- **Multiplayer & Performance Profiling:** Spark/MicroProfiler captures with 2–8 players, measuring TPS during `StructureEventDirector` discovery and Horror God Phase 3/4.
- **Structure Polish:** Additional interior variations and environmental storytelling props across the 8 cursed structures.
- **Audio Dynamic Ducking:** Smooth crossfades between `music_pursuit.ogg`, `music_horror_god_boss.ogg`, and ambient loops when entering/exiting Nightmare Realm.
- **Texture & Silhouette Refinement:** Higher-frequency hand-painted alpha masks for `silhouette_watcher.png` / `silhouette_crawler.png` and custom GUI icons for each Horror Journal tab.
- **Automated Unit/Integration Tests:** Pure-Java logic tests for `HorrorJournalData` bitmasks, `HorrorWorldData` NBT migration, and `TwentyDayChronicleDirector` pacing rules.
