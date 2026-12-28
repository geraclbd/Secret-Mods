package com.theunseen.horror;

import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.ai.PlayerEncounterMemory;
import com.theunseen.network.*;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.*;
import net.minecraft.nbt.CompoundNBT;
import java.util.*;

public final class RememberDirector {
    public static boolean aisle(int x,int z) {
        return z==0 || x==0 || (Math.abs(x)==5 && z>=-3 && z<=0) || (x==2 && z>=0 && z<=4);
    }
    static int fear(int old,boolean threat,boolean close,boolean fragile) {
        return Math.min(100,Math.max(0,old+(threat ? (close?15:5)+(fragile?4:0) : -7)));
    }
    static String profile(MobEntity mob) {
        ResourceLocation id=mob.getType().getRegistryName();
        return id!=null && "theunseen".equals(id.getNamespace())?id.getPath():"";
    }
    static int chapter(int day) {return day>=20?4:day>=15?3:day>=10?2:day>=5?1:0;}
    public static void tick(ServerPlayerEntity p,HorrorWorldData data,int day,long now) {
        CompoundNBT mem=p.getPersistentData();
        FieldMonitor.poll(p,now);
        if(!p.isAlive() || p.isSpectator()) return;
        int stage=data.isDay21Active()||data.isDay21Completed()?4:chapter(day);
        boolean updated=false;
        for(int i=0;i<=stage;i++) {
            if(data.unlockAdvancedJournalBit(p.getUUID(),15+i)) {
                p.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("nightfall.record."+(15+i)+".title"),true);
                updated=true;
            }
        }
        if(updated) RitualManager.syncJournal(p,data,false);
        boolean allowed=!data.isCurseCleared() && HorrorEventHandler.isValidHorrorTarget(p);
        float sanity=SanityManager.getSanity(p);
        int count=0;boolean close=false;
        if(allowed) for(MobEntity m:p.getLevel().getEntitiesOfClass(MobEntity.class,p.getBoundingBox().inflate(22),m->m.isAlive()&&!profile(m).isEmpty())) {
            double dist=m.distanceToSqr(p);
            if(dist>484 || !m.canSee(p)) continue;
            count++;close|=dist<49;
            if(now%80==0 && m.getTarget()==p) adapt(p,m,dist);
        }
        int old=mem.getInt("NF120Fear"), level=fear(old,count>0,close,sanity<45);
        mem.putInt("NF120Fear",level);
        HorrorPacingEngine.PacingPhase phase=HorrorPacingEngine.getPhase(p.getUUID());
        long remaining=mem.getLong("NF120Next")-now;
        int cue=0;
        if(allowed && day>=2 && !data.isParkourActive() && !data.isDay21Active() && (remaining<=0 || remaining>3600)
                && phase!=HorrorPacingEngine.PacingPhase.RECOVERY && !HorrorPacingEngine.isInBreather(p.getUUID()) && level<90
                && (sanity<55 || level>=40 || phase==HorrorPacingEngine.PacingPhase.OBSERVATION || phase==HorrorPacingEngine.PacingPhase.PARANORMAL)) {
            boolean indoors=PlayerEncounterMemory.getIndoorSamples(p)>PlayerEncounterMemory.getCaveSamples(p);
            int last=mem.getInt("NF120Cue");
            cue=(sanity<45 || level>=60)?(indoors?2:3):1;
            if(last==cue) cue=cue%3+1;
            mem.putInt("NF120Cue",cue);
            mem.putLong("NF120Next",now+1200+level*12+p.getRandom().nextInt(800));
            HorrorEventHandler.playPrivateSound(p,ModSounds.WHISPER.get(),SoundCategory.HOSTILE,p.getX()+(cue==2?-3:3),p.getY()+1,p.getZ()-2,.5F,.7F);
        }
        if(level!=old || cue!=0 || now%100==0) ModNetworking.sendToPlayer(p,new FieldPacket(level,stage,cue));
    }
    // Only steer active chases; leave targeting, damage and scripted boss movement intact.
    static void adapt(ServerPlayerEntity p,MobEntity mob,double d) {
        boolean runner=PlayerEncounterMemory.getSprintSamples(p)>12;
        boolean underground=PlayerEncounterMemory.getCaveSamples(p)>10;
        double side=(mob.getId()%2==0?1:-1)*(runner?4:2),speed=1,lead=0;
        switch(profile(mob)) {
            case "crawler":case "ceiling_dweller":case "rootborn": lead=underground?6:2;speed=underground?1.15:.95;break;
            case "frenzied":case "hollow":case "colossus": lead=runner?8:3;side=0;break;
            case "faceless":case "mimic":case "other_you":speed=p.isCrouching()?.65:1;lead=4;side=-side;break;
            case "watcher":case "smiling_one":case "unseen": if(d<36)return;speed=.8;side*=1.6;break;
            case "sleepless":case "weeping_mother":case "error_entity":side*=PlayerEncounterMemory.getIndoorSamples(p)>15?-1.5:1;break;
            case "thousand_eyes":case "horror_god":case "the_nothing":
                mob.getLookControl().setLookAt(p,runner?50:25,25);
                if(d<100 && p.getRandom().nextInt(8)==0) HorrorEventHandler.playPrivateSound(p,ModSounds.WHISPER.get(),SoundCategory.HOSTILE,mob.getX(),mob.getY(),mob.getZ(),.28F,.55F);
                return;
            default:return;
        }
        if(d<16 || mob.isNoAi())return;
        net.minecraft.util.math.vector.Vector3d look=p.getLookAngle(),v=p.getDeltaMovement();
        mob.getNavigation().moveTo(p.getX()+v.x*lead+look.z*side,p.getY(),p.getZ()+v.z*lead-look.x*side,speed);
    }
}
