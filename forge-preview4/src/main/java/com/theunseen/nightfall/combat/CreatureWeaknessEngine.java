package com.theunseen.nightfall.combat;

import com.theunseen.entity.CeilingDwellerEntity;
import com.theunseen.entity.ColossusEntity;
import com.theunseen.entity.CrawlerEntity;
import com.theunseen.entity.ErrorEntity;
import com.theunseen.entity.FacelessEntity;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HollowEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.NothingEntity;
import com.theunseen.entity.RootbornEntity;
import com.theunseen.entity.ThousandEyesEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.entity.ai.HorrorAIState;
import com.theunseen.nightfall.weapon.NightfallAmmoType;
import com.theunseen.nightfall.weapon.NightfallWeaponSpec;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Server-authoritative creature weakness matrix & gunfire noise reaction engine.
 * Preserves horror tension: gunfire attracts horrors, bosses signal phase invulnerability clearly,
 * and every creature reacts distinctly to ammo categories.
 */
public final class CreatureWeaknessEngine {

    private CreatureWeaknessEngine() {
    }

    public static float computeAdjustedDamage(LivingEntity target, NightfallAmmoType ammo,
                                              @Nullable NightfallWeaponSpec weapon, float baseDamage,
                                              @Nullable ServerPlayerEntity shooter) {
        if (target == null || !Float.isFinite(baseDamage) || baseDamage <= 0.0F) {
            return 0.0F;
        }
        float mult = ammo.baseDamageMultiplier;

        if (target instanceof ColossusEntity) {
            if (weapon != NightfallWeaponSpec.NFX01_OBLIVION && weapon != NightfallWeaponSpec.NFX02_VOIDBREAKER) {
                if (shooter != null) {
                    shooter.displayClientMessage(new TranslationTextComponent("message.theunseen.nf_immune_colossus")
                            .withStyle(TextFormatting.GRAY), true);
                }
                return 0.0F;
            }
            return baseDamage * 0.25F;
        }

        if (target instanceof UnseenEntity) {
            if (ammo == NightfallAmmoType.ULTRAVIOLET) {
                mult *= 1.55F;
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 1, false, true));
                target.addEffect(new EffectInstance(Effects.GLOWING, 50, 0, false, false));
            } else if (ammo == NightfallAmmoType.STANDARD) {
                mult *= 0.65F;
            }
        } else if (target instanceof FrenziedEntity) {
            if (ammo == NightfallAmmoType.STANDARD || ammo == NightfallAmmoType.ARMOR_PIERCING) {
                mult *= 1.30F;
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 25, 1, false, true));
            }
        } else if (target instanceof CrawlerEntity || target instanceof CeilingDwellerEntity) {
            if (ammo == NightfallAmmoType.EMP || ammo == NightfallAmmoType.ULTRAVIOLET || ammo == NightfallAmmoType.ARMOR_PIERCING) {
                mult *= 1.30F;
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 45, 2, false, true));
            }
        } else if (target instanceof FacelessEntity) {
            if (ammo == NightfallAmmoType.ANTI_PARANORMAL || ammo == NightfallAmmoType.EMP) {
                mult *= 1.35F;
            } else if (ammo == NightfallAmmoType.STANDARD) {
                mult *= 0.50F;
            }
        } else if (target instanceof HollowEntity) {
            if (ammo == NightfallAmmoType.SILVER || ammo == NightfallAmmoType.ARMOR_PIERCING || ammo == NightfallAmmoType.STANDARD) {
                mult *= 1.35F;
            }
        } else if (target instanceof RootbornEntity) {
            if (ammo == NightfallAmmoType.ENERGY || ammo == NightfallAmmoType.ULTRAVIOLET) {
                mult *= 1.50F;
                target.setSecondsOnFire(3);
            } else if (ammo == NightfallAmmoType.STANDARD) {
                mult *= 0.70F;
            }
        } else if (target instanceof ErrorEntity) {
            if (ammo == NightfallAmmoType.EMP) {
                mult *= 1.65F;
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2, false, true));
            } else if (ammo == NightfallAmmoType.STANDARD) {
                mult *= 0.55F;
            }
        } else if (target instanceof ThousandEyesEntity) {
            if (ammo == NightfallAmmoType.ULTRAVIOLET || ammo == NightfallAmmoType.ENERGY) {
                mult *= 1.45F;
                target.addEffect(new EffectInstance(Effects.BLINDNESS, 50, 0, false, true));
                if (target instanceof AbstractAdvancedHorrorEntity) {
                    ((AbstractAdvancedHorrorEntity) target).setAIState(HorrorAIState.RETREATING);
                }
            }
        } else if (target instanceof HorrorGodEntity) {
            if (ammo == NightfallAmmoType.ANTI_PARANORMAL) {
                mult *= 1.40F;
            } else if (ammo == NightfallAmmoType.VOID_ENERGY) {
                mult *= 1.25F;
            } else {
                mult *= 0.45F;
            }
        } else if (target instanceof NothingEntity) {
            if (ammo == NightfallAmmoType.VOID_ENERGY) {
                mult *= 1.60F;
            } else if (ammo == NightfallAmmoType.ANTI_PARANORMAL) {
                mult *= 1.10F;
            } else {
                mult *= 0.25F;
                if (shooter != null && ammo != NightfallAmmoType.VOID_ENERGY) {
                    shooter.displayClientMessage(new TranslationTextComponent("message.theunseen.nf_resist_nothing")
                            .withStyle(TextFormatting.DARK_PURPLE), true);
                }
            }
        }

        return Math.max(0.5F, Math.min(80.0F, baseDamage * mult));
    }

    public static void onGunfireAlert(ServerWorld world, ServerPlayerEntity shooter, float noiseRadius) {
        if (world == null || shooter == null || !Float.isFinite(noiseRadius) || noiseRadius <= 1.0F) {
            return;
        }
        BlockPos pos = shooter.blockPosition();
        double r = Math.min(64.0D, noiseRadius);
        FrenziedEntity.alertSoundNearby(world, pos, r, shooter);
        CrawlerEntity.alertSoundNearby(world, pos, r * 0.85D, shooter);

        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(r);
        List<AbstractAdvancedHorrorEntity> list = world.getEntitiesOfClass(
                AbstractAdvancedHorrorEntity.class, box, AbstractAdvancedHorrorEntity::isAlive);
        float loudness = Math.min(1.0F, noiseRadius / 32.0F);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).onNoiseHeard(pos, loudness);
        }
        // Feed gunfire noise into Horror Director tension (suppressed guns stay much quieter)
        com.theunseen.horror.HorrorPacingEngine.addGunfireTension(shooter.getUUID(), loudness * 1.8F);
    }

    public static String getWeaknessKey(Entity entity) {
        if (entity instanceof UnseenEntity) return "weakness.theunseen.unseen";
        if (entity instanceof FrenziedEntity) return "weakness.theunseen.frenzied";
        if (entity instanceof CrawlerEntity) return "weakness.theunseen.crawler";
        if (entity instanceof FacelessEntity) return "weakness.theunseen.faceless";
        if (entity instanceof HollowEntity) return "weakness.theunseen.hollow";
        if (entity instanceof RootbornEntity) return "weakness.theunseen.rootborn";
        if (entity instanceof ErrorEntity) return "weakness.theunseen.error";
        if (entity instanceof ThousandEyesEntity) return "weakness.theunseen.thousand_eyes";
        if (entity instanceof ColossusEntity) return "weakness.theunseen.colossus";
        if (entity instanceof HorrorGodEntity) return "weakness.theunseen.horror_god";
        if (entity instanceof NothingEntity) return "weakness.theunseen.the_nothing";
        return "weakness.theunseen.generic";
    }
}
