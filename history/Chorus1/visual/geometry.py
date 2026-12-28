exec(open('../stubs.py').read())
Path('test-api/com/theunseen/client/model/OtherYouModel.java').unlink()
typ('client.renderer.model.Model','public int field_78090_t,field_78089_u;')
typ('client.renderer.entity.model.EntityModel','public void accept(net.minecraft.client.renderer.model.ModelRenderer p){}','extends net.minecraft.client.renderer.model.Model')
mr=mc+'client.renderer.model.ModelRenderer'
p=Path('test-api')/(mr.replace('.','/')+'.java')
p.write_text(p.read_text().replace('ModelRenderer child){}','ModelRenderer child){child.parent=this;}').replace('g){}','g){func_228303_a_(a,b,c,d,e,f,g,field_78809_i);}').replace('d,u,v});','d,u,v,inflate,mirror?1:0});'))
append(mr,'''public boolean field_78809_i;
public ModelRenderer parent;
public static java.util.List<ModelRenderer> all=new java.util.ArrayList<>();
public ModelRenderer(Model m,int u,int v){this.u=u;this.v=v;all.add(this);}
public ModelRenderer(Model m){this(m,0,0);}
public ModelRenderer func_228300_a_(float a,float b,float c,float d,float e,float f){func_228301_a_(a,b,c,d,e,f,0);return this;}''')
for n in 'CeilingDweller Colossus Crawler Error Faceless Frenzied Hollow HorrorGod Mimic Nothing OtherYou Rootborn Sleepless SmilingOne ThousandEyes Unseen Watcher WeepingMother'.split():
 stub('com.theunseen.entity.'+n+'Entity','','extends net.minecraft.entity.Entity')
append(mc+'util.math.MathHelper','public static float func_76134_b(float a){return (float)Math.cos(a);}')
append(mc+'util.math.MathHelper','public static float func_76131_a(float v,float a,float b){return Math.max(a,Math.min(v,b));} public static float func_76135_e(float v){return Math.abs(v);}')
append(mc+'entity.Entity','''public int field_70725_aQ,field_70737_aN,hit;
public int remaining;public int getActionTicks(){return remaining;}public int getAttackAnimTicks(){return hit;} public int getSpawnAnimTicks(){return 0;} public int getIntroTicks(){return 0;}
public int getFrenzyState(){return 0;} public int getBossPhase(){return 1;} public int getCastTicks(){return 0;} public int getCastType(){return 0;}
public boolean isISeeYouChaseMode(){return false;}public int func_145782_y(){return 7;}
public float animAttackBlend,animWalkBlend,animRunBlend,animSprintBlend,animCrouchBlend,animCreepBlend,animHurtBlend,animInvestigateBlend,animRetreatBlend,animStalkBlend,animTransformBlend,animAlertBlend,animFrenzyBlend,animCastBlend,animRoarBlend,animTwitchBlend,animRevealBlend,animLeanBlend,animStareBlend,animCrawlBlend,animAmbushBlend,animSpecialBlend;''')
append(mc+'entity.Entity','public int special;public int getSpecialFlag(){return special;}public void setSpecialFlag(int v){special=v;}')
stub(tu+'entity.OtherYouEntity','''public boolean see=true;public int tell;
public boolean func_70685_l(net.minecraft.entity.Entity e){return see;}
public void setAIState(com.theunseen.entity.ai.HorrorAIState s){} public void triggerActionTicks(int n){tell=n;remaining=n;}''','extends net.minecraft.entity.Entity')
append(mc+'entity.player.ServerPlayerEntity','''public double vx,vy,vz;public boolean field_70133_I;
public void func_70024_g(double a,double b,double c){vx+=a;vy+=b;vz+=c;}''')
append(mc+'entity.Entity','''public int style,cast,stare;public float animObservedBlend,animSpawnBlend;
public int chorusStyle(){return style;}public int getAttackTicks(){return hit;}public int getStareTicks(){return stare;}
public boolean func_70097_a(net.minecraft.util.DamageSource d,float f){return false;}''')
f=Path('test-api/net/minecraft/entity/Entity.java')
f.write_text(f.read_text().replace('getCastType(){return 0','getCastType(){return cast').replace('getCastTicks(){return 0','getCastTicks(){return remaining'))
