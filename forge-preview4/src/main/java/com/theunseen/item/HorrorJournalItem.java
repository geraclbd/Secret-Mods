package com.theunseen.item;

import com.theunseen.data.HorrorWorldData;
import com.theunseen.horror.SanityManager;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.SyncJournalPacket;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Horror Journal item (theunseen:horror_journal).
 * Right-click sends a server-authoritative SyncJournalPacket opening the client GUI.
 */
public class HorrorJournalItem extends Item {

    public HorrorJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && player instanceof ServerPlayerEntity) {
            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            ServerWorld sw = sp.getLevel();
            HorrorWorldData data = HorrorWorldData.get(sw);
            long mask = data.getJournalMask(sp.getUUID());
            float sanity = SanityManager.getSanity(sp);
            ModNetworking.sendToPlayer(sp, new SyncJournalPacket(
                    mask, sanity, data.getEndingUnlockedMask(), data.getNgPlusCycle(), true
            ));
            sw.playSound(null, sp.getX(), sp.getY() + 1.0D, sp.getZ(),
                    ModSounds.JOURNAL_PAGE.get(), SoundCategory.PLAYERS, 0.85F, 0.95F + sw.random.nextFloat() * 0.1F);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.horror_journal")
                .withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.horror_journal.lore")
                .withStyle(TextFormatting.DARK_RED, TextFormatting.ITALIC));
    }
}
