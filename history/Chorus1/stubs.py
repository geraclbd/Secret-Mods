from pathlib import Path
def stub(q,body='',base='',kind='class'):
 pkg,c=q.rsplit('.',1)
 file=Path('test-api')/(q.replace('.','/')+'.java')
 file.parent.mkdir(parents=True,exist_ok=True)
 file.write_text('package '+pkg+';\npublic '+kind+' '+c+' '+base+' {\n'+body+'\n}\n')
mc='net.minecraft.'
def typ(q,*args):stub(mc+q,*args)
def enum(q,n):typ(q,n,'','enum')
typ('item.Item')
typ('item.ItemStack','public Item it; public ItemStack(Item i){it=i;} public Item func_77973_b(){return it;} public boolean func_190926_b(){return it==null;}')
typ('util.ResourceLocation','public ResourceLocation(String n,String p){}')
enum('util.Hand','MAIN_HAND,OFF_HAND')
enum('util.HandSide','LEFT,RIGHT')
typ('util.math.vector.Vector3d','public double field_72450_a,field_72449_c;')
typ('util.math.vector.Quaternion','public float a;')
typ('util.math.vector.Vector3f','public static Vector3f field_229179_b_=new Vector3f(),field_229181_d_=new Vector3f(),field_229183_f_=new Vector3f();public Quaternion func_229187_a_(float a){Quaternion q=new Quaternion();q.a=a;return q;}')
stub('com.mojang.blaze3d.matrix.MatrixStack','''public int depth;public double sum;
public void func_227860_a_(){depth++;}public void func_227865_b_(){depth--;}
public void func_227861_a_(double a,double b,double c){sum+=a+b*2+c*3;}
public void func_227863_a_(net.minecraft.util.math.vector.Quaternion q){sum+=q.a;}''')
typ('client.entity.player.AbstractClientPlayerEntity','''public int field_70173_aa;
public net.minecraft.item.ItemStack held=new net.minecraft.item.ItemStack(null);
public net.minecraft.item.ItemStack func_184614_ca(){return held;}
public net.minecraft.util.HandSide func_184591_cq(){return net.minecraft.util.HandSide.RIGHT;}
public net.minecraft.util.math.vector.Vector3d v=new net.minecraft.util.math.vector.Vector3d();
public net.minecraft.util.math.vector.Vector3d func_213322_ci(){return v;}''')
typ('client.entity.player.ClientPlayerEntity','','extends AbstractClientPlayerEntity')
typ('client.Minecraft','''static final Minecraft MC=new Minecraft();public static Minecraft func_71410_x(){return MC;}
public net.minecraft.client.entity.player.ClientPlayerEntity field_71439_g=new net.minecraft.client.entity.player.ClientPlayerEntity();
public float func_184121_ak(){return .5f;} public net.minecraft.client.renderer.ItemRenderer func_175599_af(){return new net.minecraft.client.renderer.ItemRenderer();}''')
typ('client.renderer.IRenderTypeBuffer','','','interface')
typ('client.renderer.texture.OverlayTexture','public static int field_229196_a_;')
typ('client.renderer.ItemRenderer','public void func_229110_a_(net.minecraft.item.ItemStack s,net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType t,int a,int b,com.mojang.blaze3d.matrix.MatrixStack m,IRenderTypeBuffer buf){}')
typ('client.renderer.model.ItemCameraTransforms','public enum TransformType{FIRST_PERSON_RIGHT_HAND,FIRST_PERSON_LEFT_HAND,THIRD_PERSON_RIGHT_HAND,THIRD_PERSON_LEFT_HAND,GUI}')
typ('client.renderer.model.ModelRenderer','''public float field_78800_c,field_78797_d,field_78798_e,field_78795_f,field_78796_g,field_78808_h;
public boolean field_78806_j=true;
public java.util.List<float[]> boxes=new java.util.ArrayList<>();
int u,v;
public ModelRenderer(int w,int h,int u,int v){this.u=u;this.v=v;}
public void func_78793_a(float x,float y,float z){field_78800_c=x;field_78797_d=y;field_78798_e=z;}
public ModelRenderer func_78784_a(int u,int v){this.u=u;this.v=v;return this;}
public void func_228303_a_(float x,float y,float z,float w,float h,float d,float inflate,boolean mirror){boxes.add(new float[]{x,y,z,w,h,d,u,v});}
public void func_78792_a(ModelRenderer child){}''')
stub('net.minecraftforge.client.event.RenderHandEvent','''public net.minecraft.item.ItemStack stack;public boolean cancel;public float t;
public com.mojang.blaze3d.matrix.MatrixStack mat=new com.mojang.blaze3d.matrix.MatrixStack();
public com.mojang.blaze3d.matrix.MatrixStack getMatrixStack(){return mat;}
public net.minecraft.client.renderer.IRenderTypeBuffer getBuffers(){return null;}
public int getLight(){return 0;} public float getEquipProgress(){return 0;}
public float getSwingProgress(){return t;} public float getPartialTicks(){return .5f;}
public void setCanceled(boolean b){cancel=b;}public net.minecraft.util.Hand hand=net.minecraft.util.Hand.MAIN_HAND;
public net.minecraft.util.Hand getHand(){return hand;}public net.minecraft.item.ItemStack getItemStack(){return stack;}''')
for c in ['item.EclipseBladeItem','item.FrenziedScytheItem','nightfall.grenade.NightfallGrenadeItem','nightfall.weapon.NightfallWeaponItem']:
 body=''
 if 'Grenade' in c:body='public NightfallGrenadeType type;'
 if 'Weapon' in c:body='public static NightfallAttachment optic; public static NightfallAttachment getAttachment(net.minecraft.item.ItemStack stack,NightfallAttachment.Slot slot){return optic;}'
 stub('com.theunseen.'+c,body,'extends net.minecraft.item.Item')
