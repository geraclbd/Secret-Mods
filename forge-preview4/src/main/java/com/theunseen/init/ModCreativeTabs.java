package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

public final class ModCreativeTabs {

    public static final ItemGroup THE_UNSEEN_TAB = new ItemGroup(TheUnseenMod.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.EYE_OF_HORROR_GOD.get());
        }

        @Override
        public void fillItemList(NonNullList<ItemStack> items) {
            super.fillItemList(items);

            items.add(createLoreBook(
                    "Survivor's Journal: Day 14",
                    "Unknown",
                    "Day 14. Do not light the torches near the treeline. Every time I close a chest, the footsteps stop one block closer.",
                    "If you find an altar of blackstone, bring the Eye. Until then, keep the Ward Totem between you and the dark."
            ));
            items.add(createLoreBook(
                    "The Totem Cracked",
                    "Warden",
                    "The Frenzied screamed in the taiga and slammed against our ward twice. One fissure ran straight through its painted eyes.",
                    "Crying obsidian restores the seal. Never let the third crack open."
            ));
            items.add(createLoreBook(
                    "Warning of the Eye Moon",
                    "Unseen Witness",
                    "On the tenth night the moon turns to blood. On the fifteenth, it opens its iris and stops pretending it cannot see you.",
                    "When Day 20 arrives, look upward. Climb without falling. Shatter the three Hearts."
            ));

            ItemStack cursedNote = new ItemStack(Items.PAPER);
            cursedNote.setHoverName(
                    new TranslationTextComponent("item.theunseen.cursed_note")
                            .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD)
            );
            items.add(cursedNote);
        }
    };

    private ModCreativeTabs() {
    }

    private static ItemStack createLoreBook(String title, String author, String... pages) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundNBT tag = book.getOrCreateTag();
        tag.putString("title", title);
        tag.putString("author", author);
        tag.putBoolean("resolved", true);

        ListNBT pageList = new ListNBT();
        for (String page : pages) {
            String escaped = page.replace("\\", "\\\\").replace("\"", "\\\"");
            pageList.add(StringNBT.valueOf("{\"text\":\"" + escaped + "\"}"));
        }
        tag.put("pages", pageList);
        return book;
    }
}
