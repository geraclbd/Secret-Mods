package com.theunseen.client.nightfall;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public final class NightfallKeybinds {

    private static final String CATEGORY = "key.categories.theunseen.nightfall";

    public static KeyBinding RELOAD;
    public static KeyBinding FIRE_MODE;
    public static KeyBinding INSPECT;
    public static KeyBinding MELEE;
    public static KeyBinding EXO_PULSE;

    private static boolean registered = false;

    private NightfallKeybinds() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        RELOAD = new KeyBinding("key.theunseen.nf_reload", GLFW.GLFW_KEY_R, CATEGORY);
        FIRE_MODE = new KeyBinding("key.theunseen.nf_firemode", GLFW.GLFW_KEY_B, CATEGORY);
        INSPECT = new KeyBinding("key.theunseen.nf_inspect", GLFW.GLFW_KEY_X, CATEGORY);
        MELEE = new KeyBinding("key.theunseen.nf_melee", GLFW.GLFW_KEY_V, CATEGORY);
        EXO_PULSE = new KeyBinding("key.theunseen.nf_exopulse", GLFW.GLFW_KEY_G, CATEGORY);

        ClientRegistry.registerKeyBinding(RELOAD);
        ClientRegistry.registerKeyBinding(FIRE_MODE);
        ClientRegistry.registerKeyBinding(INSPECT);
        ClientRegistry.registerKeyBinding(MELEE);
        ClientRegistry.registerKeyBinding(EXO_PULSE);
    }
}