def append(q,s):
 p=Path('test-api')/(q.replace('.','/')+'.java')
 p.write_text(p.read_text().rstrip()[:-1]+s+'\n}')
stub('net.minecraftforge.api.distmarker.Dist','CLIENT,DEDICATED_SERVER','','enum')
stub('com.theunseen.client.FieldDisplay','public static int fear;public static float draw(net.minecraft.item.Item it,float t){return .5f;}')
stub('com.theunseen.config.ModConfig','public static boolean isNightfallVfxEnabled(){return false;}public static int getNightfallVfxLevelIndex(){return 2;}')
stub('com.theunseen.nightfall.weapon.NightfallWeaponSpec','public String id;public int flashColorRgb;public float flashScale;')
append('com.theunseen.nightfall.weapon.NightfallWeaponItem','public NightfallWeaponSpec spec=new NightfallWeaponSpec();')
stub('com.mojang.blaze3d.vertex.IVertexBuilder','','','interface')
typ('client.renderer.BufferBuilder','','implements com.mojang.blaze3d.vertex.IVertexBuilder')
typ('client.renderer.tileentity.ItemStackTileEntityRenderer')
typ('client.renderer.RenderType',''.join('public static RenderType func_228'+n+'(net.minecraft.util.ResourceLocation r){return new RenderType();}' for n in ('640_c_','652_i_','634_a_')))
typ('client.renderer.IRenderTypeBuffer','com.mojang.blaze3d.vertex.IVertexBuilder getBuffer(RenderType r);','','interface')
typ('util.math.MathHelper','public static float func_76126_a(float v){return (float)Math.sin(v);}public static float func_219799_g(float t,float a,float b){return a+(b-a)*t;}')
append('com.mojang.blaze3d.matrix.MatrixStack','public void func_227862_a_(float a,float b,float c){}')
append(mc+'client.entity.player.AbstractClientPlayerEntity','public boolean func_70051_ag(){return false;}public String func_175154_l(){return "default";} public net.minecraft.util.ResourceLocation func_110306_p(){return null;}')
append(mc+'client.renderer.model.ModelRenderer','''public void func_228301_a_(float a,float b,float c,float d,float e,float f,float g){}
public void func_228308_a_(com.mojang.blaze3d.matrix.MatrixStack m,com.mojang.blaze3d.vertex.IVertexBuilder v,int a,int b){}
public void func_228309_a_(com.mojang.blaze3d.matrix.MatrixStack m,com.mojang.blaze3d.vertex.IVertexBuilder v,int a,int b,float c,float d,float e,float f){}''')
p=Path('test-api/net/minecraftforge/client/event/RenderHandEvent.java')
p.write_text(p.read_text().replace('getBuffers(){return null;', 'getBuffers(){return r->null;'))
typ('entity.Entity','public int field_70173_aa;public boolean invisible;public boolean func_82150_aj(){return invisible;}')
typ('entity.player.PlayerEntity','','extends net.minecraft.entity.Entity')
typ('block.Block')
typ('block.BlockState','public Block b; public Block func_177230_c(){return b;}')
typ('util.math.BlockPos','public int x,y,z; public BlockPos(int a,int b,int c){x=a;y=b;z=c;}public int func_177958_n(){return x;}public int func_177956_o(){return y;}public int func_177952_p(){return z;}')
typ('util.DamageSource')
typ('world.World')
typ('world.storage.WorldSavedData','public WorldSavedData(String name){} public void func_76185_a(){}')
typ('nbt.INBT','','','interface')
for n in ('CompoundNBT','ListNBT','StringNBT','IntNBT','LongNBT'):typ('nbt.'+n,'','implements INBT')
typ('world.server.ServerWorld','''public net.minecraft.block.BlockState state=new net.minecraft.block.BlockState();
public boolean loaded=true;public long time;public long func_82737_E(){return time;}
public boolean func_175667_e(net.minecraft.util.math.BlockPos p){return loaded;}
public net.minecraft.block.BlockState func_180495_p(net.minecraft.util.math.BlockPos p){return state;}''','extends net.minecraft.world.World')
typ('entity.player.ServerPlayerEntity','''public net.minecraft.world.server.ServerWorld world=new net.minecraft.world.server.ServerWorld();
public net.minecraft.world.server.ServerWorld func_71121_q(){return world;}
public net.minecraft.item.ItemStack stack=new net.minecraft.item.ItemStack(new net.minecraft.item.Item());
public net.minecraft.item.ItemStack func_184614_ca(){return stack;}
public java.util.UUID id=java.util.UUID.randomUUID(); public java.util.UUID func_110124_au(){return id;}
public boolean alive=true,spectate,immune;public double distance;public float damage,sanity;
public boolean func_70089_S(){return alive;}public boolean func_175149_v(){return spectate;}
public double func_70092_e(double x,double y,double z){return distance;}
public boolean func_70097_a(net.minecraft.util.DamageSource src,float n){if(immune)return false;damage+=n;return true;}''','extends PlayerEntity')
tu='com.theunseen.'
stub(tu+'nightfall.workbench.NightfallWorkbenchBlock','','extends net.minecraft.block.Block')
stub(tu+'horror.ModDamageSources','public static net.minecraft.util.DamageSource otherYouBetrayal(net.minecraft.entity.Entity e){return null;}')
stub(tu+'horror.SanityManager','public static void adjustSanity(net.minecraft.entity.player.ServerPlayerEntity p,float n){p.sanity+=n;}')
stub(tu+'entity.ai.HorrorAIState','ATTACKING','','enum')
stub(tu+'entity.OtherYouEntity','''public boolean see=true;public int tell;
public boolean func_70685_l(net.minecraft.entity.Entity e){return see;}
public void setAIState(com.theunseen.entity.ai.HorrorAIState s){} public void triggerActionTicks(int n){tell=n;}''','extends net.minecraft.entity.Entity')
stub(tu+'network.ModNetworking','public static void sendToServer(Object o){}')
typ('client.network.play.ClientPlayNetHandler')
append(mc+'client.Minecraft','public net.minecraft.client.network.play.ClientPlayNetHandler func_147114_u(){return null;}')
typ('util.text.ITextProperties','','','interface')
typ('util.text.ITextComponent','','extends ITextProperties','interface')
typ('util.text.TranslationTextComponent','','implements ITextComponent')
typ('client.gui.AbstractGui','public static void func_238467_a_(com.mojang.blaze3d.matrix.MatrixStack s,int x,int y,int x2,int y2,int col){if(x2<x||y2<y)throw new Error();}')
typ('client.gui.FontRenderer','''public int width=350;
public int func_238414_a_(net.minecraft.util.text.ITextProperties t){return width;}
public int func_78256_a(String s){return s.length()*6;}
public int func_243246_a(com.mojang.blaze3d.matrix.MatrixStack s,net.minecraft.util.text.ITextComponent t,float x,float y,int c){return 0;}
public int func_238405_a_(com.mojang.blaze3d.matrix.MatrixStack s,String str,float x,float y,int c){return 0;}''')
typ('client.renderer.entity.IEntityRenderer','','','interface')
typ('client.renderer.entity.layers.LayerRenderer','public LayerRenderer(net.minecraft.client.renderer.entity.IEntityRenderer r){}')
append(mc+'client.renderer.model.ModelRenderer','public int calls;public void func_228307_a_(com.mojang.blaze3d.matrix.MatrixStack s){calls++;}')
stub(tu+'client.model.OtherYouModel',''.join('public net.minecraft.client.renderer.model.ModelRenderer '+n+'=new net.minecraft.client.renderer.model.ModelRenderer(64,64,0,0);' for n in ('head','leftArm','rightArm','horrorJaw','clawR1','clawR2','clawL1','clawL2')))
typ('entity.player.PlayerInventory','public int field_70461_c;')
append(mc+'entity.player.ServerPlayerEntity','public PlayerInventory field_71071_by=new PlayerInventory();')
typ('server.management.PlayerList','public static net.minecraft.entity.player.ServerPlayerEntity p; public net.minecraft.entity.player.ServerPlayerEntity func_177451_a(java.util.UUID u){return p;}')
typ('server.MinecraftServer','public net.minecraft.server.management.PlayerList func_184103_al(){return new net.minecraft.server.management.PlayerList();}')
stub('net.minecraftforge.fml.server.ServerLifecycleHooks','public static net.minecraft.server.MinecraftServer getCurrentServer(){return new net.minecraft.server.MinecraftServer();}')
stub('net.minecraftforge.event.TickEvent','public enum Phase{START,END} public static class ServerTickEvent {public Phase phase=Phase.END;}')
append(tu+'network.ModNetworking','public static int sent;public static void sendToPlayer(net.minecraft.entity.player.ServerPlayerEntity p,Object o){sent++;}')
typ('entity.LivingEntity','','extends Entity')
typ('entity.player.PlayerEntity','','extends net.minecraft.entity.LivingEntity')
typ('entity.projectile.ProjectileEntity','','extends net.minecraft.entity.Entity')
typ('entity.projectile.ThrowableEntity','','extends ProjectileEntity')
typ('entity.projectile.ThrowableItemEntity','','extends ThrowableEntity')
typ('entity.projectile.AbstractArrowEntity','','extends ProjectileEntity')
typ('entity.projectile.ArrowEntity','','extends AbstractArrowEntity')
typ('util.SoundEvent')
typ('util.SoundCategory')
typ('util.math.vector.Vector3i')
typ('util.math.RayTraceResult')
typ('util.math.EntityRayTraceResult','','extends RayTraceResult')
typ('util.math.BlockRayTraceResult','','extends RayTraceResult')
typ('util.math.AxisAlignedBB')
typ('util.text.StringTextComponent','','implements ITextComponent')
typ('inventory.EquipmentSlotType')
stub(tu+'nightfall.weapon.NightfallProjectileEntity','','extends net.minecraft.entity.Entity')
append(mc+'entity.Entity','public double x,y,z; public double func_226277_ct_(){return x;}public double func_226278_cu_(){return y;}public double func_226281_cx_(){return z;}')
append(mc+'server.management.PlayerList','public java.util.List<net.minecraft.entity.player.ServerPlayerEntity> users=new java.util.ArrayList<>();public java.util.List<net.minecraft.entity.player.ServerPlayerEntity> func_181057_v(){return users;}')
typ('server.MinecraftServer','public net.minecraft.server.management.PlayerList pl=new net.minecraft.server.management.PlayerList();public net.minecraft.server.management.PlayerList func_184103_al(){return pl;}')
stub(tu+'horror.HorrorEventHandler','public static java.util.Map<java.util.UUID,Integer> calls=new java.util.HashMap<>();public static boolean isValidHorrorTarget(net.minecraft.entity.player.PlayerEntity p){return true;} public static void syncPlayer(net.minecraft.entity.player.ServerPlayerEntity p,boolean b){if(!b)throw new Error();calls.merge(p.id,1,Integer::sum);}')
stub(tu+'entity.ai.HorrorAIState','ATTACKING,AMBUSHING,DORMANT,INVESTIGATING','','enum')
typ('pathfinding.PathNavigator','public double x,y,z;public int paths;public void func_75499_g(){}public boolean func_75492_a(double a,double b,double c,double d){x=a;y=b;z=c;paths++;return true;}')
stub(tu+'entity.ai.AbstractAdvancedHorrorEntity','''public int light;public boolean see;public HorrorAIState ai;
public net.minecraft.pathfinding.PathNavigator nav=new net.minecraft.pathfinding.PathNavigator();
public net.minecraft.pathfinding.PathNavigator func_70661_as(){return nav;}
public boolean func_70685_l(net.minecraft.entity.Entity p){return see;}public int analyzeLocalLight(){return light;}public void setAIState(HorrorAIState s){ai=s;}''','extends net.minecraft.entity.Entity')
typ('block.Blocks','public static final Block field_150350_a=new Block();')
append(mc+'util.math.BlockPos','public BlockPos func_177982_a(int a,int b,int c){return new BlockPos(a+x,b+y,c+z);}')
typ('world.ISeedReader','net.minecraft.block.BlockState func_180495_p(net.minecraft.util.math.BlockPos p);boolean func_180501_a(net.minecraft.util.math.BlockPos p,net.minecraft.block.BlockState s,int flags);','','interface')
stub('net.minecraftforge.registries.IForgeRegistryEntry','','','interface')
stub('net.minecraftforge.registries.IForgeRegistry','T getValue(net.minecraft.util.ResourceLocation r);','<T extends IForgeRegistryEntry>','interface')
stub('net.minecraftforge.registries.ForgeRegistries','public static IForgeRegistry<net.minecraft.block.Block> BLOCKS=r->new net.minecraft.block.Block();')
typ('block.Block','public BlockState func_176223_P(){BlockState s=new BlockState();s.b=this;return s;}','implements net.minecraftforge.registries.IForgeRegistryEntry')

append(tu+"entity.ai.AbstractAdvancedHorrorEntity","public int action;public void triggerActionTicks(int n){action=n;}public double func_70068_e(net.minecraft.entity.Entity p){double dx=x-p.x,dy=y-p.y,dz=z-p.z;return dx*dx+dy*dy+dz*dz;}")
