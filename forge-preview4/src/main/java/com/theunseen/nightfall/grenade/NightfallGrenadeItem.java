package com.theunseen.nightfall.grenade;

import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class NightfallGrenadeItem extends Item {

    public final NightfallGrenadeType type;

    public NightfallGrenadeItem(NightfallGrenadeType type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            NightfallGrenadeEntity proj = new NightfallGrenadeEntity(world, player, this.type);
            proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, 1.15F, 1.0F);
            world.addFreshEntity(proj);
            world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                    ModSounds.GRENADE_PIN.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            player.getCooldowns().addCooldown(this, 24);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.grenade." + this.type.id).withStyle(TextFormatting.GRAY));
    }
}
