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
typ('inventory.EquipmentSlotType','HEAD,CHEST,LEGS,FEET,MAINHAND,OFFHAND','','enum')
typ('client.renderer.entity.model.BipedModel','''public net.minecraft.client.renderer.model.ModelRenderer field_78116_c,field_178720_f,field_78115_e,field_178724_i,field_178723_h,field_178722_k,field_178721_j;
public BipedModel(float x,float y,int w,int h){field_78090_t=w;field_78089_u=h;
'''+''.join('field_'+n+'=new net.minecraft.client.renderer.model.ModelRenderer(this,0,0);' for n in '78116_c 178720_f 78115_e 178724_i 178723_h 178722_k 178721_j'.split())+'}', 'extends EntityModel')
typ('util.IItemProvider','','','interface')
typ('item.Item','','implements net.minecraft.util.IItemProvider,net.minecraftforge.registries.IForgeRegistryEntry')
append(mc+'item.ItemStack','public ItemStack(net.minecraft.util.IItemProvider i){it=(net.minecraft.item.Item)i;}')
typ('client.renderer.model.ItemCameraTransforms','public enum TransformType{NONE,FIRST_PERSON_RIGHT_HAND,FIRST_PERSON_LEFT_HAND,THIRD_PERSON_RIGHT_HAND,THIRD_PERSON_LEFT_HAND,GUI,GROUND,FIXED}')
stub('net.minecraftforge.fml.RegistryObject','public T item;public T get(){return item;}','<T extends net.minecraftforge.registries.IForgeRegistryEntry>')
stub(tu+'init.ModItems',''.join('public static net.minecraftforge.fml.RegistryObject<net.minecraft.item.Item> GRENADE_'+n+'=new net.minecraftforge.fml.RegistryObject<>();' for n in 'FRAG FLASHBANG SMOKE UV EMP STASIS VOID'.split()))
stub(tu+'nightfall.grenade.NightfallGrenadeEntity','public NightfallGrenadeType type;public NightfallGrenadeType getGrenadeType(){return type;}','extends net.minecraft.entity.Entity')
typ('client.renderer.entity.EntityRendererManager')
typ('client.renderer.entity.EntityRenderer','public EntityRenderer(EntityRendererManager mgr){}')
typ('client.renderer.ItemRenderer','''public static int draws;public static net.minecraft.item.Item last;
public void func_229110_a_(net.minecraft.item.ItemStack s,net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType t,int a,int b,com.mojang.blaze3d.matrix.MatrixStack m,IRenderTypeBuffer buf){draws++;last=s.it;}''')
