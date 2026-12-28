# 1.3.0-preview4-p0.1 · кандидат в исходниках

Сборка заблокирована при загрузке Gradle. Фактические журналы находятся в qa/logs. Предыдущие успешные сборки ниже относятся к старым версиям.

---

# The Unseen: 20 Days — Build Report (`1.1.0 — NIGHTFALL Weapon Overhaul 2.0`)

## Toolchain
- **Minecraft:** `1.16.5` (Official Mojang mappings)
- **Forge:** `36.2.42` (`versionRange="[36.2.39,)"`)
- **Java / Bytecode:** Temurin OpenJDK `1.8.0_514-b01` (`major version: 52` across all `326` classes)
- **Gradle:** `7.3.3` (`--offline --no-daemon --no-watch-fs --console=plain < NUL`)
- **Dependencies:** SpongePowered Mixin `0.8.4`, `compileOnly` `voicechat-api:2.4.11` (no Fabric/NeoForge/GeckoLib/gun mods)

## Final Build Artifact
- **File:** `build/libs/theunseen-1.1.0.jar`
- **Result:** `BUILD SUCCESSFUL in 19s` (`12/12` actionable tasks executed)
- **Size:** `13,362,451` bytes (~12.74 MB)
- **Entries:** `1033` (`326` classes)
- **SHA-256:** `F193B050A5D89DF941C35672644AAE3C1BB7C34BC879E8E52E54C8BC7E617D5D`
- **Bytecode Verified:** `[52]` (`100%` Java 8)
- **Refmap (`theunseen.refmap.json`):** Present (`True`)

## Runtime & Asset Verification
- **`runServer` (final build):** `Done (4.780s)!` (`42.5s` wall time) — `ERROR_COUNT=0`, `0 NoClassDefFoundError`, `0 MixinApplyError`.
- **`runClient -Dtheunseen.qaCapture=true` (Cycles 2 & 3):** `ALL_CAPTURES_DONE`, `23` verified PNG screenshots saved to `docs/screenshots/`, `0` crashes. Cycle 2 verified `4/4` weapons live (`serverReloadBlocked=true`, ammo refill, `FrenziedEntity` HP drop).
- **Static Audit:** `JSON=273 (BAD=0)`, `PNG=200 (BAD=0)`, `OGG=140 / EVENTS=110 (MONO=129, STEREO=11, BAD_OGG=[], BAD_V2_OGG=[])`, `LANG=698/698`, `REPO_STRAY=[]`, `BAD_SERVER_IMPORTS=[]`.

## Distribution & Deployment
- **Source ZIP:** `build/distributions/theunseen-1.1.0-src.zip` (clean project snapshot excluding `.gradle/`, `build/`, `run/`, `.git/`, `*.log`).
- **TLauncher Deployment:** `C:\Users\Administrator\AppData\Roaming\.tlauncher\legacy\Minecraft\game\mods\theunseen-1.1.0.jar` (SHA-256 matched to final build artifact).
