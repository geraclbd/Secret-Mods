package com.theunseen.client.stability;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.theunseen.client.model.OtherYouModel;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;

public final class MutationLayer extends LayerRenderer {
    private final OtherYouModel model;
    private static final ResourceLocation SURFACE=new ResourceLocation("theunseen","textures/entity/other_you_echo.png");
    public MutationLayer(IEntityRenderer renderer, OtherYouModel m){super(renderer);model=m;}
    public void func_225628_a_(MatrixStack ms,IRenderTypeBuffer buf,int light,Entity e,float a,float b,float c,float d,float f,float g){
        if(e==null||e.func_82150_aj()||model.eyes.scale<=.001f&&model.teeth.scale<=.001f)return;
        model.mutations(ms,buf.getBuffer(RenderType.func_228640_c_(SURFACE)),light,OverlayTexture.field_229196_a_);
    }
}
