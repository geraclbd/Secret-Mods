package com.theunseen.client.nightfall.anim;
import dev.tr7zw.notenoughanimations.api.*;
import dev.tr7zw.notenoughanimations.access.PlayerData;
import dev.tr7zw.notenoughanimations.versionless.animations.BodyPart;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.HandSide;
final class NEALink extends BasicAnimation {
    static final BodyPart[] ARMS={BodyPart.LEFT_ARM,BodyPart.RIGHT_ARM};
    static void install(){NotEnoughAnimationsApi.registerAnimation(new NEALink());NotEnoughAnimationsApi.refreshEnabledAnimations();}
    public boolean isEnabled(){return true;}
    public boolean isValid(AbstractClientPlayerEntity p,PlayerData data){return ClientMotion.armed(p)&&ClientMotion.normal(p);}
    public BodyPart[] getBodyParts(AbstractClientPlayerEntity p,PlayerData data){return ARMS;}
    public int getPriority(AbstractClientPlayerEntity p,PlayerData data){return 150;}
    public void apply(AbstractClientPlayerEntity p,PlayerData data,PlayerModel m,BodyPart part,float a,float b){
        boolean right=part==BodyPart.RIGHT_ARM,main=(p.func_184591_cq()==HandSide.RIGHT)==right;
        ModelRenderer arm=right?m.field_178723_h:m.field_178724_i;
        // Seed the NEA smoothing cache with a two-handed stance. Exact action is applied at PlayerModel tail.
        arm.field_78795_f=-1.24f+m.field_78116_c.field_78795_f*.68f;
        arm.field_78796_g=(right?-1:1)*(main?.14f:.68f);
        arm.field_78808_h=(right?1:-1)*.059f;
    }
}
