package com.theunseen.init;

import com.theunseen.TheUnseenMod;
import com.theunseen.item.AbyssalHeartItem;
import com.theunseen.item.AbyssalLanternItem;
import com.theunseen.item.AnomalyRadioItem;
import com.theunseen.item.EclipseBladeItem;
import com.theunseen.item.EyeOfHorrorGodItem;
import com.theunseen.item.FlashbangLanternItem;
import com.theunseen.item.FrenziedScytheItem;
import com.theunseen.item.HorrorJournalItem;
import com.theunseen.item.WardShieldItem;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.TallBlockItem;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

public final class ModItems {

    public static final ItemGroup THE_UNSEEN_TAB = ModCreativeTabs.THE_UNSEEN_TAB;

    private ModItems() {
    }

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheUnseenMod.MOD_ID);

    public static final RegistryObject<Item> EYE_OF_HORROR_GOD =
            ITEMS.register("eye_of_horror_god", () -> new EyeOfHorrorGodItem(
                    new Item.Properties()
                            .tab(THE_UNSEEN_TAB)
                            .durability(64)
                            .rarity(Rarity.EPIC)
                            .fireResistant()
            ));

    public static final RegistryObject<Item> SHADOW_REMNANT =
            ITEMS.register("shadow_remnant", () -> new Item(
                    new Item.Properties()
                            .tab(THE_UNSEEN_TAB)
                            .stacksTo(64)
                            .rarity(Rarity.UNCOMMON)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.shadow_remnant")
                            .withStyle(TextFormatting.GRAY));
                }
            });

    public static final RegistryObject<Item> FRENZIED_CLAW =
            ITEMS.register("frenzied_claw", () -> new Item(
                    new Item.Properties()
                            .tab(THE_UNSEEN_TAB)
                            .stacksTo(64)
                            .rarity(Rarity.UNCOMMON)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.frenzied_claw")
                            .withStyle(TextFormatting.RED));
                }
            });

    public static final RegistryObject<Item> ABYSSAL_HEART =
            ITEMS.register("abyssal_heart", () -> new AbyssalHeartItem(
                    new Item.Properties()
                            .tab(THE_UNSEEN_TAB)
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
                            .fireResistant()
            ));

    private static final class NoSpawnerSpawnEggItem extends ForgeSpawnEggItem {
        private NoSpawnerSpawnEggItem(Supplier<? extends EntityType<?>> typeSupplier,
                                      int backgroundColor, int highlightColor, Item.Properties properties) {
            super(typeSupplier, backgroundColor, highlightColor, properties);
        }

        @Override
        public ActionResultType useOn(ItemUseContext context) {
            if (context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof SpawnerBlock) {
                return ActionResultType.FAIL;
            }
            return super.useOn(context);
        }
    }

    public static final RegistryObject<Item> FRENZIED_SPAWN_EGG =
            ITEMS.register("frenzied_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.FRENZIED,
                    0x1B1416,
                    0xE00018,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> UNSEEN_SPAWN_EGG =
            ITEMS.register("unseen_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.UNSEEN,
                    0x050507,
                    0xF2F2F2,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> HORROR_GOD_SPAWN_EGG =
            ITEMS.register("horror_god_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.HORROR_GOD,
                    0x0A0002,
                    0xFF1A28,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> CRAWLER_SPAWN_EGG =
            ITEMS.register("crawler_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.CRAWLER,
                    0x171419,
                    0x7AC8C4,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> MIMIC_SPAWN_EGG =
            ITEMS.register("mimic_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.MIMIC,
                    0x2A232B,
                    0xF2B249,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> WATCHER_SPAWN_EGG =
            ITEMS.register("watcher_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.WATCHER,
                    0x090A10,
                    0xE8EEF5,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> FACELESS_SPAWN_EGG =
            ITEMS.register("faceless_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.FACELESS,
                    0xC9C2BA,
                    0x383236,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> HOLLOW_SPAWN_EGG =
            ITEMS.register("hollow_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.HOLLOW,
                    0x1E1B1E,
                    0x6D6369,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> SMILING_ONE_SPAWN_EGG =
            ITEMS.register("smiling_one_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.SMILING_ONE,
                    0x151218,
                    0xEFECE6,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> CEILING_DWELLER_SPAWN_EGG =
            ITEMS.register("ceiling_dweller_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.CEILING_DWELLER,
                    0x1C1722,
                    0xA4B9C6,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> SLEEPLESS_SPAWN_EGG =
            ITEMS.register("sleepless_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.SLEEPLESS,
                    0x0E0B14,
                    0xA5C8FF,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> ROOTBORN_SPAWN_EGG =
            ITEMS.register("rootborn_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.ROOTBORN,
                    0x2D2218,
                    0xD6C378,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> THOUSAND_EYES_SPAWN_EGG =
            ITEMS.register("thousand_eyes_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.THOUSAND_EYES,
                    0x1A111A,
                    0xE63946,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> ERROR_ENTITY_SPAWN_EGG =
            ITEMS.register("error_entity_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.ERROR_ENTITY,
                    0x0A050F,
                    0xB829F2,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> WEEPING_MOTHER_SPAWN_EGG =
            ITEMS.register("weeping_mother_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.WEEPING_MOTHER,
                    0xBBB6BD,
                    0x201B24,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> COLOSSUS_SPAWN_EGG =
            ITEMS.register("colossus_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.COLOSSUS,
                    0x121417,
                    0x4A545C,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> OTHER_YOU_SPAWN_EGG =
            ITEMS.register("other_you_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.OTHER_YOU,
                    0x2B3038,
                    0xD03448,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> THE_NOTHING_SPAWN_EGG =
            ITEMS.register("the_nothing_spawn_egg", () -> new NoSpawnerSpawnEggItem(
                    ModEntities.THE_NOTHING,
                    0x020204,
                    0x6D1CE8,
                    new Item.Properties().tab(THE_UNSEEN_TAB)
            ));

    public static final RegistryObject<Item> UNSEEN_ALTAR =
            ITEMS.register("unseen_altar", () -> new BlockItem(
                    ModBlocks.UNSEEN_ALTAR.get(),
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.unseen_altar")
                            .withStyle(TextFormatting.GRAY));
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.unseen_altar.lore")
                            .withStyle(TextFormatting.DARK_GRAY, TextFormatting.ITALIC));
                }
            });

    public static final RegistryObject<Item> WARD_TOTEM =
            ITEMS.register("ward_totem", () -> new BlockItem(
                    ModBlocks.WARD_TOTEM.get(),
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.ward_totem")
                            .withStyle(TextFormatting.AQUA));
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.ward_totem.lore")
                            .withStyle(TextFormatting.DARK_GRAY, TextFormatting.ITALIC));
                }
            });

    // ==================== АРСЕНАЛ ОХОТНИКА (3D separate-perspective) ====================

    public static final RegistryObject<Item> ECLIPSE_BLADE =
            ITEMS.register("eclipse_blade", () -> new EclipseBladeItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE).fireResistant()
            ));

    public static final RegistryObject<Item> FRENZIED_SCYTHE =
            ITEMS.register("frenzied_scythe", () -> new FrenziedScytheItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)
            ));

    public static final RegistryObject<Item> FLASHBANG_LANTERN =
            ITEMS.register("flashbang_lantern", () -> new FlashbangLanternItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).durability(48).rarity(Rarity.UNCOMMON)
            ));

    public static final RegistryObject<Item> WARD_SHIELD =
            ITEMS.register("ward_shield", () -> new WardShieldItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).durability(640).rarity(Rarity.RARE)
            ));

    public static final RegistryObject<Item> ANOMALY_RADIO =
            ITEMS.register("anomaly_radio", () -> new AnomalyRadioItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.UNCOMMON)
            ));

    public static final RegistryObject<Item> ABYSSAL_LANTERN =
            ITEMS.register("abyssal_lantern", () -> new AbyssalLanternItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.EPIC).fireResistant()
            ));

    public static final RegistryObject<Item> HORROR_JOURNAL =
            ITEMS.register("horror_journal", () -> new HorrorJournalItem(
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()
            ));

    // ==================== ОБОРОНА БАЗЫ ====================

    public static final RegistryObject<Item> ROCK_SALT =
            ITEMS.register("rock_salt", () -> new BlockItem(
                    ModBlocks.SALT_LINE.get(),
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.rock_salt")
                            .withStyle(TextFormatting.WHITE));
                }
            });

    public static final RegistryObject<Item> LUMINOUS_BEAR_TRAP =
            ITEMS.register("luminous_bear_trap", () -> new BlockItem(
                    ModBlocks.LUMINOUS_BEAR_TRAP.get(),
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(16).rarity(Rarity.UNCOMMON)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.luminous_bear_trap")
                            .withStyle(TextFormatting.AQUA));
                }
            });

    public static final RegistryObject<Item> REINFORCED_RUNIC_DOOR =
            ITEMS.register("reinforced_runic_door", () -> new TallBlockItem(
                    ModBlocks.REINFORCED_RUNIC_DOOR.get(),
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(16).rarity(Rarity.UNCOMMON)
            ) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.reinforced_runic_door")
                            .withStyle(TextFormatting.AQUA));
                }
            });

    // ==================== ПРОКЛЯТЫЕ ПЛАСТИНКИ ЛОРА ====================

    public static final RegistryObject<Item> CURSED_DISC_DAY1 =
            ITEMS.register("cursed_disc_day1", () -> new MusicDiscItem(
                    13, ModSounds.CURSED_DISC_DAY1,
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.RARE)
            ));

    public static final RegistryObject<Item> CURSED_DISC_MINE =
            ITEMS.register("cursed_disc_mine", () -> new MusicDiscItem(
                    14, ModSounds.CURSED_DISC_MINE,
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.RARE)
            ));

    public static final RegistryObject<Item> CURSED_DISC_DAY15 =
            ITEMS.register("cursed_disc_day15", () -> new MusicDiscItem(
                    15, ModSounds.CURSED_DISC_DAY15,
                    new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.EPIC)
            ));

    // ==================== PROJECT NIGHTFALL: 9 WEAPONS ====================

    public static final RegistryObject<Item> NF9_GUARDIAN =
            ITEMS.register("nf9_guardian", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF9_GUARDIAN,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.COMMON)));
    public static final RegistryObject<Item> NF12_REAPER =
            ITEMS.register("nf12_reaper", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF12_REAPER,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NF74_HUNTER =
            ITEMS.register("nf74_hunter", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF74_HUNTER,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NF416_SPECTRE =
            ITEMS.register("nf416_spectre", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF416_SPECTRE,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> NF90_PHANTOM =
            ITEMS.register("nf90_phantom", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF90_PHANTOM,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NF308_SENTINEL =
            ITEMS.register("nf308_sentinel", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF308_SENTINEL,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> NF249_CERBERUS =
            ITEMS.register("nf249_cerberus", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NF249_CERBERUS,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> NFX01_OBLIVION =
            ITEMS.register("nfx01_oblivion", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NFX01_OBLIVION,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> NFX02_VOIDBREAKER =
            ITEMS.register("nfx02_voidbreaker", () -> new com.theunseen.nightfall.weapon.NightfallWeaponItem(
                    com.theunseen.nightfall.weapon.NightfallWeaponSpec.NFX02_VOIDBREAKER,
                    new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.EPIC).fireResistant()));

    // ==================== PROJECT NIGHTFALL: 8 AMMO ====================

    public static final RegistryObject<Item> AMMO_STANDARD = ITEMS.register("ammo_standard",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.STANDARD, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)));
    public static final RegistryObject<Item> AMMO_ARMOR_PIERCING = ITEMS.register("ammo_armor_piercing",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.ARMOR_PIERCING, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)));
    public static final RegistryObject<Item> AMMO_ULTRAVIOLET = ITEMS.register("ammo_ultraviolet",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.ULTRAVIOLET, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)));
    public static final RegistryObject<Item> AMMO_SILVER = ITEMS.register("ammo_silver",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.SILVER, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)));
    public static final RegistryObject<Item> AMMO_ENERGY = ITEMS.register("ammo_energy",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.ENERGY, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)));
    public static final RegistryObject<Item> AMMO_EMP = ITEMS.register("ammo_emp",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.EMP, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64)));
    public static final RegistryObject<Item> AMMO_ANTI_PARANORMAL = ITEMS.register("ammo_anti_paranormal",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.ANTI_PARANORMAL, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> AMMO_VOID_ENERGY = ITEMS.register("ammo_void_energy",
            () -> new com.theunseen.nightfall.weapon.NightfallAmmoItem(com.theunseen.nightfall.weapon.NightfallAmmoType.VOID_ENERGY, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(64).rarity(Rarity.EPIC)));

    // ==================== PROJECT NIGHTFALL: 8 ATTACHMENTS ====================

    public static final RegistryObject<Item> ATTACH_SCOPE = ITEMS.register("attach_scope",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.SCOPE, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ATTACH_REFLEX = ITEMS.register("attach_reflex",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.REFLEX, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ATTACH_SUPPRESSOR = ITEMS.register("attach_suppressor",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.SUPPRESSOR, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ATTACH_FLASHLIGHT = ITEMS.register("attach_flashlight",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.FLASHLIGHT, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ATTACH_LASER = ITEMS.register("attach_laser",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.LASER, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ATTACH_EXTENDED_MAG = ITEMS.register("attach_extended_mag",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.EXTENDED_MAG, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ATTACH_ENERGY_MODULE = ITEMS.register("attach_energy_module",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.ENERGY_MODULE, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ATTACH_ANTI_PARANORMAL_AMP = ITEMS.register("attach_anti_paranormal_amp",
            () -> new com.theunseen.nightfall.weapon.NightfallAttachmentItem(com.theunseen.nightfall.weapon.NightfallAttachment.ANTI_PARANORMAL_AMP, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.EPIC)));

    // ==================== PROJECT NIGHTFALL: 7 GRENADES ====================

    public static final RegistryObject<Item> GRENADE_FRAG = ITEMS.register("grenade_frag",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.FRAG, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8)));
    public static final RegistryObject<Item> GRENADE_FLASHBANG = ITEMS.register("grenade_flashbang",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.FLASHBANG, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8)));
    public static final RegistryObject<Item> GRENADE_SMOKE = ITEMS.register("grenade_smoke",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.SMOKE, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8)));
    public static final RegistryObject<Item> GRENADE_UV = ITEMS.register("grenade_uv",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.UV, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> GRENADE_EMP = ITEMS.register("grenade_emp",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.EMP, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> GRENADE_STASIS = ITEMS.register("grenade_stasis",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.STASIS, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> GRENADE_VOID = ITEMS.register("grenade_void",
            () -> new com.theunseen.nightfall.grenade.NightfallGrenadeItem(com.theunseen.nightfall.grenade.NightfallGrenadeType.VOID, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(8).rarity(Rarity.EPIC)));

    // ==================== PROJECT NIGHTFALL: 4 ARMOR SETS (16 pieces) ====================

    public static final RegistryObject<Item> NIGHTFALL_MK1_HELMET = ITEMS.register("nightfall_mk1_helmet",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK1, 1, net.minecraft.inventory.EquipmentSlotType.HEAD, new Item.Properties().tab(THE_UNSEEN_TAB)));
    public static final RegistryObject<Item> NIGHTFALL_MK1_CHESTPLATE = ITEMS.register("nightfall_mk1_chestplate",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK1, 1, net.minecraft.inventory.EquipmentSlotType.CHEST, new Item.Properties().tab(THE_UNSEEN_TAB)));
    public static final RegistryObject<Item> NIGHTFALL_MK1_LEGGINGS = ITEMS.register("nightfall_mk1_leggings",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK1, 1, net.minecraft.inventory.EquipmentSlotType.LEGS, new Item.Properties().tab(THE_UNSEEN_TAB)));
    public static final RegistryObject<Item> NIGHTFALL_MK1_BOOTS = ITEMS.register("nightfall_mk1_boots",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK1, 1, net.minecraft.inventory.EquipmentSlotType.FEET, new Item.Properties().tab(THE_UNSEEN_TAB)));

    public static final RegistryObject<Item> NIGHTFALL_MK2_HELMET = ITEMS.register("nightfall_mk2_helmet",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK2, 2, net.minecraft.inventory.EquipmentSlotType.HEAD, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NIGHTFALL_MK2_CHESTPLATE = ITEMS.register("nightfall_mk2_chestplate",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK2, 2, net.minecraft.inventory.EquipmentSlotType.CHEST, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NIGHTFALL_MK2_LEGGINGS = ITEMS.register("nightfall_mk2_leggings",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK2, 2, net.minecraft.inventory.EquipmentSlotType.LEGS, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NIGHTFALL_MK2_BOOTS = ITEMS.register("nightfall_mk2_boots",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK2, 2, net.minecraft.inventory.EquipmentSlotType.FEET, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> NIGHTFALL_MK3_HELMET = ITEMS.register("nightfall_mk3_helmet",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK3, 3, net.minecraft.inventory.EquipmentSlotType.HEAD, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> NIGHTFALL_MK3_CHESTPLATE = ITEMS.register("nightfall_mk3_chestplate",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK3, 3, net.minecraft.inventory.EquipmentSlotType.CHEST, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> NIGHTFALL_MK3_LEGGINGS = ITEMS.register("nightfall_mk3_leggings",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK3, 3, net.minecraft.inventory.EquipmentSlotType.LEGS, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> NIGHTFALL_MK3_BOOTS = ITEMS.register("nightfall_mk3_boots",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK3, 3, net.minecraft.inventory.EquipmentSlotType.FEET, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> NIGHTFALL_MK4_HELMET = ITEMS.register("nightfall_mk4_helmet",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK4, 4, net.minecraft.inventory.EquipmentSlotType.HEAD, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> NIGHTFALL_MK4_CHESTPLATE = ITEMS.register("nightfall_mk4_chestplate",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK4, 4, net.minecraft.inventory.EquipmentSlotType.CHEST, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> NIGHTFALL_MK4_LEGGINGS = ITEMS.register("nightfall_mk4_leggings",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK4, 4, net.minecraft.inventory.EquipmentSlotType.LEGS, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> NIGHTFALL_MK4_BOOTS = ITEMS.register("nightfall_mk4_boots",
            () -> new com.theunseen.nightfall.armor.NightfallArmorItem(com.theunseen.nightfall.armor.NightfallArmorMaterial.MK4, 4, net.minecraft.inventory.EquipmentSlotType.FEET, new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.EPIC).fireResistant()));

    // ==================== PROJECT NIGHTFALL: 14 GADGETS & BLOCKS ====================

    public static final RegistryObject<Item> NIGHT_VISION_GOGGLES = ITEMS.register("night_vision_goggles",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.NIGHT_VISION_GOGGLES, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THERMAL_VISOR = ITEMS.register("thermal_visor",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.THERMAL_VISOR, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> PARANORMAL_DETECTOR = ITEMS.register("paranormal_detector",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.PARANORMAL_DETECTOR, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> UV_FLASHLIGHT = ITEMS.register("uv_flashlight",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.UV_FLASHLIGHT, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> TACTICAL_FLASHLIGHT = ITEMS.register("tactical_flashlight",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.TACTICAL_FLASHLIGHT, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> FIELD_MONITOR = ITEMS.register("field_monitor", () -> new com.theunseen.horror.FieldMonitor(new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> TACTICAL_RADIO = ITEMS.register("tactical_radio",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.TACTICAL_RADIO, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> MOTION_SENSOR = ITEMS.register("motion_sensor",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.MOTION_SENSOR, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> PORTABLE_RADAR = ITEMS.register("portable_radar",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.PORTABLE_RADAR, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> MEDKIT = ITEMS.register("medkit",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.MEDKIT, new Item.Properties().tab(THE_UNSEEN_TAB).durability(4)));
    public static final RegistryObject<Item> PROTECTIVE_GOGGLES = ITEMS.register("protective_goggles",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.PROTECTIVE_GOGGLES, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> GAS_MASK = ITEMS.register("gas_mask",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.GAS_MASK, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ENTITY_SCANNER = ITEMS.register("entity_scanner",
            () -> new com.theunseen.nightfall.gadget.NightfallGadgetItem(com.theunseen.nightfall.gadget.NightfallGadgetItem.Kind.ENTITY_SCANNER, new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> TACTICAL_BACKPACK = ITEMS.register("tactical_backpack",
            () -> new com.theunseen.nightfall.gadget.TacticalBackpackItem(new Item.Properties().tab(THE_UNSEEN_TAB).stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> PROTECTIVE_BEACON = ITEMS.register("protective_beacon",
            () -> new BlockItem(ModBlocks.PROTECTIVE_BEACON.get(), new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.RARE)) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.gadget.protective_beacon").withStyle(TextFormatting.AQUA));
                }
            });
    public static final RegistryObject<Item> NIGHTFALL_WORKBENCH = ITEMS.register("nightfall_workbench",
            () -> new BlockItem(ModBlocks.NIGHTFALL_WORKBENCH.get(), new Item.Properties().tab(THE_UNSEEN_TAB).rarity(Rarity.UNCOMMON)) {
                @OnlyIn(Dist.CLIENT)
                @Override
                public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
                    tooltip.add(new TranslationTextComponent("tooltip.theunseen.nightfall_workbench").withStyle(TextFormatting.GRAY));
                }
            });
}
