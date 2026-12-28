package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.block.LuminousBearTrapBlock;
import com.theunseen.block.ReinforcedRunicDoorBlock;
import com.theunseen.block.SaltLineBlock;
import com.theunseen.block.UnseenAltarBlock;
import com.theunseen.block.WardTotemBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModBlocks {

    private ModBlocks() {
    }

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheUnseenMod.MOD_ID);

    public static final RegistryObject<Block> UNSEEN_ALTAR =
            BLOCKS.register("unseen_altar", () -> new UnseenAltarBlock(
                    AbstractBlock.Properties.of(Material.STONE)
                            .strength(4.5F, 1200.0F)
                            .harvestTool(ToolType.PICKAXE)
                            .harvestLevel(2)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)
                            .noOcclusion()
                            .lightLevel(state -> state.getValue(UnseenAltarBlock.ACTIVATED) ? 10 : 3)
            ));

    public static final RegistryObject<Block> WARD_TOTEM =
            BLOCKS.register("ward_totem", () -> new WardTotemBlock(
                    AbstractBlock.Properties.of(Material.WOOD)
                            .strength(2.5F, 6.0F)
                            .harvestTool(ToolType.AXE)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
                            .randomTicks()
                            .lightLevel(state -> state.getValue(WardTotemBlock.INTEGRITY) * 3 + 2)
            ));

    public static final RegistryObject<Block> SALT_LINE =
            BLOCKS.register("salt_line", () -> new SaltLineBlock(
                    AbstractBlock.Properties.of(Material.DECORATION)
                            .strength(0.2F, 0.2F)
                            .sound(SoundType.SAND)
                            .noCollission()
                            .noOcclusion()
                            .lightLevel(state -> 4)
            ));

    public static final RegistryObject<Block> LUMINOUS_BEAR_TRAP =
            BLOCKS.register("luminous_bear_trap", () -> new LuminousBearTrapBlock(
                    AbstractBlock.Properties.of(Material.METAL)
                            .strength(3.5F, 18.0F)
                            .harvestTool(ToolType.PICKAXE)
                            .harvestLevel(1)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(state -> state.getValue(LuminousBearTrapBlock.ARMED) ? 6 : 2)
            ));

    public static final RegistryObject<Block> REINFORCED_RUNIC_DOOR =
            BLOCKS.register("reinforced_runic_door", () -> new ReinforcedRunicDoorBlock(
                    AbstractBlock.Properties.of(Material.METAL)
                            .strength(15.0F, 1200.0F)
                            .harvestTool(ToolType.PICKAXE)
                            .harvestLevel(2)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(state -> 3)
            ));

    public static final RegistryObject<Block> PROTECTIVE_BEACON =
            BLOCKS.register("protective_beacon", () -> new com.theunseen.nightfall.gadget.ProtectiveBeaconBlock(
                    AbstractBlock.Properties.of(Material.METAL)
                            .strength(3.5F, 18.0F)
                            .harvestTool(ToolType.PICKAXE)
                            .harvestLevel(1)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .randomTicks()
                            .lightLevel(state -> 12)
            ));

    public static final RegistryObject<Block> NIGHTFALL_WORKBENCH =
            BLOCKS.register("nightfall_workbench", () -> new com.theunseen.nightfall.workbench.NightfallWorkbenchBlock(
                    AbstractBlock.Properties.of(Material.METAL)
                            .strength(3.0F, 12.0F)
                            .harvestTool(ToolType.PICKAXE)
                            .harvestLevel(1)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .lightLevel(state -> 4)
            ));
}
