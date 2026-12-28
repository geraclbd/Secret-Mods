package com.theunseen.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;

/** Day 13. Accessed only by the client packet, render and tick handlers. */
public final class FarmIllusion {
    private FarmIllusion() {}
    public static void onCue(int type, int duration, int mode) {
        if (type == 6 && mode == 2) beginFarmIllusion(duration);
        else if (type == 6 && duration == 0) clearFarmIllusion();
    }

    public static void render(net.minecraftforge.client.event.RenderLivingEvent.Pre<?,?> event) {
        if (illusionTicks > 0 && hides(event.getEntity())) event.setCanceled(true);
    }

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
            if (animal instanceof TameableEntity || animal instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity) continue;
            hiddenAnimals.add(animal);
            // Motion2 already emits shadow smoke on the server.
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

    public static void tick(Minecraft mc) {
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
