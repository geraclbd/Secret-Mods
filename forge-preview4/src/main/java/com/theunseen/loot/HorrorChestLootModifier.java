package com.theunseen.loot;

import com.google.gson.JsonObject;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.conditions.ILootCondition;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Random;

public class HorrorChestLootModifier extends LootModifier {

    private final Item item;
    private final float chance;
    private final int minCount;
    private final int maxCount;

    protected HorrorChestLootModifier(
            ILootCondition[] conditionsIn,
            Item item,
            float chance,
            int minCount,
            int maxCount
    ) {
        super(conditionsIn);
        this.item = item;
        this.chance = Math.max(0.0F, Math.min(1.0F, chance));
        this.minCount = Math.max(1, minCount);
        this.maxCount = Math.max(this.minCount, maxCount);
    }

    @Nonnull
    @Override
    protected List<ItemStack> doApply(List<ItemStack> generatedLoot, LootContext context) {
        Random random = context.getRandom();
        if (this.item != null && random.nextFloat() < this.chance) {
            int count = this.minCount;
            if (this.maxCount > this.minCount) {
                count += random.nextInt((this.maxCount - this.minCount) + 1);
            }
            generatedLoot.add(new ItemStack(this.item, count));
        }
        return generatedLoot;
    }

    public static class Serializer extends GlobalLootModifierSerializer<HorrorChestLootModifier> {

        @Override
        public HorrorChestLootModifier read(
                ResourceLocation location,
                JsonObject object,
                ILootCondition[] ailootcondition
        ) {
            ResourceLocation itemId = new ResourceLocation(JSONUtils.getAsString(object, "item"));
            Item item = ForgeRegistries.ITEMS.getValue(itemId);
            if (item == null) {
                throw new IllegalArgumentException("Unknown loot item '" + itemId + "' in modifier " + location);
            }
            float chance = JSONUtils.getAsFloat(object, "chance", 0.15F);
            int minCount = JSONUtils.getAsInt(object, "min_count", 1);
            int maxCount = JSONUtils.getAsInt(object, "max_count", minCount);
            return new HorrorChestLootModifier(ailootcondition, item, chance, minCount, maxCount);
        }

        @Override
        public JsonObject write(HorrorChestLootModifier instance) {
            JsonObject json = makeConditions(instance.conditions);
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(instance.item);
            json.addProperty("item", key != null ? key.toString() : "minecraft:ender_eye");
            json.addProperty("chance", instance.chance);
            json.addProperty("min_count", instance.minCount);
            json.addProperty("max_count", instance.maxCount);
            return json;
        }
    }
}
