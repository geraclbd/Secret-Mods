# The Unseen · 27 декабря 2026 · 1.3.0-preview4-p0.1

**Статус P0 остаётся открытым.** Рабочий кандидат в исходниках. Следующий шаг — выполнить clean build на Forge 36.2.39 и 36.2.42, затем проверить клиент и выделенный сервер на копиях миров. Переход к P1 отложен до приёмки P0.

- Исходная ревизия идентифицирована по архиву с SHA-256 `a6dfd99ff2c184bfcf2d826cec18a818260acff55c373ed46921bc46e37d43ab`. Ветки и коммита в поставке нет. Исходная версия в build.gradle и манифесте совпадает с 1.3.0-preview4. Старый текст 1.1.0 из mods.toml убран.
- SHA-256 исходного JAR `287b70b28086265793816f074bb5f9cb38198bae58d86d6eb7e0479bd33aef32`. PASS CRC, 330 классов Java 8, 276 JSON. Проверка 229 путей и 622 ресурсов не заменяет сборку того же коммита.
- Сверены AGENTS.md и skills-dev.md. Дополнительного файла .agent/skills/theunseen-modding-suite/SKILL.md в поставке нет. Сохранены Forge, official mappings, Java 8, штатный рендер, необязательная голосовая интеграция. Тестовая среда Linux, OpenJDK 21.0.13.1, Python 3.12. Входные архивы сохранены отдельно без изменений.
- В Echo 1 и Chorus 1 учтены различия в настройке голоса, счётчике, событии фермы и добыче. При добавлении шести деталей оба варианта уменьшают веса старых деталей с 2 до 1. Класс обработки микрофона в них совпадает с preview4. Бинарный перенос не выполнялся. Часть решений по голосу, переходам фаз и независимым пулам адаптирована из прежнего проекта 1.1.1-dev02 и QA01, с сохранением трекинга босса из preview4.

| ID | Наблюдение до изменений | Изменение и проверенный результат |
| --- | --- | --- |
| P0-00 | Целевой минимум 36.2.39, сборочный проект 36.2.42 | Убрана текущая дата из манифеста, включена сортировка и нормализация времени файлов JAR. Повторяемость конечного reobfJar ещё не доказана |
| P0-01 | FAIL на изолированном классе. При возрасте 100 и 1000 суток получались дни 101 и 1001 | PASS для старта в день 1 и повторной миграции. При спорной истории требуется выбор оператора. Резервную копию нужно сделать перед запуском |
| P0-02 | Сервер мог удалить до шести животных | PASS на тестовых объектах для лимита, паузы, завершения, выгрузки и смены мира. Нужна игровая сверка UUID |
| P0-03 | Взаимные проверки уже были, повторный старт той же арены и очистка координат офлайн не защищены | PASS для методов состояния, однократной победы и сохранения точки возврата. Нужен серверный прогон смерти, выгрузки, наград и NG+ |
| P0-04 | FAIL у шести из 16 деталей отсутствовали прямые пути в таблицах | PASS по ссылкам 16/16, 8 кузнечных рецептов, 7 исходных пулов сохранены, 4 генератора содержат ссылки на сундуки. Реальное получение в выживании не проверено |
| P0-05 | FAIL при разрешённом сервере синтетический пакет без согласия вызывал одно декодирование и одно событие | PASS на заменителях для двух игроков, отзыва и отсутствия API. Загрузка реального конфига и сетевая интеграция ожидают Forge |

**Результаты запуска.** Команды и инструкция отката приведены в README-P0.md. Для текущего кандидата 45 статических проверок и 56 изолированных проверок JVM прошли. Использован компилятор с -source 8 -target 8 для выбранных классов на тестовых заменах API, проверен major 52. Это не полная проверка доступности Java 8 API. Разобран синтаксис 237 единиц Java. Автономные тесты не загружают пользовательские миры, не обращаются к микрофону и не входят в мод. Скрипты и логи доступны в qa.

**BLOCKED на Gradle Wrapper.** Запуск tasks --all и обе попытки clean build остановились до загрузки Gradle 7.3.3 с ошибкой Network is unreachable. Gradle, зависимости и JDK 8 локально не найдены. NOT RUN для штатного JUnit, reobfJar, runClient, runServer, восстановления мира, двух реальных игроков, нагрузки, UV и визуальной приёмки. Видео, новый JAR и его контрольная сумма отсутствуют. У старых записей ниже своя ревизия.

