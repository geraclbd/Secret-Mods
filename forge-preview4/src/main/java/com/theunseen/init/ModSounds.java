package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModSounds {

    private ModSounds() {
    }

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TheUnseenMod.MOD_ID);

    public static final RegistryObject<SoundEvent> HEARTBEAT = registerSound("heartbeat");
    public static final RegistryObject<SoundEvent> WHISPER = registerSound("whisper");
    public static final RegistryObject<SoundEvent> SCREAMER = registerSound("screamer");
    public static final RegistryObject<SoundEvent> GOD_ROAR = registerSound("god_roar");
    public static final RegistryObject<SoundEvent> STATIC_HIT = registerSound("static_hit");
    public static final RegistryObject<SoundEvent> FOOTSTEP_ANOMALY = registerSound("footstep_anomaly");
    public static final RegistryObject<SoundEvent> FRENZIED_IDLE = registerSound("frenzied_idle");
    public static final RegistryObject<SoundEvent> FRENZIED_SHRIEK = registerSound("frenzied_shriek");
    public static final RegistryObject<SoundEvent> FRENZIED_DASH = registerSound("frenzied_dash");
    public static final RegistryObject<SoundEvent> EYE_ACTIVATE = registerSound("eye_activate");
    public static final RegistryObject<SoundEvent> UNSEEN_HURT = registerSound("unseen_hurt");
    public static final RegistryObject<SoundEvent> UNSEEN_DEATH = registerSound("unseen_death");
    public static final RegistryObject<SoundEvent> UNSEEN_ATTACK = registerSound("unseen_attack");
    public static final RegistryObject<SoundEvent> GOD_HURT = registerSound("god_hurt");
    public static final RegistryObject<SoundEvent> GOD_DEATH = registerSound("god_death");
    public static final RegistryObject<SoundEvent> GOD_AMBIENT = registerSound("god_ambient");

    // Long streaming ambients (Stereo, stream: true)
    public static final RegistryObject<SoundEvent> AMBIENT_BLOOD_MOON = registerSound("ambient_blood_moon");
    public static final RegistryObject<SoundEvent> AMBIENT_EYE_MOON = registerSound("ambient_eye_moon");
    public static final RegistryObject<SoundEvent> AMBIENT_NIGHTMARE_REALM = registerSound("ambient_nightmare_realm");
    public static final RegistryObject<SoundEvent> AMBIENT_DEEP_PARANOIA = registerSound("ambient_deep_paranoia");

    // Cursed lore music discs (Mono, stream: true)
    public static final RegistryObject<SoundEvent> CURSED_DISC_DAY1 = registerSound("cursed_disc_day1");
    public static final RegistryObject<SoundEvent> CURSED_DISC_MINE = registerSound("cursed_disc_mine");
    public static final RegistryObject<SoundEvent> CURSED_DISC_DAY15 = registerSound("cursed_disc_day15");

    // Arsenal, base defense & EMP radio sounds (Mono)
    public static final RegistryObject<SoundEvent> FLASHBANG_BLAST = registerSound("flashbang_blast");
    public static final RegistryObject<SoundEvent> TRAP_SNAP = registerSound("trap_snap");
    public static final RegistryObject<SoundEvent> SALT_BURN = registerSound("salt_burn");
    public static final RegistryObject<SoundEvent> RADIO_STATIC_1 = registerSound("radio_static_1");
    public static final RegistryObject<SoundEvent> RADIO_STATIC_2 = registerSound("radio_static_2");
    public static final RegistryObject<SoundEvent> RADIO_STATIC_3 = registerSound("radio_static_3");

    // v1.1.0 Sound Engine 2.0 — New creatures (Mono 3D)
    public static final RegistryObject<SoundEvent> CRAWLER_IDLE = registerSound("crawler_idle");
    public static final RegistryObject<SoundEvent> CRAWLER_CRAWL = registerSound("crawler_crawl");
    public static final RegistryObject<SoundEvent> CRAWLER_AMBUSH = registerSound("crawler_ambush");
    public static final RegistryObject<SoundEvent> CRAWLER_HURT = registerSound("crawler_hurt");
    public static final RegistryObject<SoundEvent> CRAWLER_DEATH = registerSound("crawler_death");

    public static final RegistryObject<SoundEvent> MIMIC_LURE = registerSound("mimic_lure");
    public static final RegistryObject<SoundEvent> MIMIC_REVEAL = registerSound("mimic_reveal");
    public static final RegistryObject<SoundEvent> MIMIC_HURT = registerSound("mimic_hurt");
    public static final RegistryObject<SoundEvent> MIMIC_DEATH = registerSound("mimic_death");

    public static final RegistryObject<SoundEvent> WATCHER_APPEAR = registerSound("watcher_appear");
    public static final RegistryObject<SoundEvent> WATCHER_STARE = registerSound("watcher_stare");
    public static final RegistryObject<SoundEvent> WATCHER_VANISH = registerSound("watcher_vanish");

    // v1.1.0 Structures, rituals, journal (Mono) & dynamic themes (Stereo, stream: true)
    public static final RegistryObject<SoundEvent> AMBIENT_STRUCTURE_CREAK = registerSound("ambient_structure_creak");
    public static final RegistryObject<SoundEvent> AMBIENT_RADIO_TOWER = registerSound("ambient_radio_tower");
    public static final RegistryObject<SoundEvent> RITUAL_COMPLETE = registerSound("ritual_complete");
    public static final RegistryObject<SoundEvent> JOURNAL_PAGE = registerSound("journal_page");
    public static final RegistryObject<SoundEvent> MUSIC_PURSUIT = registerSound("music_pursuit");
    public static final RegistryObject<SoundEvent> MUSIC_HORROR_GOD_BOSS = registerSound("music_horror_god_boss");

    // Advanced Entity Expansion — 24 Mono 3D entity/world sounds + 2 Stereo streaming tracks
    public static final RegistryObject<SoundEvent> FACELESS_BREATH = registerSound("faceless_breath");
    public static final RegistryObject<SoundEvent> FACELESS_CREAK = registerSound("faceless_creak");
    public static final RegistryObject<SoundEvent> FACELESS_STEP = registerSound("faceless_step");

    public static final RegistryObject<SoundEvent> HOLLOW_PICKAXE = registerSound("hollow_pickaxe");
    public static final RegistryObject<SoundEvent> HOLLOW_IDLE = registerSound("hollow_idle");
    public static final RegistryObject<SoundEvent> HOLLOW_ATTACK = registerSound("hollow_attack");

    public static final RegistryObject<SoundEvent> SMILING_WHISPER = registerSound("smiling_whisper");
    public static final RegistryObject<SoundEvent> SMILING_LUNGE = registerSound("smiling_lunge");

    public static final RegistryObject<SoundEvent> CEILING_SCRAPE = registerSound("ceiling_scrape");
    public static final RegistryObject<SoundEvent> CEILING_CLICK = registerSound("ceiling_click");
    public static final RegistryObject<SoundEvent> CEILING_DROP = registerSound("ceiling_drop");

    public static final RegistryObject<SoundEvent> SLEEPLESS_TWITCH = registerSound("sleepless_twitch");
    public static final RegistryObject<SoundEvent> SLEEPLESS_AWAKE = registerSound("sleepless_awake");

    public static final RegistryObject<SoundEvent> ROOTBORN_SNAP = registerSound("rootborn_snap");
    public static final RegistryObject<SoundEvent> ROOTBORN_CREAK = registerSound("rootborn_creak");

    public static final RegistryObject<SoundEvent> THOUSAND_EYES_HUM = registerSound("thousand_eyes_hum");
    public static final RegistryObject<SoundEvent> THOUSAND_EYES_BLINK = registerSound("thousand_eyes_blink");

    public static final RegistryObject<SoundEvent> ERROR_GLITCH = registerSound("error_glitch");
    public static final RegistryObject<SoundEvent> ERROR_CORRUPT = registerSound("error_corrupt");

    public static final RegistryObject<SoundEvent> WEEPING_CRY = registerSound("weeping_cry");
    public static final RegistryObject<SoundEvent> WEEPING_SOB_STOP = registerSound("weeping_sob_stop");

    public static final RegistryObject<SoundEvent> COLOSSUS_HORN = registerSound("colossus_horn");
    public static final RegistryObject<SoundEvent> COLOSSUS_STEP = registerSound("colossus_step");

    public static final RegistryObject<SoundEvent> OTHER_YOU_SHIFT = registerSound("other_you_shift");
    public static final RegistryObject<SoundEvent> AMBIENT_DAY21_VOID = registerSound("ambient_day21_void");
    public static final RegistryObject<SoundEvent> MUSIC_NOTHING_BOSS = registerSound("music_nothing_boss");

    // Project NIGHTFALL — 16 Mono 3D tactical weapon, grenade & detector sounds
    public static final RegistryObject<SoundEvent> GUN_PISTOL = registerSound("gun_pistol");
    public static final RegistryObject<SoundEvent> GUN_SHOTGUN = registerSound("gun_shotgun");
    public static final RegistryObject<SoundEvent> GUN_RIFLE = registerSound("gun_rifle");
    public static final RegistryObject<SoundEvent> GUN_SMG = registerSound("gun_smg");
    public static final RegistryObject<SoundEvent> GUN_SNIPER = registerSound("gun_sniper");
    public static final RegistryObject<SoundEvent> GUN_LMG = registerSound("gun_lmg");
    public static final RegistryObject<SoundEvent> GUN_OBLIVION = registerSound("gun_oblivion");
    public static final RegistryObject<SoundEvent> GUN_VOIDBREAKER = registerSound("gun_voidbreaker");
    public static final RegistryObject<SoundEvent> GUN_SUPPRESSED = registerSound("gun_suppressed");
    public static final RegistryObject<SoundEvent> GUN_RELOAD = registerSound("gun_reload");
    public static final RegistryObject<SoundEvent> GUN_DRYFIRE = registerSound("gun_dryfire");
    public static final RegistryObject<SoundEvent> GRENADE_PIN = registerSound("grenade_pin");
    public static final RegistryObject<SoundEvent> GRENADE_FRAG = registerSound("grenade_frag");
    public static final RegistryObject<SoundEvent> GRENADE_FLASH = registerSound("grenade_flash");
    public static final RegistryObject<SoundEvent> GRENADE_EMP = registerSound("grenade_emp");
    public static final RegistryObject<SoundEvent> DETECTOR_PING = registerSound("detector_ping");

    // Project NIGHTFALL 2.0 — Individual 3-variation weapon audio & mechanical/impact foley (Mono 3D)
    public static final RegistryObject<SoundEvent> GUN_NF9 = registerSound("gun_nf9");
    public static final RegistryObject<SoundEvent> GUN_NF12 = registerSound("gun_nf12");
    public static final RegistryObject<SoundEvent> GUN_NF74 = registerSound("gun_nf74");
    public static final RegistryObject<SoundEvent> GUN_NF416 = registerSound("gun_nf416");
    public static final RegistryObject<SoundEvent> GUN_NF90 = registerSound("gun_nf90");
    public static final RegistryObject<SoundEvent> GUN_NF308 = registerSound("gun_nf308");
    public static final RegistryObject<SoundEvent> GUN_NF249 = registerSound("gun_nf249");
    public static final RegistryObject<SoundEvent> GUN_NFX01 = registerSound("gun_nfx01");
    public static final RegistryObject<SoundEvent> GUN_NFX02 = registerSound("gun_nfx02");

    public static final RegistryObject<SoundEvent> GUN_RELOAD_PISTOL = registerSound("gun_reload_pistol");
    public static final RegistryObject<SoundEvent> GUN_RELOAD_SHOTGUN = registerSound("gun_reload_shotgun");
    public static final RegistryObject<SoundEvent> GUN_RELOAD_RIFLE = registerSound("gun_reload_rifle");
    public static final RegistryObject<SoundEvent> GUN_RELOAD_HEAVY = registerSound("gun_reload_heavy");
    public static final RegistryObject<SoundEvent> GUN_RELOAD_ENERGY = registerSound("gun_reload_energy");
    public static final RegistryObject<SoundEvent> GUN_RELOAD_DONE = registerSound("gun_reload_done");
    public static final RegistryObject<SoundEvent> GUN_MODE_SWITCH = registerSound("gun_mode_switch");
    public static final RegistryObject<SoundEvent> GUN_INSPECT = registerSound("gun_inspect");
    public static final RegistryObject<SoundEvent> GUN_BOLT_CYCLE = registerSound("gun_bolt_cycle");
    public static final RegistryObject<SoundEvent> GUN_JAM = registerSound("gun_jam");
    public static final RegistryObject<SoundEvent> GUN_IMPACT_FLESH = registerSound("gun_impact_flesh");
    public static final RegistryObject<SoundEvent> GUN_IMPACT_STONE = registerSound("gun_impact_stone");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        ResourceLocation id = new ResourceLocation(TheUnseenMod.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> new SoundEvent(id));
    }
}
