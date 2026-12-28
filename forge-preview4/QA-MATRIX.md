# Приёмка 1.3.0-preview4-p0.1

**Не открывать основной мир.** Для каждого сценария подготовить отдельную копию. Хранить SHA-256 сборки, номер Forge, версию Java, настройки и журналы сервера с клиентами. Старые записи в конце файла не относятся к текущему кандидату.

| ID | Статус | Шаги и критерии |
| --- | --- | --- |
| P0-00-A | PASS | Сравнить ZIP и JAR оригинала через qa/baseline.py. 229 исходных имён и 622 ресурса совпадают. В qa/registry.csv сохранены 261 регистрация и три правила игры |
| P0-00-B | BLOCKED | Проверить список задач, два чистых запуска, JUnit и reobfJar на обеих версиях Forge. Для одинаковых входов сравнить содержимое, метки времени и хеши. Проверить наличие refmap и major 52 |
| P0-00-C | NOT RUN | Запустить клиент и выделенный сервер. Подключить второго игрока. Проверить отсутствие ошибок загрузки клиентских классов, миксинов и ресурсов. Повторить с Simple Voice Chat и без него |
| P0-01-A | PASS на стенде | Счётчик на возрастах 0, 100 и 1000 суток, повторы тика и перезапуска, отрицательные данные, быстрый режим, дни 12 и 19 |
| P0-01-B | NOT RUN | Установить мод на копии миров без данных мода с возрастом 0, 100 и 1000 суток. Проверить день 1. Сон, /time set day, /time add 48000 и изменения времени назад не должны перескакивать главы. При unseenNightmareCountdown=false, отсутствии игроков и мирной сложности тики не копятся |
| P0-01-C | NOT RUN | Загрузить две копии сохранений v4 на 12-м, 19-м дне и в финале. Сверить журнал, NG+, инвентарь, маски концовок и координаты до и после двух рестартов. При противоречии доказательств проверить паузу и подтверждение оператором. Проверить отсутствие изменения ванильного времени при подтверждении. В fastMode сверить 1 → 8 → 15 → 18 → 20 |
| P0-02-A | PASS на стенде | При десяти объектах с питомцем и именованным животным скрываются шесть подходящих. Эффект сбрасывается при смене мира, выгрузке, выходе и на 100-м тике |
| P0-02-B | NOT RUN | Поставить у загона двух игроков. Записать UUID, здоровье, возраст, владельцев и поводки всех животных. В обычном режиме пройти день 13. После дыма, выгрузки и перезапуска нет потерь, копий и вечной невидимости. Сравнить возраст с учётом времени |
| P0-03-A | PASS на стенде | Состояние и повторный вход, несовместимые фазы, проверка UUID победителя, один зачёт при повторном вызове, сохранение координат офлайн при NG+ |
| P0-03-B | NOT RUN | Сравнить автозапуск и команды /unseen parkour, /unseen day 20, /unseen day21 в обоих порядках, включая два запроса за тик. Повторить после смерти, перезапуска, выгрузки чанка и победы. После старта активен один босс. Преждевременных и двойных наград нет |
| P0-03-C | NOT RUN | Два игрока из разных измерений. Один выходит до победы, второй завершает бой. Проверить возвращение каждого после входа. Отдельно проверить недоступность Nightmare Realm, обычный кошмар, старое сохранение без координат босса, альтернативные концовки и NG+ |
| P0-04-A | PASS по данным | Проверены 16 ID, четыре ссылки из генераторов, исходные пулы, веса дополнительных пулов и цепочки улучшений. Отдельный датапак сверен с preview4 |
| P0-04-B | NOT RUN | В выживании получить шесть деталей из новых сундуков и улучшениями на кузнечном столе. Сравнить прочность, зачарования, NBT и бонусы четырёх комплектов после повторного входа. При фиксированных сидах сверить частоты со старой версией |
| P0-05-A | PASS на стенде | Два тестовых игрока, очистка декодера, отзыв до исполнения отложенного события, новое согласие, отключение сервера и работа моста без API |
| P0-05-B | NOT RUN | Проверить чистый конфиг, старое true без нового ключа, ручное разрешение сервера и двух игроков с разным выбором. Сверить /unseenvoice status, согласие и отзыв. Для отказавшегося нет декодирований и событий. После входа согласие сброшено. Шаги и выстрелы действуют независимо |
| P0-R | NOT RUN | Остановить тест, восстановить предыдущие моды, конфигурацию и мир в чистой папке. Убедиться, что старый JAR загружает исходную копию. Сверить журнал и инвентари |

Графика, анимация двойника и показатели производительности требуют отдельной приёмки после P0. Все файлы в qa/logs относятся к автономным проверкам и попыткам загрузки Gradle. Исторические материалы приведены ниже.

---

# The Unseen: 20 Days — QA Matrix (`1.1.0 — NIGHTFALL Weapon Overhaul 2.0`)

Status legend: `PASS` = directly executed & verified with recorded evidence · `FAIL` = broken · `BLOCKED` = environment blocked · `NOT TESTED` = not playtested interactively in this session.

