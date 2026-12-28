package com.theunseen.horror;

/**
 * Bit indices (0..39) for the 64-bit Horror Journal unlock mask.
 * Stored per-player in HorrorWorldData and synced via SyncJournalPacket.
 */
public final class HorrorJournalData {

    // Days 1..20 -> bits 0..19
    public static long withChronicle(long mask, int day) {
        return mask | ((1L << Math.min(20, Math.max(0, day))) - 1L);
    }

    public static int dayBit(int day) {
        return Math.max(0, Math.min(19, day - 1));
    }

    // Entities (6) -> bits 20..25
    public static final int BIT_ENTITY_UNSEEN = 20;
    public static final int BIT_ENTITY_FRENZIED = 21;
    public static final int BIT_ENTITY_CRAWLER = 22;
    public static final int BIT_ENTITY_MIMIC = 23;
    public static final int BIT_ENTITY_WATCHER = 24;
    public static final int BIT_ENTITY_HORROR_GOD = 25;

    // Structures (8) -> bits 26..33
    public static final int BIT_STRUCT_LAB = 26;
    public static final int BIT_STRUCT_CHURCH = 27;
    public static final int BIT_STRUCT_BUNKER = 28;
    public static final int BIT_STRUCT_VILLAGE = 29;
    public static final int BIT_STRUCT_HOSPITAL = 30;
    public static final int BIT_STRUCT_RADIO = 31;
    public static final int BIT_STRUCT_RITUAL = 32;
    public static final int BIT_STRUCT_CABIN = 33;

    // Rituals (3) -> bits 34..36
    public static final int BIT_RITUAL_SEAL = 34;
    public static final int BIT_RITUAL_CLEANSE = 35;
    public static final int BIT_RITUAL_PACT = 36;

    // Endings (3) -> bits 37..39
    public static final int BIT_ENDING_BANISHMENT = 37;
    public static final int BIT_ENDING_SEALED = 38;
    public static final int BIT_ENDING_ABYSSAL = 39;

    public static final long ALL_ENTRIES_MASK = (1L << 40) - 1L;

    // Advanced Entity Expansion bitmask (stored in HorrorWorldData.advancedJournalMask)
    public static final int ADV_BIT_ENTITY_FACELESS = 0;
    public static final int ADV_BIT_ENTITY_HOLLOW = 1;
    public static final int ADV_BIT_ENTITY_SMILING_ONE = 2;
    public static final int ADV_BIT_ENTITY_CEILING_DWELLER = 3;
    public static final int ADV_BIT_ENTITY_SLEEPLESS = 4;
    public static final int ADV_BIT_ENTITY_ROOTBORN = 5;
    public static final int ADV_BIT_ENTITY_THOUSAND_EYES = 6;
    public static final int ADV_BIT_ENTITY_ERROR = 7;
    public static final int ADV_BIT_ENTITY_WEEPING_MOTHER = 8;
    public static final int ADV_BIT_ENTITY_COLOSSUS = 9;
    public static final int ADV_BIT_ENTITY_OTHER_YOU = 10;
    public static final int ADV_BIT_ENTITY_NOTHING = 11;
    public static final int ADV_BIT_DAY_21 = 12;
    public static final int ADV_BIT_ENDING_NOTHING = 13;
    public static final int ADV_BIT_FALSE_AWAKENING = 14;

    public static final String[] ADVANCED_ENTITY_IDS = new String[]{
            "faceless",
            "hollow",
            "smiling_one",
            "ceiling_dweller",
            "sleepless",
            "rootborn",
            "thousand_eyes",
            "error_entity",
            "weeping_mother",
            "colossus",
            "other_you",
            "the_nothing"
    };

    public static int advancedEntityBit(String id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < ADVANCED_ENTITY_IDS.length; i++) {
            if (ADVANCED_ENTITY_IDS[i].equals(id)) {
                return i;
            }
        }
        return -1;
    }

    public static final String[] STRUCTURE_IDS = new String[]{
            "abandoned_lab",
            "cursed_church",
            "underground_bunker",
            "dead_village",
            "abandoned_hospital",
            "radio_tower",
            "hidden_ritual_complex",
            "abandoned_forest_cabin"
    };

    public static int structureBit(String id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < STRUCTURE_IDS.length; i++) {
            if (STRUCTURE_IDS[i].equals(id)) {
                return BIT_STRUCT_LAB + i;
            }
        }
        return -1;
    }

    private HorrorJournalData() {
    }
}
