package com.theunseen.client.nightfall.anim;
import dev.tr7zw.firstperson.api.*;
import net.minecraft.client.Minecraft;
/** Yield the camera only while a custom viewmodel draws hands. */
final class FirstPersonLink implements ActivationHandler {
    static void install(){FirstPersonAPI.registerPlayerHandler(new FirstPersonLink());}
    public boolean preventFirstperson(){return ClientMotion.customCamera(Minecraft.func_71410_x().field_71439_g);}
}