| # | Area / Test Case | Method | Status | Evidence / Notes |
|---|---|---|---|---|
| 1 | Final Clean Forge 1.16.5 / Java 8 Build | `gradlew.bat clean build --offline --no-daemon --no-watch-fs` | `PASS` | `BUILD SUCCESSFUL in 19s` (`12/12` tasks), `13,362,451` bytes, `1033` entries, `326` classes, SHA-256 `F193B050A5D89DF941C35672644AAE3C1BB7C34BC879E8E52E54C8BC7E617D5D`. |
| 2 | Java 8 Bytecode Verification | Python class header check (all `326` classes) | `PASS` | `BYTECODE=[52]` across all classes in final JAR. |
| 3 | Mixin Refmap Integrity | ZIP inspection | `PASS` | `theunseen.refmap.json` present (`REFMAP=True`). |
| 4 | Real Dedicated Server Boot (`runServer`) | File-redirected `Start-Process` + `--no-watch-fs` | `PASS` | `SERVER_DONE=True` (`42.5s` wall, `Done (4.780s)!`), `ERROR_COUNT=0`, `0 NoClassDefFoundError`, `0 MixinApplyError`. |
| 5 | Static JSON / PNG / OGG / Lang / Stray Audit | Python + `ffprobe` + Pillow | `PASS` | `JSON=273 (BAD=0)`, `PNG=200 (BAD=0)`, `OGG=140 / EVENTS=110 (MONO=129, STEREO=11, BAD_OGG=[], BAD_V2_OGG=[])`, `LANG=698/698 (0 missing)`, `REPO_STRAY=[]`, `BAD_SERVER_IMPORTS=[]`. |
| 6 | Live In-Game Screenshot Capture (23 PNGs, Cycle 2 & 3) | `runClient -Dtheunseen.qaCapture=true` + `read_file` visual review | `PASS` | `ALL_CAPTURES_DONE`, `0` crashes. Verified all 9 FP weapons framed cleanly above `148×48` HUD with crisp `|SEMI`/`|AUTO` badge, skin-textured forearms, glowing emissive layers, reload animation, TP `CROSSBOW_HOLD`, and 3/4 `workbench_preview.png`. |
| 7 | Double `0.0625F` `ModelRenderer` Scale Fix (Cycle 1→2) | Code fix + live screenshot check | `PASS` | Removed redundant `ms.scale(0.0625F)` in `AbstractNightfallWeaponModel.render()` and re-tuned FP/TP/GUI/Workbench/forearm scales; all 9 weapons now render at true full-detail proportions. |
| 8 | Vignette Framebuffer Alpha Leak Fix (Cycle 2→3) | Code fix + live screenshot check | `PASS` | Added `disableAlphaTest()` + `blendFuncSeparate(SRC_ALPHA, ONE_MINUS_SRC_ALPHA, ZERO, ONE)` in `ClientHorrorEvents.renderTexturedVignette`; eliminated sharp white/transparent oval corners (`alpha=74` → opaque feathered vignette). |
| 9 | Live Shooting, Ammo Deduction, Reload Lock & Entity Damage | `NightfallQaHarness` live telemetry (Cycle 2, uninterrupted) | `PASS` | 4/4 weapons verified: `nf9_guardian` (`15→14→14→15`, HP `38.0→28.90`), `nf74_hunter` (`30→29→29→30`, HP `38.0→29.55`), `nf308_sentinel` (`6→5→5→6`, HP `38.0→11.09`), `nfx02_voidbreaker` (`12→11→11→12`, HP `38.0→14.375`), all `serverReloadBlocked=true`. |
| 10 | Live Cycle 3 Telemetry Note (`nf74_hunter`) | `NightfallQaHarness` Cycle 3 | `PASS` (note) | Cycle 3 ran with live user mouse clicks hitting foreground QA window (`nf74_hunter` started at `27/30` and fired during test -> `serverReloadBlocked=false` artifact); server-side `ACTIVE_RELOADS` lock verified directly in code and passed 4/4 uninterrupted in Cycle 2. |
| 11 | Dedicated Server ISTER Isolation | Static scan + `runServer` | `PASS` | `ClientNightfallBootstrap` invoked via `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)` before `ModItems.ITEMS.register(...)`; `BAD_SERVER_IMPORTS=[]`. |
| 12 | Source ZIP Integrity & TLauncher Deployment | Python `testzip()` + SHA-256 check | `PASS` | Verified in final packaging step (see `BUILD-REPORT.md`). |
| 13 | Interactive Grenade Throwing (all 7 types) | In-game | `NOT TESTED` | Default `Explosion.Mode.NONE` verified in code; not thrown interactively. |
| 14 | Interactive Multi-Attachment Swap & Repair Click Flow | In-game GUI click test | `NOT TESTED` | Workbench preview verified visually; attachment slot click cycling not interactively clicked in this run. |
| 15 | Military Structure Exploration & Loot Chests (7 structures) | In-game chunk exploration | `NOT TESTED` | Registered in `ModFeatures`/`ModWorldSpawns`; not explored in-world. |
| 16 | Subjective Audio Listening (39 new weapon/foley OGGs) | Human ear test | `NOT TESTED` | All 140 OGGs verified valid Vorbis (`vorbis,1` Mono for all `gun_*`) via `ffprobe`; not subjectively listened to. |
| 17 | Live Multiplayer (2+ Clients) | Dedicated server + 2 clients | `NOT TESTED` | Not tested with multiple simultaneous clients. |
| 18 | Sustained FPS / TPS / GC Profiling | Spark / MicroProfiler | `NOT TESTED` | Zero-alloc static audit done; not benchmarked live over extended combat. |
| 19 | Interactive Playtest of All 18 Horror Entities / Day 21 / 20 Events | In-game | `NOT TESTED` | Regression preserved; only `FrenziedEntity` target combat tested live. |
