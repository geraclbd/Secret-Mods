# The Unseen: 20 Days — Security Audit (`1.1.0 — NIGHTFALL Weapon Overhaul 2.0`)

| Area | Control | Status | Details |
|---|---|---|---|
| **Strict Server-Authoritative Reload State Machine** | `NightfallWeaponServerHandler.ACTIVE_RELOADS` (UUID-keyed) | `PASS` | Firing is strictly blocked while reloading; reloads tick on server only and cancel safely on hotbar swap, item change, drop, death, logout, or melee with zero ammo loss or duplication. |
| **Atomic Ammo Refund & Attachment Swap** | Server validates inventory ownership & refunds remaining rounds on ammo-type change | `PASS` | Full inventory falls back cleanly to `player.drop(stack, false)`. |
| **Clamped Network Packets** | `NightfallEffectCuePacket` (`PLAY_TO_CLIENT`) clamps cue ID `0..16`, recoil `0..6`, duration `0..160`; `NightfallWeaponActionPacket` (`PLAY_TO_SERVER`) carries intent + bounded string only | `PASS` | Zero client-trusted damage, ammo, fire rate, or hit claims; `PROTOCOL_VERSION = "6"`. |
| **Dedicated Server Isolation** | `ClientNightfallBootstrap` called via `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)` before `ModItems.ITEMS.register(...)` | `PASS` | `BAD_SERVER_IMPORTS=[]` across `NightfallWeaponServerHandler`, `NightfallProjectileEntity`, `NightfallEffectCuePacket`, `TheUnseenMod`; `runServer` verified `ERROR_COUNT=0`. |
| **QA Harness Guard** | `NightfallQaHarness` completely inert unless JVM flag `-Dtheunseen.qaCapture=true` is set | `PASS` | Never triggers during normal gameplay or on dedicated servers (`@EventBusSubscriber(value = Dist.CLIENT)`). |
| **Non-Destructive Defaults & Zero Real-World Recipes** | Grenades default to `Explosion.Mode.NONE`; all fictional weapon/ammo recipes use vanilla/mod materials | `PASS` | No gunpowder/real-world explosive chemistry recipes. |
| **Strict In-Game Safety (*The Error*)** | Zero OS calls, zero file writes/deletions, zero external popups/processes | `PASS` | Client-side temporary rendering and damped in-game cues only. |
| **Command Permissions** | All `/unseen` subcommands require permission level `2` | `PASS` | Unprivileged multiplayer players cannot spawn kits/bosses. |
| **Memory Leak Protection** | UUID-only maps cleaned on player death, logout, and server stop (`LAST_FIRE_TICK`, `LAST_MELEE_TICK`, `ACTIVE_RELOADS`, `ACTIVE_COUNT.set(0)`, `NightfallClientState.reset()`) | `PASS` | Zero static `Player`/`World`/`Entity` references. |
| **Forbidden Dependencies** | Zero Fabric, NeoForge, GeckoLib, or mandatory gun mods | `PASS` | Pure vanilla `ModelRenderer` + `ItemStackTileEntityRenderer`. |

## Open / Untested Security Checks
- Adversarial multiplayer testing with modified clients (`NOT TESTED`).
- Live `voicechat` mod runtime test (`NOT TESTED`).
