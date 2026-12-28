package com.theunseen.compat.voicechat;

import com.theunseen.TheUnseenMod;
import net.minecraftforge.fml.ModList;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Безопасный шлюз к мягкой зависимости Simple Voice Chat.
 * НЕ содержит прямых импортов или байткод-ссылок на de.maxhenkel.voicechat.* или
 * UnseenVoicechatPlugin, чтобы гарантировать 0 NoClassDefFoundError без мода voicechat.
 */
public final class VoicechatCompat {

    private static final String PLUGIN_CLASS = "com.theunseen.compat.voicechat.UnseenVoicechatPlugin";
    private static boolean warnedReflectionFailure = false;

    private VoicechatCompat() {
    }

    public static boolean isVoicechatLoaded() {
        try {
            ModList list = ModList.get();
            return list != null && list.isLoaded("voicechat");
        } catch (Throwable t) {
            return false;
        }
    }

    public static void onPlayerLogout(@Nullable UUID playerId) {
        if (playerId == null) return;
        VoiceConsent.revoke(playerId);
        if (!isVoicechatLoaded()) return;
        try {
            Class<?> pluginClass = Class.forName(PLUGIN_CLASS);
            Method method = pluginClass.getMethod("cleanupPlayer", UUID.class);
            method.invoke(null, playerId);
        } catch (Throwable t) {
            logReflectionWarning("Failed to clean up voicechat decoder for player", t);
        }
    }

    public static void disableIfNeeded() {
        if (!com.theunseen.config.ModConfig.isVoicechatIntegrationEnabled() && VoiceConsent.hasAny()) {
            shutdownIfLoaded();
        }
    }

    public static void shutdownIfLoaded() {
        VoiceConsent.clear();
        if (!isVoicechatLoaded()) {
            return;
        }
        try {
            Class<?> pluginClass = Class.forName(PLUGIN_CLASS);
            Method method = pluginClass.getMethod("cleanupDecoders");
            method.invoke(null);
        } catch (Throwable t) {
            logReflectionWarning("Failed to clean up voicechat decoders on shutdown", t);
        }
    }

    private static void logReflectionWarning(String msg, Throwable t) {
        if (!warnedReflectionFailure) {
            warnedReflectionFailure = true;
            TheUnseenMod.LOGGER.warn("The Unseen: {} (Simple Voice Chat integration degraded safely).", msg, t);
        }
    }
}
