import bpy as b, math, os, json
from mathutils import Vector as V, Euler, Matrix
from pathlib import Path
here=Path(__file__).resolve().parent
os.chdir(here)
b.ops.wm.read_factory_settings(use_empty=True)
S=b.context.scene;S.name='THE UNSEEN  /  ECHO 01'
S.frame_start=1;S.frame_end=200;S.render.fps=20
S.render.engine='CYCLES';S.cycles.device='CPU';S.cycles.samples=6;S.cycles.use_denoising=False
S.cycles.max_bounces=1;S.cycles.diffuse_bounces=1;S.cycles.sample_clamp_indirect=1.8
S.render.resolution_x=800;S.render.resolution_y=640;S.render.resolution_percentage=100
S.render.use_persistent_data=True
S.view_settings.view_transform='AgX';S.view_settings.look='AgX - Medium High Contrast'
S.world=b.data.worlds.new('Frost');S.world.color=(.055,.085,.13)
def make(name,data):
 o=b.data.objects.new(name,data);S.collection.objects.link(o);return o
def mat(name,rgb=None,file=None,glow=0):
 m=b.data.materials.new(name);m.use_nodes=True;nt=m.node_tree;bs=nt.nodes.get('Principled BSDF')
 bs.inputs['Roughness'].default_value=.69
 if file:
  tx=nt.nodes.new('ShaderNodeTexImage');tx.image=b.data.images.load(str(here/file),check_existing=True);tx.interpolation='Closest';tx.location=(-400,240)
  nt.links.new(tx.outputs[0],bs.inputs['Base Color'])
  if glow:nt.links.new(tx.outputs[0],bs.inputs['Emission Color'])
 else:
  bs.inputs['Base Color'].default_value=(*rgb,1);bs.inputs['Emission Color'].default_value=(*rgb,1);m.diffuse_color=(*rgb,1)
 bs.inputs['Emission Strength'].default_value=glow
 return m
materials=[mat('01   /   Host',file='skin.png'),mat('02   /   Marrow',file='other_you_echo.png'),mat('03   /   Ember',file='other_you_echo.png',glow=2.2)]
data=json.load(open('rig.json'));bones=data['bones']
C=Matrix(((1,0,0),(0,0,1),(0,-1,0)))
def vec(pt):return C@V(pt)*.1
A=b.data.armatures.new('Echo • 42');rig=make('Other You   /   Controls',A)
b.context.view_layer.objects.active=rig;rig.select_set(True);A.display_type='STICK';rig.show_in_front=True
b.ops.object.mode_set(mode='EDIT')
heads=[];ed=[];verts=[];polys=[];uv=[];indices=[];groups={}
for name,p,offset,skin,flesh in bones:
 h=(heads[p] if p>=0 else V((0,0,2.4)))+vec(offset);heads.append(h)
 k=A.edit_bones.new(name);k.head=h;k.tail=h+V((0,.19,0))
 if p>=0:k.parent=ed[p]
 ed.append(k)
 start=len(verts)
 for layer,boxes in enumerate((skin,flesh)):
  for x,y,z,w,H,d,u,v,r,mir in boxes:
   if not layer and name in ('Mask','Jaw') and u==32:continue
   n=len(verts)
   for i in range(8):verts.append(h+vec((x+(w+r if i&1 else -r),y+(H+r if i&2 else -r),z+(d+r if i&4 else -r))))
   for a,rt,l,U,W,du,dv in [[0,1,2,u+d,v+d,w,H],[5,4,7,u+d*2+w,v+d,w,H],[4,0,6,u,v+d,d,H],[1,5,3,u+d+w,v+d,d,H],[4,5,0,u+d,v,w,d],[2,3,6,u+d+w,v,w,d]]:
    polys.append(tuple(n+j for j in (a,l,l^a^rt,rt)));indices.append(2 if layer and u==32 and v in (16,32) else layer)
    uv.extend([(uu/64,1-vv/64) for uu,vv in [(U,W),(U,W+dv),(U+du,W+dv),(U+du,W)]])
 groups[name]=list(range(start,len(verts)))
b.ops.object.mode_set(mode='OBJECT')
me=b.data.meshes.new('Other You   /   104 solids');me.from_pydata(verts,[],polys);me.update()
ob=make('Other You   /   Body',me);ob.parent=rig
for m in materials:me.materials.append(m)
for po,i in zip(me.polygons,indices):po.material_index=i
layer=me.uv_layers.new(name='Minecraft')
for i,xy in enumerate(uv):layer.data[i].uv=xy
for name,g in groups.items():
 if g:ob.vertex_groups.new(name=name).add(g,1,'REPLACE')
