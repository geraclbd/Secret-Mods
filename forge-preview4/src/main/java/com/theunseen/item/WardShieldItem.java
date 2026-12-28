package com.theunseen.item;

import com.theunseen.init.ModItems;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Тяжёлый Щит Изгнанника:
 * - Не пробивается способностью disableShield у сущностей мода;
 * - При блоке удара ужаса отбрасывает ближайших монстров световой волной (обработка в HorrorEventHandler).
 */
public class WardShieldItem extends ShieldItem {

    public WardShieldItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.SHADOW_REMNANT.get() || super.isValidRepairItem(toRepair, repair);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.ward_shield").withStyle(TextFormatting.AQUA));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.ward_shield.lore").withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
    }
}
