package com.theunseen.nightfall.weapon;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Full Nightfall firearm item storing magazine ammo, selected ammo type, fire mode,
 * heat, jam status, and 4 attachment slots strictly inside server-controlled NBT.
 */
public class NightfallWeaponItem extends Item {

    public static final String NBT_AMMO = "NfAmmo";
    public static final String NBT_AMMO_TYPE = "NfAmmoType";
    public static final String NBT_AUTO_MODE = "NfAuto";
    public static final String NBT_HEAT = "NfHeat";
    public static final String NBT_JAMMED = "NfJammed";

    public final NightfallWeaponSpec spec;

    public NightfallWeaponItem(NightfallWeaponSpec spec, Item.Properties properties) {
        super(com.theunseen.network.ClientPacketBridge.attachNightfallWeaponISTER(properties.durability(spec.durability)));
        this.spec = spec;
    }

    public static int getEffectiveMagCapacity(ItemStack stack, NightfallWeaponSpec spec) {
        int cap = spec.magCapacity;
        NightfallAttachment mag = getAttachment(stack, NightfallAttachment.Slot.MAGAZINE);
        if (mag != null && mag.magBonusPct > 0) {
            cap = Math.round(cap * (1.0F + mag.magBonusPct / 100.0F));
        }
        return Math.max(1, cap);
    }

    public static int getAmmo(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return (tag != null && tag.contains(NBT_AMMO)) ? Math.max(0, tag.getInt(NBT_AMMO)) : 0;
    }

    public static void setAmmo(ItemStack stack, int ammo, NightfallWeaponSpec spec) {
        stack.getOrCreateTag().putInt(NBT_AMMO, Math.max(0, Math.min(getEffectiveMagCapacity(stack, spec), ammo)));
    }

    public static NightfallAmmoType getAmmoType(ItemStack stack, NightfallWeaponSpec spec) {
        CompoundNBT tag = stack.getTag();
        if (tag != null && tag.contains(NBT_AMMO_TYPE)) {
            NightfallAmmoType t = NightfallAmmoType.fromId(tag.getString(NBT_AMMO_TYPE));
            if (spec.allowedAmmo.contains(t)) {
                return t;
            }
        }
        return spec.defaultAmmo;
    }

    public static void setAmmoType(ItemStack stack, NightfallAmmoType type) {
        if (type != null) {
            stack.getOrCreateTag().putString(NBT_AMMO_TYPE, type.id);
        }
    }

    public static boolean isAutoMode(ItemStack stack, NightfallWeaponSpec spec) {
        if (!spec.autoCapable) {
            return false;
        }
        CompoundNBT tag = stack.getTag();
        return tag != null && tag.getBoolean(NBT_AUTO_MODE);
    }

    public static void setAutoMode(ItemStack stack, boolean auto) {
        stack.getOrCreateTag().putBoolean(NBT_AUTO_MODE, auto);
    }

    public static float getHeat(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        float h = (tag != null) ? tag.getFloat(NBT_HEAT) : 0.0F;
        return Float.isFinite(h) ? Math.max(0.0F, Math.min(100.0F, h)) : 0.0F;
    }

    public static void setHeat(ItemStack stack, float heat) {
        stack.getOrCreateTag().putFloat(NBT_HEAT, Float.isFinite(heat) ? Math.max(0.0F, Math.min(100.0F, heat)) : 0.0F);
    }

    public static boolean isJammed(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag != null && tag.getBoolean(NBT_JAMMED);
    }

    public static void setJammed(ItemStack stack, boolean jammed) {
        stack.getOrCreateTag().putBoolean(NBT_JAMMED, jammed);
    }

    @Nullable
    public static NightfallAttachment getAttachment(ItemStack stack, NightfallAttachment.Slot slot) {
        CompoundNBT tag = stack.getTag();
        if (tag == null || !tag.contains(slot.nbtKey)) {
            return null;
        }
        NightfallAttachment a = NightfallAttachment.fromId(tag.getString(slot.nbtKey));
        return (a != null && a.slot == slot) ? a : null;
    }

    public static void setAttachment(ItemStack stack, NightfallAttachment.Slot slot, @Nullable NightfallAttachment att) {
        if (att == null) {
            if (stack.hasTag()) {
                stack.getTag().remove(slot.nbtKey);
            }
        } else if (att.slot == slot) {
            stack.getOrCreateTag().putString(slot.nbtKey, att.id);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        int cap = getEffectiveMagCapacity(stack, this.spec);
        int cur = getAmmo(stack);
        NightfallAmmoType at = getAmmoType(stack, this.spec);
        tooltip.add(new StringTextComponent("DMG " + String.format("%.1f", this.spec.damage)
                + (this.spec.pellets > 1 ? ("x" + this.spec.pellets) : "")
                + " | MAG " + cur + "/" + cap).withStyle(TextFormatting.GOLD));
        tooltip.add(new TranslationTextComponent("item.theunseen." + at.itemId).withStyle(at.color));
        if (isJammed(stack)) {
            tooltip.add(new TranslationTextComponent("tooltip.theunseen.nf_jammed").withStyle(TextFormatting.RED, TextFormatting.BOLD));
        }
        String modeKey = isAutoMode(stack, this.spec) ? "hud.theunseen.mode_auto" : "hud.theunseen.mode_semi";
        tooltip.add(new TranslationTextComponent(modeKey).withStyle(TextFormatting.GRAY));
        for (NightfallAttachment.Slot s : NightfallAttachment.Slot.values()) {
            NightfallAttachment a = getAttachment(stack, s);
            if (a != null) {
                tooltip.add(new StringTextComponent("+ ").append(new TranslationTextComponent("item.theunseen." + a.itemId)).withStyle(TextFormatting.AQUA));
            }
        }
    }
}
