package com.theunseen.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.network.FieldPacket;
import com.theunseen.horror.FieldMonitor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.entity.MobEntity;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import java.nio.file.*;
import java.io.IOException;
import static net.minecraft.client.gui.AbstractGui.fill;

public final class FieldDisplay {
    public static int fear;
    private static int phase=-1, cue, until, monitorEnd;
    private static final int W=64,H=36;
    private static final int[] shot=new int[W*H];
    private static Item weapon;
    private static float started,lastFrame;
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("theunseen-stage.dat");}
    public static int stage(){
        if(phase<0){phase=0;try(java.io.InputStream in=Files.newInputStream(file())){int n=in.read();if(n>=0&&n<=4)phase=n;}catch(IOException ignored){}}
        return phase;
    }
    public static void receive(FieldPacket packet){
        Minecraft mc=Minecraft.getInstance();if(mc.player==null)return;
        fear=packet.fear;
        if(packet.chapter!=stage()){
            phase=packet.chapter;
            try{Files.write(file(),new byte[]{(byte)phase});}catch(IOException ignored){}
        }
        if(packet.cue!=0){cue=packet.cue;until=mc.player.tickCount+44;}
    }
    public static void reset(){fear=cue=until=monitorEnd=0;weapon=null;}
    public static float draw(Item item,float time){
        if(item!=weapon || time-lastFrame>4 || time<lastFrame){weapon=item;started=time;}
        lastFrame=time;float t=Math.max(0,1-(time-started)/9);return t*t;
    }
    // Sample visible block faces once, then depth-test silhouettes. No camera entity or chunk requests.
    public static void capture(ItemStack stack){
        Minecraft m=Minecraft.getInstance();if(m.player==null||m.level==null)return;
        BlockPos a=FieldMonitor.lens(m.level,stack.getTag());
        if(a==null||m.player.distanceToSqr(a.getX(),a.getY(),a.getZ())>4096){
            monitorEnd=0;m.player.displayClientMessage(new TranslationTextComponent("nightfall.signal"),true);return;
        }
        Direction dir=Direction.from3DDataValue(stack.getTag().getInt("Face"));
        Vector3d origin=Vector3d.atCenterOf(a), front=Vector3d.atLowerCornerOf(dir.getNormal());
        Vector3d right=dir.getAxis()==Direction.Axis.Y?new Vector3d(1,0,0):front.cross(new Vector3d(0,1,0));
        Vector3d up=right.cross(front);
        java.util.List<MobEntity> mobs=m.level.getEntitiesOfClass(MobEntity.class,new AxisAlignedBB(a).inflate(17),e->e.isAlive());
        for(int i=0;i<shot.length;i++){
            Vector3d end=origin.add(front.add(right.scale((i%W-31.5)/32)).add(up.scale((17.5-i/W)/32)).normalize().scale(16));
            BlockRayTraceResult hit=m.level.clip(new RayTraceContext(origin,end,RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,m.player));
            Vector3d stop=hit.getLocation();int shade=hit.getType()==RayTraceResult.Type.MISS?37:(int)(194-8*stop.distanceTo(origin))-(hit.getDirection().getAxis()==Direction.Axis.X?34:0);
            shot[i]=0xff000000 | ((shade*3/5)<<16) | (shade<<8) | (shade*4/5);
            for(MobEntity mob:mobs)if(mob.getBoundingBox().clip(origin,stop).isPresent()){shot[i]=0xffff8557;break;}
        }
        monitorEnd=m.player.tickCount+80;
    }
    private static final ResourceLocation SHADOW=new ResourceLocation("theunseen","textures/gui/menu/silhouette_watcher.png");
    public static void render(Minecraft m,MatrixStack ms,int w,int h){
        if(m.player==null||m.options.hideGui)return;
        int t=m.player.tickCount;
        if(fear>0){
            int x=w-65;fill(ms,x-3,8,x+60,14,0xaa111416);
            for(int i=0;i<10;i++)fill(ms,x+i*6,10,x+i*6+4,12,i*10<fear?0xffe97d58:0xff485350);
            m.font.drawShadow(ms,new TranslationTextComponent("nightfall.fear",fear),x,17,0xffefccac);
        }
        if(until>t && cue>1 && com.theunseen.config.ModConfig.isJumpscareOverlaysEnabled()){
            int size=h/3; m.getTextureManager().bind(SHADOW);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            com.mojang.blaze3d.systems.RenderSystem.color4f(.65F,.72F,.7F,.65F*Math.min(1,(until-t)/12F));
            AbstractGui.blit(ms,cue==2?0:w-size,h/2-size/2,0F,0F,size,size,size,size);
            com.mojang.blaze3d.systems.RenderSystem.color4f(1,1,1,1);
        }
        if(monitorEnd>t){
            int scale=Math.max(1,Math.min(4,Math.min((w-16)/W,(h-48)/H))),left=(w-W*scale)/2,top=(h-H*scale)/2;
            fill(ms,left-4,top-16,w-left+4,h-top+4,0xf008100f);
            m.font.draw(ms,"NF / CAM 01     STILL",left,top-12,0xffabdaba);
            com.mojang.blaze3d.systems.RenderSystem.disableTexture();
            net.minecraft.client.renderer.Tessellator tess=net.minecraft.client.renderer.Tessellator.getInstance();
            net.minecraft.client.renderer.BufferBuilder buf=tess.getBuilder();
            buf.begin(7,net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
            net.minecraft.util.math.vector.Matrix4f matrix=ms.last().pose();
            for(int i=0;i<shot.length;){
                int j=i+1;while(j%W!=0 && shot[j]==shot[i])j++;
                int x=left+i%W*scale,y=top+i/W*scale;
                int end=x+(j-i)*scale,r=(shot[i]>>16)&255,g=(shot[i]>>8)&255,b=shot[i]&255;
                buf.vertex(matrix,end,y,0).color(r,g,b,255).endVertex();
                buf.vertex(matrix,x,y,0).color(r,g,b,255).endVertex();
                buf.vertex(matrix,x,y+scale,0).color(r,g,b,255).endVertex();
                buf.vertex(matrix,end,y+scale,0).color(r,g,b,255).endVertex();
                i=j;
            }
            tess.end();
            com.mojang.blaze3d.systems.RenderSystem.enableTexture();
        }
    }
}
