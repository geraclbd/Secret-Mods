package com.theunseen.horror;

import com.theunseen.data.HorrorWorldData;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProgressionTest {
    @Test public void skippedDaysPreserveOtherEntries() {
        long mask = 1L << HorrorJournalData.BIT_ENTITY_FRENZIED;
        assertEquals(mask | 255L, HorrorJournalData.withChronicle(mask | 31L, 8));
    }
    @Test public void chronicleDoesNotGrantMonsters() {
        assertEquals(0, HorrorJournalData.withChronicle(0, -1));
        assertEquals(0xfffff, HorrorJournalData.withChronicle(0, 21));
    }
    @Test public void fullResetClearsFinale() {
        HorrorWorldData data = new HorrorWorldData();
        data.setDay21Boss(UUID.randomUUID());
        data.setDay21Active(true);
        data.setDay21Unlocked(true);
        data.incrementFalseAwakeningCount();
        data.resetAll();
        assertFalse(data.isDay21Active() || data.isDay21Unlocked());
        assertNull(data.getDay21Boss());
        assertEquals(0, data.getFalseAwakeningCount());
    }
    @Test public void nextCycleKeepsJournalButNotFinale() {
        HorrorWorldData data = new HorrorWorldData();
        UUID id = UUID.randomUUID();
        data.setDay21Completed(true);
        data.setDay21Unlocked(true);
        data.setJournalMask(id, 127);
        data.resetForNewGamePlus();
        assertFalse(data.isDay21Completed() || data.isDay21Unlocked());
        assertEquals(127, data.getJournalMask(id));
    }
}
