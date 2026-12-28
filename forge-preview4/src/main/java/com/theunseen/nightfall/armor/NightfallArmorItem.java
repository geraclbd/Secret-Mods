package com.theunseen.nightfall.armor;

import com.theunseen.TheUnseenMod;
import com.theunseen.client.nightfall.NightfallArmorModel;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
 * Custom 3D tactical armor item (MK-I .. MK-IV) using NightfallArmorModel on client.
 */
public class NightfallArmorItem extends ArmorItem {

    public final int tier;

    public NightfallArmorItem(IArmorMaterial material, int tier, EquipmentSlotType slot, Item.Properties properties) {
        super(material, slot, properties);
        this.tier = tier;
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
        if (tier==4 && slot==EquipmentSlotType.CHEST) {
            int power=stack.hasTag()?stack.getTag().getInt("ExoEnergy"):0;
            if (power<=250) return TheUnseenMod.MOD_ID+":textures/models/armor/nightfall_mk4_"+(power<=0?"off":"warning")+".png";
        }
        int layer = (slot == EquipmentSlotType.LEGS) ? 2 : 1;
        return TheUnseenMod.MOD_ID + ":textures/models/armor/nightfall_mk" + this.tier + "_layer_" + layer + ".png";
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    @Override
    @SuppressWarnings("unchecked")
    public <A extends BipedModel<?>> A getArmorModel(LivingEntity entityLiving, ItemStack itemStack,
                                                     EquipmentSlotType armorSlot, A _default) {
        return (A) NightfallArmorModel.getFor(this.tier, armorSlot);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.armor.mk" + this.tier).withStyle(TextFormatting.GRAY));
        if (this.tier == 4 && this.slot == EquipmentSlotType.CHEST) {
            int energy = stack.hasTag() ? stack.getTag().getInt("ExoEnergy") : 0;
            tooltip.add(new StringTextComponent("EXO ENERGY: " + energy + " / 1000").withStyle(TextFormatting.AQUA));
        }
    }
}