---

# The Unseen: 20 Days — Development Log (`1.1.0 — Advanced Entity Expansion`)

## Milestone A — *The Awakening* (6 entities)
- Repaired directory structure, replaced reflection with 4 client Mixin `@Accessor`s, restored vanilla menu features, added Crawler/Mimic/Watcher + Horror God 2.0 (4 phases), Sanity, Horror Journal, 8 cursed structures, Nightmare Dimension 2.0 (7 chambers), Rituals/3 Endings/NG+, Anomalous Weather, Sound Engine 2.0, and passed Cycles 1–3 (`11,875,409` bytes).

## Milestone B — *Advanced Entity Expansion* (12 new entities, total **18**)
### Cycle 1 — Infrastructure, Entities, Assets & Build
- Implemented `HorrorDifficulty` (4 behavioral modes: `ATMOSPHERIC`, `NORMAL`, `NIGHTMARE`, `UNSEEN`), `HorrorAIState` (10-state FSM), `PlayerEncounterMemory` (UUID-only bounded route/encounter/habit memory), and `AbstractAdvancedHorrorEntity` (distance-scaled `1t/4t/10t` throttling, visual raycast gaze checks, anti-cheese guards).
- Added `WorldIllusionPacket` (`PLAY_TO_CLIENT`), `ClientIllusionRenderer` (pooled zero-alloc rendering for `ILLUSION_EYES`, `ILLUSION_FALSE_BLOCKS`, `ILLUSION_SHADOW_TREES`), extended `CinematicCuePacket` (`CUE_ABSOLUTE_SILENCE`, `CUE_COLOSSUS_TREMOR`, `CUE_DAY21_SKY`), extended `SyncJournalPacket` (`advancedUnlockedMask`), bumped `PROTOCOL_VERSION = "5"`, bumped `HorrorWorldData` to `CURRENT_DATA_VERSION = 3` (backward-compatible with `v1`/`v2`).
- Created all **12 new entity classes** (`Faceless`, `Hollow`, `SmilingOne`, `CeilingDweller`, `Sleepless`, `Rootborn`, `ThousandEyes`, `Error`, `WeepingMother`, `Colossus`, `OtherYou`, `Nothing`) + `FalseAwakeningManager`, `EntitySynergyDirector` (5 joint events), `ParanormalEventDirector` (20 paranormal events), `Day21EndlessDirector` (Secret Day 21 + Ending IV).
- Built all **12 vanilla Java `EntityModel`s** (40–64 parts each except player-skin `OtherYou` with 12 parts), **12 renderers + `AdvancedEyesLayer`**, **12 UV-packed base PNGs + 11 `*_eyes.png` + `illusion_eye.png`** (verified **0 UV overlaps**), **26 real Mojang `.ogg` sounds** mastered via `ffmpeg` (total `85` OGGs / `73` events), 12 spawn egg models, 12 loot tables, 6 new advancements, and `en_us.json` / `ru_ru.json` (**535 keys each**, 100% parity).
- **Build defect caught & fixed:** `AbstractAdvancedHorrorEntity.java:373` attempted to `@Override` `getMaxDeathRotation()`, which does not exist on `MonsterEntity` in Forge `1.16.5` (`getFlipDegrees` lives on `LivingRenderer`). Removed it; clean rebuild succeeded immediately (**`BUILD SUCCESSFUL in 21s`**, `13,264,982` bytes, `710` entries).

### Cycle 2 — Visual, Audio & Zero-Alloc Audit
- Visually inspected generated textures (`faceless.png`, `thousand_eyes.png`, `thousand_eyes_eyes.png`, `the_nothing.png`, `illusion_eye.png`, `rootborn.png`, `colossus.png`, `error_entity.png`, `weeping_mother.png`). Crisp UV packing, legible bark/glitch/hair/void styling, and 18 distinct crimson eye cubes on `thousand_eyes_eyes.png`.
- Audited all 18 entity models (`SETUPANIM_ALLOCS=[]`) and all 7 render/GUI classes including `ClientIllusionRenderer.java` (`RENDER_ALLOC=[]`).
- Audited all 85 `.ogg` files via `ffprobe`: `0` missing, `0` orphan, `0` decode errors, `74` Mono 3D + `11` Stereo non-positional.

