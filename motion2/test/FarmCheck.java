package com.theunseen.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
public class FarmCheck {
    public static void main(String[] args) {
        Minecraft mc=Minecraft.getInstance();
        ClientWorld farm=mc.level;
        AnimalEntity pet=new TameableEntity(11), named=new AnimalEntity(12);
        named.named=true;
        farm.animals.add(pet);farm.animals.add(named);
        for(int i=0;i<8;i++)farm.animals.add(new AnimalEntity(i));
        AnimalEntity cow=farm.animals.get(2);
        FarmIllusion.onCue(6,500,0); assert !FarmIllusion.hides(cow);
        FarmIllusion.onCue(6,500,2);
        net.minecraftforge.client.event.RenderLivingEvent.Pre<AnimalEntity,Object> e=new net.minecraftforge.client.event.RenderLivingEvent.Pre<>();
        e.entity=cow; FarmIllusion.render(e);assert e.canceled;
        e.entity=named;e.canceled=false;FarmIllusion.render(e);assert !e.canceled;
        System.out.println("PASS special cue and render cancellation isolated to eligible animals");
        assert farm.animals.size()==10;
        assert !FarmIllusion.hides(pet) && !FarmIllusion.hides(named);
        for(int i=0;i<8;i++)assert FarmIllusion.hides(farm.animals.get(i+2))==(i<6);
        System.out.println("PASS six of eight eligible animals hidden. Pet and named animal visible");
        mc.paused=true; for(int i=0;i<101;i++)FarmIllusion.tick(mc);
        mc.paused=false; for(int i=0;i<99;i++)FarmIllusion.tick(mc);
        assert FarmIllusion.hides(cow);FarmIllusion.tick(mc);
        assert !FarmIllusion.hides(cow) && farm.animals.size()==10;
        System.out.println("PASS pause freezes effect. Tick 100 restores visibility");
        FarmIllusion.beginFarmIllusion(10);
        AnimalEntity copy=new AnimalEntity(0);farm.animals.set(2,copy);
        assert !FarmIllusion.hides(copy);FarmIllusion.tick(mc);
        assert !FarmIllusion.hides(cow);
        System.out.println("PASS unload and reused entity ID do not hide replacement");
        FarmIllusion.beginFarmIllusion(100);
        assert FarmIllusion.hides(copy);
        mc.level=new ClientWorld();FarmIllusion.tick(mc);mc.level=farm;
        assert !FarmIllusion.hides(copy);
        FarmIllusion.beginFarmIllusion(100);FarmIllusion.clearFarmIllusion();
        assert !FarmIllusion.hides(copy);
        System.out.println("PASS dimension change and disconnect clear local mask");
    }
}
