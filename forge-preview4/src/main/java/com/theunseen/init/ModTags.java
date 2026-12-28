package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import net.minecraft.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.Tags;

public final class ModTags {

    public static final Tags.IOptionalNamedTag<Block> STALKER_INTERACTABLE_DOORS =
            BlockTags.createOptional(new ResourceLocation(TheUnseenMod.MOD_ID, "stalker_interactable_doors"));

    public static final Tags.IOptionalNamedTag<Block> STALKER_BREAKABLE_LIGHTS =
            BlockTags.createOptional(new ResourceLocation(TheUnseenMod.MOD_ID, "stalker_breakable_lights"));

    private ModTags() {
    }
}
