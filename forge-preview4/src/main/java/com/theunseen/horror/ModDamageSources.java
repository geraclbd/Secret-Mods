package com.theunseen.horror;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;

import javax.annotation.Nullable;

public final class ModDamageSources {

    private ModDamageSources() {
    }

    public static DamageSource unseenGaze(Entity attacker) {
        return new EntityDamageSource("theunseen.unseen_gaze", attacker);
    }

    public static DamageSource nightmareConsume(@Nullable Entity attacker) {
        if (attacker != null) {
            return new EntityDamageSource("theunseen.nightmare_consume", attacker);
        }
        return new DamageSource("theunseen.nightmare_consume");
    }

    public static DamageSource horrorGodWrath(Entity attacker) {
        return new EntityDamageSource("theunseen.horror_god_wrath", attacker).bypassArmor();
    }

    public static DamageSource crawlerAmbush(Entity attacker) {
        return new EntityDamageSource("theunseen.crawler_ambush", attacker);
    }

    public static DamageSource mimicDeception(Entity attacker) {
        return new EntityDamageSource("theunseen.mimic_deception", attacker);
    }

    public static DamageSource facelessTerror(Entity attacker) {
        return new EntityDamageSource("theunseen.faceless_terror", attacker);
    }

    public static DamageSource hollowStrike(Entity attacker) {
        return new EntityDamageSource("theunseen.hollow_strike", attacker);
    }

    public static DamageSource smilingPursuit(Entity attacker) {
        return new EntityDamageSource("theunseen.smiling_pursuit", attacker);
    }

    public static DamageSource ceilingAmbush(Entity attacker) {
        return new EntityDamageSource("theunseen.ceiling_ambush", attacker);
    }

    public static DamageSource sleeplessNightmare(Entity attacker) {
        return new EntityDamageSource("theunseen.sleepless_nightmare", attacker);
    }

    public static DamageSource rootbornSnare(Entity attacker) {
        return new EntityDamageSource("theunseen.rootborn_snare", attacker);
    }

    public static DamageSource thousandEyesGaze(Entity attacker) {
        return new EntityDamageSource("theunseen.thousand_eyes_gaze", attacker);
    }

    public static DamageSource errorCorruption(Entity attacker) {
        return new EntityDamageSource("theunseen.error_corruption", attacker);
    }

    public static DamageSource weepingGrasp(Entity attacker) {
        return new EntityDamageSource("theunseen.weeping_grasp", attacker);
    }

    public static DamageSource otherYouBetrayal(Entity attacker) {
        return new EntityDamageSource("theunseen.other_you_betrayal", attacker);
    }

    public static DamageSource nothingVoid(Entity attacker) {
        return new EntityDamageSource("theunseen.nothing_void", attacker).bypassArmor();
    }
}