### Cycle 3 — Final Bytecode, Refmap, `runServer`, `runClient`, Packaging & Deploy
- Bytecode verified `major version: 52` on `FacelessEntity`, `NothingEntity`, `NothingModel`.
- `theunseen.refmap.json`: `6/6` remapped mixins intact inside final JAR.
- Real `runServer`: **`Done (5.377s)!`** — `ServerPlayerSleepMixin` & `HorrorPanicMixin` applied, `0 ERROR`, `0 NoClassDefFoundError`, `0 MixinApplyError`.
- Real `runClient`: **`OpenAL initialized.`**, **`Sound engine started`**, **`Opened The Unseen cinematic main menu (environment=BLOOD_MOON_RUINS, worldsFound=0, size=427x240)`** — `0` missing textures/models, `0` `theunseen` WARN/ERROR.
- Regenerated all documentation, packed clean `build/distributions/theunseen-1.1.0-src.zip`, and deployed `theunseen-1.1.0.jar` to TLauncher `mods/` with matching SHA-256.

## Milestone C — *Project NIGHTFALL* (9 Weapons, 8 Ammo, 8 Attachments, 7 Grenades, 4 Armor Sets, 14 Gadgets, 7 Military Structures)
### Cycle 1 — Registries, Client Package, Worldgen, Assets & First Build
- Wired `ModSounds` (+16 → `89` events / `101` OGGs), `ModEntities` (+2 misc projectiles), `ModBlocks` (+2 `.noOcclusion()` blocks), `ModItems` (+63 Nightfall items), `ModContainers`, `NightfallArmorTickHandler`, `HorrorEventHandler` cleanup, `SanityManager` MK-III hook, `ModFeatures`/`ModWorldSpawns` (+7 military structures), and `/unseen nightfall kit <tier1..4>`.
- Built `com.theunseen.client.nightfall.*` (`NightfallClientState`, `NightfallArmorModel`, `NightfallKeybinds`, `NightfallProjectileRenderer`, `NightfallGrenadeRenderer`, `TacticalBackpackScreen`, `NightfallWeaponRenderer`, `NightfallHudRenderer`, `NightfallClientEvents`, `NightfallWorkbenchScreen`).
- Generated 9 × `forge:separate-perspective` weapons (`56–83` 3D elements), 16 armor icons + 8 `64×64` layer sheets, 8 ammo, 8 attachments, 7 grenades, 13 gadget icons, 2 block models/blockstates/loot tables, 7 chest loot tables, 16 fictional recipes, 16 real Mojang Mono Vorbis `.ogg` files, and `en_us`/`ru_ru` parity.
- Fixed `ModNetworking.sendToServer`, `ThrowableEntity` superclass, `SOUL_FIRE_FLAME`, `POLISHED_BASALT`, and `ClientPacketBridge` isolation.

### Cycle 2 — Surgical Polish & Icon Upgrade
- Fixed `NightfallWorkbenchScreen` true round-robin attachment cycling + installed label readout.
- Fixed `NightfallClientEvents` `SEMI` press-edge trigger (`wasAttackDown`).
- Added old-ammo refund on reload type switch + `ACTIVE_COUNT.set(0)` on `clearAll()`.
- Cached steady-state strings in `NightfallHudRenderer`.
- Added 16 missing `message`/`weakness`/`death.attack` lang keys (`695/695` parity).
- Polished all 16 armor 2D icons & 9 weapon 2D silhouettes; visually verified via `read_file`.

### Cycle 3 — Final Verification, Packaging & Deploy
- Clean build: **`BUILD SUCCESSFUL in 18s`**, `13,718,321` bytes, `978` entries, `313` classes (`45` Nightfall), `BYTECODE=[52]`, `REFMAP=True`, SHA-256 `7D8E474C2A0CADB9DF7A25B86DE5E2BC9E867BE2D91284ED4BBF1AE5AF54282E`.
- Static audit: `291` JSON (`0` bad), `180` PNG (`0` bad), `101` OGG (`89` events, `0` Nightfall issues), `695/695` lang, `STRAY_PY=[]`, `BAD_117_DIRS=[]`.
- `runServer`: **`Done (4.615s)!`**, `0 ERROR`, `0 NoClassDefFoundError`.
- `runClient`: **`OpenAL initialized.`**, **`Sound engine started`**, **`Opened The Unseen cinematic main menu (environment=EYE_ABYSS, worldsFound=0, size=427x240)`**.


