package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.block.entity.UnseenAltarBlockEntity;
import com.theunseen.block.entity.WardTotemBlockEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModBlockEntities {

    public static final DeferredRegister<TileEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, TheUnseenMod.MOD_ID);

    public static final RegistryObject<TileEntityType<UnseenAltarBlockEntity>> UNSEEN_ALTAR =
            BLOCK_ENTITIES.register("unseen_altar", () ->
                    TileEntityType.Builder.of(UnseenAltarBlockEntity::new, ModBlocks.UNSEEN_ALTAR.get()).build(null));

    public static final RegistryObject<TileEntityType<WardTotemBlockEntity>> WARD_TOTEM =
            BLOCK_ENTITIES.register("ward_totem", () ->
                    TileEntityType.Builder.of(WardTotemBlockEntity::new, ModBlocks.WARD_TOTEM.get()).build(null));

    private ModBlockEntities() {
    }
}
