package com.theunseen.nightfall.armor;

import com.theunseen.TheUnseenMod;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

public enum NightfallArmorMaterial implements IArmorMaterial {
    MK1("nightfall_mk1", 18, new int[]{2, 5, 6, 2}, 10, 0.0F, 0.0F, SoundEvents.ARMOR_EQUIP_CHAIN),
    MK2("nightfall_mk2", 30, new int[]{3, 6, 8, 3}, 12, 2.0F, 0.08F, SoundEvents.ARMOR_EQUIP_NETHERITE),
    MK3("nightfall_mk3", 34, new int[]{3, 7, 8, 3}, 18, 2.5F, 0.12F, SoundEvents.ARMOR_EQUIP_DIAMOND),
    MK4("nightfall_mk4", 42, new int[]{4, 8, 10, 4}, 22, 3.5F, 0.20F, SoundEvents.ARMOR_EQUIP_NETHERITE);

    private static final int[] BASE_DUR = {13, 15, 16, 11};
    private final String name;
    private final int mult;
    private final int[] defense;
    private final int enchantability;
    private final float toughness;
    private final float knockbackRes;
    private final SoundEvent equipSound;

    NightfallArmorMaterial(String name, int mult, int[] defense, int enchantability,
                           float toughness, float knockbackRes, SoundEvent equipSound) {
        this.name = name;
        this.mult = mult;
        this.defense = defense;
        this.enchantability = enchantability;
        this.toughness = toughness;
        this.knockbackRes = knockbackRes;
        this.equipSound = equipSound;
    }

    @Override
    public int getDurabilityForSlot(EquipmentSlotType slot) {
        return BASE_DUR[slot.getIndex()] * this.mult;
    }

    @Override
    public int getDefenseForSlot(EquipmentSlotType slot) {
        return this.defense[slot.getIndex()];
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.IRON_INGOT);
    }

    @Override
    public String getName() {
        return TheUnseenMod.MOD_ID + ":" + this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackRes;
    }
}