bev=ob.modifiers.new('Studio edges','BEVEL');bev.width=.005;bev.segments=1;bev.use_clamp_overlap=False;bev.harden_normals=True
ob.modifiers.new('Pose','ARMATURE').object=rig
prev={}
for f,frame in enumerate(data['frames'],1):
 for (name,*_),pose in zip(bones,frame):
  pb=rig.pose.bones[name];pb.rotation_mode='QUATERNION'
  pb.location=vec(pose[:3]);q=(C@Euler(pose[3:6],'XYZ').to_matrix()@C.transposed()).to_quaternion()
  if name in prev and q.dot(prev[name])<0:q.negate()
  prev[name]=q;pb.rotation_quaternion=q;pb.scale=(max(.0001,pose[6]),)*3
  for prop in ['location','rotation_quaternion','scale']:pb.keyframe_insert(data_path=prop,frame=f,group=name)
act=rig.animation_data.action;act.name='Echo   /   Reveal + three strikes'
for curve in act.fcurves:
 for key in curve.keyframe_points:key.interpolation='LINEAR'
for f,name in [(1,'01  Копия'),(29,'02  Излом'),(56,'03  Раскрытие'),(78,'Охота'),(101,'Когти'),(108,'Удар I'),(130,'Укус'),(139,'Удар II'),(160,'Крюки'),(172,'Удар III'),(184,'Покой')]:S.timeline_markers.new(name,frame=f)
def look(o,at):o.rotation_euler=(V(at)-o.location).to_track_quat('-Z','Y').to_euler()
def light(name,loc,color,power,size,at=(0,0,1.8)):
 a=b.data.lights.new(name,'AREA');a.energy=power;a.color=color;a.shape='DISK';a.size=size;o=make(name,a);o.location=loc;look(o,at)
light('Key',(-3,-4.5,6),(.78,.89,1),630,4)
light('Edge • Polar',(-2,2,4.5),(.2,.68,1),950,2.7)
light('Edge • Ember',(3.5,1.3,3.8),(1,.23,.09),810,2.3)
light('Bounce',(2,-4,1),(.89,.56,.45),180,3)
floor=mat('Stage / basalt',(.012,.019,.032));slate=mat('Stage / slate',(.028,.04,.055));copper=mat('Stage / copper',(.68,.119,.021),glow=1.4)
b.ops.mesh.primitive_plane_add(size=200,location=(0,0,-.14));b.context.object.data.materials.append(floor)
b.ops.mesh.primitive_cylinder_add(vertices=128,radius=2.06,depth=.13,location=(0,0,-.078));pod=b.context.object;pod.data.materials.append(slate)
mod=pod.modifiers.new('Lip','BEVEL');mod.width=.027;mod.segments=3
for radius,z in [(1.93,-.011),(2.058,-.077)]:
 b.ops.mesh.primitive_torus_add(major_radius=radius,minor_radius=.007,major_segments=160,minor_segments=6,location=(0,0,z));b.context.object.data.materials.append(copper)
camera=b.data.cameras.new('Portrait');cam=make('Camera',camera);camera.type='ORTHO';S.camera=cam
for f,angle,scale,z in [(1,-.28,5.08,1.61),(52,.14,4.82,1.57),(85,.37,5.25,1.57),(108,.53,5.48,1.59),(139,-.62,5.45,1.52),(172,-.47,5.6,1.6),(200,.19,5.18,1.57)]:
 cam.location=(math.sin(angle)*10,-.31-math.cos(angle)*10,3.75);look(cam,(0,-.31,z));camera.ortho_scale=scale
 for prop in ['location','rotation_euler']:cam.keyframe_insert(data_path=prop,frame=f)
 camera.keyframe_insert(data_path='ortho_scale',frame=f)
S.frame_set(88);b.ops.object.select_all(action='DESELECT');b.context.view_layer.objects.active=rig
for area in b.context.screen.areas:
 if area.type=='VIEW_3D':
  sp=area.spaces.active;sp.region_3d.view_perspective='CAMERA';sp.overlay.show_overlays=False;sp.shading.color_type='TEXTURE';sp.shading.light='STUDIO'
b.ops.file.pack_all()
S.render.filepath='//frames/echo-'
b.context.preferences.filepaths.save_version=0
b.ops.wm.save_as_mainfile(filepath=str(here/'release/OtherYou-Echo.blend'),compress=True)
for f in [172,108,139,136,165,88]:
 S.frame_set(f);S.render.filepath=str(here/('review%d.png'%f));b.ops.render.render(write_still=True)
