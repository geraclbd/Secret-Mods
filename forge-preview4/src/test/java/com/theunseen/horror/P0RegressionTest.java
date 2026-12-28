package com.theunseen.horror;

import com.theunseen.compat.voicechat.VoiceConsent;
import com.theunseen.data.CampaignRules;
import com.theunseen.data.HorrorWorldData;
import java.util.UUID;
import net.minecraft.nbt.CompoundNBT;
import org.junit.Test;
import static org.junit.Assert.*;

public class P0RegressionTest {
    private static HorrorWorldData restore(CompoundNBT tag) {
        HorrorWorldData d = new HorrorWorldData();
        d.load(tag);
        return d;
    }

    @Test public void ageCannotSkipStory() {
        for (long age : new long[]{0, 2400000, 24000000}) {
            HorrorWorldData d = new HorrorWorldData();
            d.advanceProgressionTime(age, true);
            assertEquals(1, CampaignRules.day(d.getEffectiveProgressionTicks(), false));
            d.advanceProgressionTime(age + 1, true);
            d.advanceProgressionTime(age + 1, true);
            d.advanceProgressionTime(age + 500, false);
            assertEquals(1, d.getEffectiveProgressionTicks());
        }
    }

    @Test public void keepInterruptedCampaignAfterTwoLoads() {
        for (int day : new int[]{12, 19}) {
            CompoundNBT tag = new CompoundNBT();
            long ticks = (day - 1L) * 24000L + 191;
            tag.putInt("DataVersion", 4);
            tag.putInt("LastChronicleDay", day);
            tag.putLong("HighestWorldDayTime", ticks);
            HorrorWorldData d = restore(tag);
            for (int i = 0; i < 2; i++) d = restore(d.save(new CompoundNBT()));
            assertEquals(ticks, d.getEffectiveProgressionTicks());
            assertFalse(d.needsCampaignReview());
        }
    }

    @Test public void doNotStartFinalOnAmbiguousAge() {
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("DataVersion", 4);
        tag.putInt("LastChronicleDay", 12);
        tag.putLong("HighestWorldDayTime", 2400000L);
        HorrorWorldData d = restore(tag);
        assertTrue(d.needsCampaignReview());
        assertFalse(d.canStartFinalParkour());
        assertFalse(d.canStartSecret(true));
        d.forceProgressionDayTime(11L * 24000L);
        assertFalse(restore(d.save(new CompoundNBT())).needsCampaignReview());
    }

    @Test public void noDuplicateVictories() {
        UUID id = UUID.randomUUID();
        HorrorWorldData d = new HorrorWorldData();
        d.setParkourActive(true);
        d.setHorrorGodUuid(id);
        assertFalse(d.canStartSecret(true));
        assertTrue(d.claimParkourVictory(id));
        assertFalse(d.claimParkourVictory(id));
        d.setParkourActive(false);
        d.setDay21Boss(id);
        d.setDay21Active(true);
        assertFalse(d.canStartFinalParkour());
        assertFalse(d.claimSecretVictory(UUID.randomUUID()));
        assertTrue(d.claimSecretVictory(id));
        assertFalse(d.claimSecretVictory(id));
        assertFalse(d.canStartSecret(true));
    }

    @Test public void fastSequenceAndPause() {
        int[] expected = {1, 8, 15, 18, 20};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], CampaignRules.day(i * 24000L, true));
            assertEquals(i + 1, CampaignRules.rawDay(expected[i], true));
        }
        assertEquals(19L, CampaignRules.advance(19L, 1L, 5000L, false));
    }

    @Test public void revokeInvalidatesQueuedToken() {
        UUID id = UUID.randomUUID();
        try {
            long old = VoiceConsent.grant(id);
            VoiceConsent.revoke(id);
            VoiceConsent.grant(id);
            assertFalse(VoiceConsent.matches(id, old));
        } finally {
            VoiceConsent.revoke(id);
        }
    }
}
