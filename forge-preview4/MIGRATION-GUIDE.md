# 1.3.0-preview4-p0.1 · кандидат в исходниках

Текущая миграция данных мира 4 → 5 требует полной резервной копии. Откат выполняется вместе с исходным миром. Инструкция приведена в README-P0.md.

---

# The Unseen: 20 Days — Migration Guide (`1.0.1 / 1.1.0 → 1.1.0 Advanced Entity Expansion`)

- **World Save Compatibility (`HorrorWorldData`):** Schema bumped to `CURRENT_DATA_VERSION = 3`. Existing `v1` (`1.0.1`) and `v2` (`1.1.0 Awakening`) worlds migrate seamlessly via `contains(...)` checks with safe defaults for `day21Unlocked`, `day21Active`, `day21Completed`, `falseAwakeningCount`, and `advancedJournalMask`.
- **Network Protocol:** `ModNetworking.PROTOCOL_VERSION` bumped to `"5"` (adds `WorldIllusionPacket`, extends `SyncJournalPacket` with `advancedUnlockedMask` and `CinematicCuePacket` up to `cueType = 8`). Both client and server must run the same build.
- **Difficulty Presets:** `HorrorDifficulty` accepts legacy values (`MILD → ATMOSPHERIC`, `STANDARD → NORMAL`) automatically.
- **Upgrade Steps:** Replace the old JAR in `mods/` with `theunseen-1.1.0.jar` (`13,264,982` bytes) on Minecraft `1.16.5` / Forge `36.2.39+` (tested on `36.2.42`, Java 8). Back up saves before upgrading.