## Milestone D — *NIGHTFALL Weapon Overhaul 2.0* (2026-12-24)
### Cycle 1 — Articulated Models, Server Reload Machine, Audio & First Live Capture
- Replaced all 9 static JSON weapon models with articulated vanilla `ModelRenderer` + `ItemStackTileEntityRenderer` (`builtin/entity`) models (`44–64` boxes each, `128×128`/`256×256` zero-overlap UV atlases, `*_emissive.png` masks, 8 toggleable 3D attachments).
- Built `NightfallWeaponServerHandler` (server-ticked `ActiveReload` state machine blocking fire during reload and cancelling safely on swap/drop/death/logout/melee), `NightfallAnimController` (9 archetype curves, zero allocs), `NightfallHudRenderer` 2.0, `ClientNightfallBootstrap` (`DistExecutor` server-safe), and `NightfallQaHarness`.
- Added 21 new weapon/foley sound events (+39 real Mojang-sourced Mono Vorbis `.ogg` files; totals: `110` events / `140` OGGs).
- Expanded `en_us.json` / `ru_ru.json` to **`698 / 698`** keys.
- Live Cycle 1 `runClient -Dtheunseen.qaCapture=true` passed `4/4` combat/reload tests (`serverReloadBlocked=true`, ammo refill), while visual screenshot inspection exposed double-`0.0625F` scale, starburst vignettes, oversized FP arm, paused screen, and Workbench orientation.

### Cycle 2 — Scale Fix & Live Visual Inspection
- Root-caused tiny weapon scale: `ModelRenderer.compile()` in MC `1.16.5` already multiplies by `0.0625F`. Removed redundant `ms.scale(0.0625F)` from `AbstractNightfallWeaponModel.render()`, recalibrated FP/TP/GUI/Workbench/forearm scales, regenerated feathered `vignette_blood.png`/`vignette_frost.png`, and switched to sleek Steve/Alex forearm `ModelRenderer`s.
- Fixed Gradle Windows hang with `--no-watch-fs` (`19s` build).
- Cycle 2 live capture (`4/4` combat tests passed: `nf9`/`nf74`/`nf308`/`nfx02` all `serverReloadBlocked=true`, real `FrenziedEntity` HP drops `38.0→28.90/29.55/11.09/14.375`). Visual review revealed framebuffer alpha corruption in `renderTexturedVignette` (`alpha=74` causing white oval corners in viewers), FP weapons slightly behind bottom-right HUD, low-contrast `SEMI` badge, and Workbench spinning edge-on.

### Cycle 3 — Final Polish, Clean Build, Server Regression, Audit & Deploy
- Fixed `renderTexturedVignette` (`disableAlphaTest()` + `blendFuncSeparate(SRC_ALPHA, ONE_MINUS_SRC_ALPHA, ZERO, ONE)`), raised FP framing above compact `148×48` HUD, improved `|SEMI`/`|AUTO` badge contrast, added `±28°` 3/4 Workbench oscillation, and placed QA harness on an open `Y=100` grass platform.
- Re-captured & visually verified all 23 PNG screenshots (`docs/screenshots/`) — spotless FP, reload, TP, and Workbench renders.
- Final `clean build --offline --no-daemon --no-watch-fs`: **`BUILD SUCCESSFUL in 19s`** (`12/12` tasks, `13,362,451` bytes, `1033` entries, `326` classes, `BYTECODE=[52]`, `REFMAP=True`, SHA-256 `F193B050A5D89DF941C35672644AAE3C1BB7C34BC879E8E52E54C8BC7E617D5D`).
- Dedicated `runServer`: **`Done (4.780s)!`**, `ERROR_COUNT=0`.
- Static audit: `JSON=273 (BAD=0)`, `PNG=200 (BAD=0)`, `OGG=140 / EVENTS=110 (MONO=129, STEREO=11, BAD_OGG=[], BAD_V2_OGG=[])`, `LANG=698/698`, `REPO_STRAY=[]`, `BAD_SERVER_IMPORTS=[]`.
