package com.theunseen.horror;
import com.theunseen.data.HorrorWorldData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.BlockPos;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;

public class StabilityTest {
    @Test public void oldBossWithoutChunkRetainsIdentity() {
        UUID id=UUID.randomUUID(); CompoundNBT tag=new CompoundNBT();
        tag.putInt("DataVersion",3); tag.putUUID("Day21Boss",id); tag.putBoolean("Day21Active",true);
        HorrorWorldData d=new HorrorWorldData(); d.load(tag);
        assertEquals(id,d.getDay21Boss()); assertNull(d.bossChunk()); assertEquals(HorrorWorldData.CURRENT_DATA_VERSION,d.getDataVersion());
    }
    @Test public void trackOnlyCurrentBoss() {
        HorrorWorldData d=new HorrorWorldData(); UUID id=UUID.randomUUID();d.setDay21Boss(id);
        d.trackBoss(UUID.randomUUID(),new BlockPos(10,20,10));assertNull(d.bossChunk());
        d.trackBoss(id,new BlockPos(-1,20,31));assertEquals(new BlockPos(-16,64,16),d.bossChunk());
        d.setDay21Boss(UUID.randomUUID());assertNull(d.bossChunk());
    }
    @Test public void roundTripAndReset() {
        HorrorWorldData d=new HorrorWorldData();UUID id=UUID.randomUUID();d.setDay21Active(true);d.setDay21Boss(id);
        d.trackBoss(id,new BlockPos(33,80,-17));d.unlockAdvancedJournalBit(id,18);
        HorrorWorldData copy=new HorrorWorldData();copy.load(d.save(new CompoundNBT()));
        assertEquals(id,copy.getDay21Boss());assertEquals(d.bossChunk(),copy.bossChunk());assertEquals(1L<<18,copy.getAdvancedJournalMask(id));
        copy.resetForNewGamePlus();assertNull(copy.bossChunk());assertNull(copy.getDay21Boss());
    }
}
