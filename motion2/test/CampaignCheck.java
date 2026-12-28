import com.theunseen.data.CampaignRules;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.config.ModConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.nbt.CompoundNBT;
import java.util.UUID;

public class CampaignCheck {
    static int checks;
    static void ok(boolean pass,String name){
        if(!pass)throw new AssertionError(name);
        System.out.println("PASS "+name);
        ++checks;
    }
    static HorrorWorldData load(CompoundNBT t){
        HorrorWorldData d=new HorrorWorldData();d.load(t);return d;
    }
    static HorrorWorldData restart(HorrorWorldData d){
        return load(d.save(new CompoundNBT()));
    }
    static CompoundNBT old(int day,long ticks){
        CompoundNBT n=new CompoundNBT();
        n.putInt("DataVersion",4);n.putInt("LastChronicleDay",day);
        n.putLong("HighestWorldDayTime",ticks);
        return n;
    }
    public static void main(String[] args) {
        UUID a=UUID.randomUUID(), b=UUID.randomUUID();
        for(long days:new long[]{0L,100L,1000L}){
            HorrorWorldData d=new HorrorWorldData();
            long g=days*24000;
            d.advanceProgressionTime(g,true);
            ok(d.getEffectiveProgressionTicks()==0 && CampaignRules.day(d.getEffectiveProgressionTicks(),false)==1,
               "new campaign starts on day 1 at world age "+days);
            d.advanceProgressionTime(g+1,true); d.advanceProgressionTime(g+1,true);
            ok(d.getEffectiveProgressionTicks()==1,"same tick counted once at age "+days);
            d.advanceProgressionTime(g+24000,false);
            ok(d.getEffectiveProgressionTicks()==1,"pause at age "+days);
            d.advanceProgressionTime(g+48000,true);
            ok(d.getEffectiveProgressionTicks()==2,"resume without catch-up at age "+days);
            d.advanceProgressionTime(0,true);
            ok(d.getEffectiveProgressionTicks()==2,"clock rollback at age "+days);
            d=restart(restart(d)); d.advanceProgressionTime(90000000L,true);
            ok(d.getEffectiveProgressionTicks()==2,"double restart at age "+days);
        }
        for(int n:new int[]{12,19}){
            long t=(n-1L)*24000+730;
            HorrorWorldData d=load(old(n,t));
            d.setJournalMask(a,127L);d.unlockAdvancedJournalBit(a,18);
            d.unlockEnding("sealed",1);
            d=restart(restart(d));
            ok(d.getEffectiveProgressionTicks()==t && !d.needsCampaignReview() && d.getDataVersion()==5,"v4 round trip day "+n);
            ok(d.getJournalMask(a)==127L && d.getAdvancedJournalMask(a)==(1L<<18) && d.getEndingUnlockedMask()==2,"journal and ending day "+n);
        }
        HorrorWorldData d=load(old(12,2400000L));
        d=restart(restart(d));
        ok(d.needsCampaignReview() && d.getLegacyTicks()==2400000L && !d.canStartFinalParkour() && !d.canStartSecret(true),"contradictory markers quarantine");
        d.advanceProgressionTime(120,true);d.advanceProgressionTime(121,true);
        ok(d.getEffectiveProgressionTicks()==11L*24000,"quarantine does not advance");
        d.forceProgressionDayTime(270000L);
        d=restart(d);
        ok(!d.needsCampaignReview() && d.getEffectiveProgressionTicks()==270000L,"explicit day selection survives restart");
        ok(load(old(0,2400000L)).needsCampaignReview(),"unverified old clock requires review");
        ok(CampaignRules.advance(Long.MAX_VALUE,4,5,true)==2400000000L,"integer ceiling");
        ok(CampaignRules.advance(Long.MIN_VALUE,0,0,true)==0L,"negative clamp");
        int[] days={1,8,15,18,20};
        ModConfig.fast=true;
        for(int i=0;i<days.length;i++){
            d=load(old(days[i],i*24000L+20));
            ok(CampaignRules.day(d.getEffectiveProgressionTicks(),true)==days[i] && CampaignRules.rawDay(days[i],true)==i+1 && !d.needsCampaignReview(),"fast mode day "+days[i]);
        }
        ModConfig.fast=false;
        d=new HorrorWorldData();
        ok(d.canStartFinalParkour() && !d.canStartSecret(false),"initial phase");
        d.setParkourActive(true);d.setHorrorGodUuid(a);
        d.saveReturnPosition(a,World.OVERWORLD,12.5D,64D,40D,180F,15F);
        d.saveReturnPosition(b,World.OVERWORLD,46.5D,65D,20D,90F,30F);
        d=restart(restart(d));
        ok(!d.canStartSecret(true) && !d.canStartFinalParkour(),"double start and forced day 21 blocked");
        ok(!d.claimParkourVictory(b) && d.claimParkourVictory(a) && !d.claimParkourVictory(a),"only one claim by arena boss");
        d=restart(d);
        ok(!d.claimParkourVictory(a),"arena claim survives restart");
        d.setParkourActive(false);d.setCurseCleared(true);d.removeReturnPosition(a);
        ok(d.canStartSecret(false) && d.getReturnPosition(b)!=null,"offline return pending");
        d.setDay21Boss(a);d.setDay21Active(true);d.setDay21Unlocked(true);d.setCurseCleared(false);
        d.trackBoss(a,new BlockPos(-17,120,45));
        d=restart(restart(d));
        ok(!d.canStartFinalParkour() && !d.canStartSecret(true) && a.equals(d.getDay21Boss()),"secret day prevents arena restart");
        ok(d.bossChunk().equals(new BlockPos(-32,64,32)),"secret boss chunk retained");
        ok(!d.claimSecretVictory(null) && !d.claimSecretVictory(b) && d.claimSecretVictory(a) && !d.claimSecretVictory(a),"secret boss UUID and single claim");
        d=restart(d);
        ok(!d.canStartSecret(true) && !d.canStartFinalParkour() && d.getDay21Boss()==null,"completed day protected");
        d.setJournalMask(b,47);d.resetForNewGamePlus();d=restart(d);
        ok(d.getNgPlusCycle()==1 && d.getJournalMask(b)==47 && d.canStartFinalParkour() && !d.isDay21Active(),"NG+ with preserved journal");
        ok(d.getReturnPosition(a)==null && d.getReturnPosition(b).x==46.5D,"offline return preserved across NG+");
        ok(d.hasArenaReturn(b) && !d.hasArenaReturn(a),"only offline arena ticket remains");
        d.saveReturnPosition(a,World.OVERWORLD,11D,65D,10D,0,0);
        d=restart(d);
        ok(!d.hasArenaReturn(a) && d.getReturnPosition(a)!=null,"normal nightmare position distinct from arena");
        CompoundNBT mixed=old(20,456000L);
        mixed.putBoolean("ParkourActive",true);mixed.putBoolean("Day21Active",true);mixed.putUUID("Day21Boss",a);
        d=load(mixed);
        ok(!d.shouldRestoreArena() && !d.claimParkourVictory(b) && !d.canStartSecret(true),"mixed saved phase cannot restore arena or claim trophy");
        System.out.println("Campaign assertions: "+checks);
    }
}
