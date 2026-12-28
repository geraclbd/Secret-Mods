package com.theunseen.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;

/** Day 13. Accessed only by the client packet, render and tick handlers. */
final class FarmIllusion {
    private FarmIllusion() {}

    // No persistent flags. Never touch server entities or real invisibility effects.
    private static final java.util.List<AnimalEntity> hiddenAnimals = new java.util.ArrayList<>(6);
    private static ClientWorld illusionWorld;
    private static int illusionTicks;

    static void clearFarmIllusion() {
        hiddenAnimals.clear();
        illusionWorld = null;
        illusionTicks = 0;
    }

    static void beginFarmIllusion(int ticks) {
        clearFarmIllusion();
        Minecraft mc = Minecraft.getInstance();
        ClientWorld world = mc.level;
        if (ticks <= 0 || world == null || mc.player == null) return;
        for (AnimalEntity animal : world.getEntitiesOfClass(AnimalEntity.class,
                mc.player.getBoundingBox().inflate(28.0D), a -> a.isAlive() && !a.hasCustomName())) {
            if (animal instanceof TameableEntity && ((TameableEntity)animal).isTame()) continue;
            hiddenAnimals.add(animal);
            for (int i = 0; i < 10; i++) {
                world.addParticle(net.minecraft.particles.ParticleTypes.LARGE_SMOKE,
                        animal.getX(), animal.getY() + 0.45D, animal.getZ(),
                        Math.cos(i * 2.4D) * 0.07D, 0.05D, Math.sin(i * 2.4D) * 0.07D);
            }
            if (hiddenAnimals.size() == 6) break;
        }
        illusionTicks = Math.min(100, ticks);
        illusionWorld = world;
    }

    static boolean hides(LivingEntity animal) {
        if (illusionTicks <= 0 || Minecraft.getInstance().level != illusionWorld) return false;
        // Entity IDs may be reused when a chunk reloads. Only hide the original instance.
        for (int i = 0; i < hiddenAnimals.size(); i++) if (hiddenAnimals.get(i) == animal) return true;
        return false;
    }

    static void tick(Minecraft mc) {
        ClientWorld world = mc.level;
        if (illusionTicks > 0) {
            if (world == null || mc.player == null || world != illusionWorld) {
                if (ClientHorrorState.absoluteSilenceTicks <= illusionTicks) {
                    ClientHorrorState.absoluteSilenceTicks = 0;
                    ClientHorrorState.absoluteSilenceStrength = 0.0F;
                }
                clearFarmIllusion();
            } else if (!mc.isPaused()) {
                hiddenAnimals.removeIf(a -> !a.isAlive() || world.getEntity(a.getId()) != a);
                if (--illusionTicks == 0 || hiddenAnimals.isEmpty()) clearFarmIllusion();
            }
        }
    }
}
