package com.theunseen.horror;
import com.theunseen.data.HorrorWorldData;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;
public class Day21Test {
    @Test public void failedStartReturnsFalse() {
        assertFalse(Day21EndlessDirector.activateDay21(null, true));
    }
    @Test public void adoptInsteadOfDuplicating() {
        HorrorWorldData d = new HorrorWorldData();
        d.setDay21Boss(UUID.randomUUID());
        UUID other = UUID.randomUUID();
        Day21EndlessDirector.recoverBoss(d, other, () -> fail());
        assertEquals(other, d.getDay21Boss());
    }
    @Test public void staleIdDoesNotBlockRetry() {
        HorrorWorldData d = new HorrorWorldData();
        UUID old = UUID.randomUUID(), fresh = UUID.randomUUID();
        d.setDay21Boss(old);
        Day21EndlessDirector.recoverBoss(d, null, () -> {});
        assertEquals(old, d.getDay21Boss());
        Day21EndlessDirector.recoverBoss(d, null, () -> d.setDay21Boss(fresh));
        assertEquals(fresh, d.getDay21Boss());
    }
}
