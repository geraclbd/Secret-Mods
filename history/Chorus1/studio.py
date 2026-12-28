import bpy as b, math, os, json
from mathutils import Vector as V, Euler, Matrix
from pathlib import Path
here=Path(__file__).resolve().parent
os.chdir(here);D=here/'stage'
b.ops.wm.read_factory_settings(use_empty=True)
S=b.context.scene;S.name='THE UNSEEN  /  CHORUS 01'
S.frame_start=1;S.frame_end=112;S.render.fps=20
S.render.engine='CYCLES';S.cycles.device='CPU';S.cycles.samples=6;S.cycles.use_denoising=False
S.cycles.max_bounces=1;S.cycles.diffuse_bounces=1;S.cycles.sample_clamp_indirect=1.6
S.render.resolution_x=2280;S.render.resolution_y=1320;S.render.resolution_percentage=100
S.view_settings.view_transform='AgX';S.view_settings.look='AgX - Medium High Contrast'
S.world=b.data.worlds.new('Frost');S.world.color=(.12,.15,.23)
groups,ru=json.load(open(D/'cast.json'));C=Matrix(((1,0,0),(0,0,1),(0,-1,0)))
def make(name,data):
 o=b.data.objects.new(name,data);collection.objects.link(o);return o
def mat(name,file,eye=None):
 m=b.data.materials.new(name);m.use_nodes=True;nt=m.node_tree;bs=nt.nodes.get('Principled BSDF');bs.inputs['Roughness'].default_value=.73
 for a,src in enumerate([file,eye]):
  if not src:continue
  tx=nt.nodes.new('ShaderNodeTexImage');tx.image=b.data.images.load(str(D/src),check_existing=True);tx.interpolation='Closest';tx.location=(-650,240-a*360)
  if not a:nt.links.new(tx.outputs[0],bs.inputs['Base Color'])
  else:
   mix=nt.nodes.new('ShaderNodeMixRGB');mix.location=(-310,-100);mix.inputs[1].default_value=(0,0,0,1)
   nt.links.new(tx.outputs[1],mix.inputs[0]);nt.links.new(tx.outputs[0],mix.inputs[2])
   nt.links.new(mix.outputs[0],bs.inputs['Emission Color']);bs.inputs['Emission Strength'].default_value=1.5
 return m
def key(act,pb,prop,samples):
 path=pb.path_from_id(prop)
 for j,values in enumerate(zip(*samples)):
  if max(values)-min(values)<1e-7:continue
  curve=act.fcurves.new(data_path=path,index=j,action_group=pb.name)
  curve.keyframe_points.add(len(values))
  curve.keyframe_points.foreach_set('co',[x for f,num in enumerate(values,1) for x in (f,num)])
  for k in curve.keyframe_points:k.interpolation='LINEAR'
  curve.update()
for ix,id in enumerate(sum(groups,[])):
 name,mid,scale,bones,faces,frames=json.load(open(D/f'{id}.json'))
 label=f'{ix+1:02d}   {ru[id]}'
 collection=b.data.collections.new(label);S.collection.children.link(collection)
 rest=[V(p[:3]) for p in frames[0]]
 A=b.data.armatures.new(name);rig=make(label+'   /   Rig',A);rig.location=((ix%6-2.5)*4,0,(1-ix//6)*4.45)
 b.context.view_layer.objects.active=rig;rig.select_set(True);A.display_type='STICK';rig.show_in_front=True
 b.ops.object.mode_set(mode='EDIT');heads=[];ed=[]
 for j,(nm,p) in enumerate(bones):
  h=(heads[p] if p>=0 else -(C@V(mid))*scale)+(C@rest[j])*scale
  heads.append(h);k=A.edit_bones.new(nm);k.head=h;k.tail=h+V((0,.135,0))
  if p>=0:k.parent=ed[p]
  ed.append(k)
 b.ops.object.mode_set(mode='OBJECT')
 verts=[];polys=[];indices=[];uv=[];groups2=[[] for _ in bones]
 for j,v,mirror,matid,(u,y,w,h) in faces:
  n=len(verts);verts.extend([heads[j]+(C@V(q))*scale for q in v]);groups2[j].extend(range(n,n+4))
  order=[0,3,2,1] if mirror else [0,1,2,3]
  polys.append(tuple(n+k for k in order));indices.append(matid);t=[(u,1-y),(u,1-y-h),(u+w,1-y-h),(u+w,1-y)]
  uv.extend(t[k] for k in order)
 me=b.data.meshes.new(name+' • UV');me.from_pydata(verts,[],polys);me.update()
 ob=make(label+'   /   Body',me);ob.parent=rig
 me.materials.append(mat(name,f'{id}.png',None if id==10 else f'{id}e.png'))
 if id==10:me.materials.append(mat('echo',f'{id}e.png'))
 for po,i in zip(me.polygons,indices):po.material_index=i
 layer=me.uv_layers.new(name='Minecraft')
 for i,xy in enumerate(uv):layer.data[i].uv=xy
 for (nm,p),g in zip(bones,groups2):
  if g:ob.vertex_groups.new(name=nm).add(g,1,'REPLACE')
 ob.modifiers.new('Pose','ARMATURE').object=rig
 rig.animation_data_create();act=b.data.actions.new(name+'  /  Emergence & combat');rig.animation_data.action=act
 for j,(nm,p) in enumerate(bones):
  pb=rig.pose.bones[nm];pb.rotation_mode='QUATERNION'
  loc=[];rot=[];sc=[]
  for f in frames:
   v=f[j];q=(C@Euler(v[3:6],'XYZ').to_matrix()@C.transposed()).to_quaternion()
   if rot and q.dot(rot[-1])<0:q.negate()
   rot.append(q);loc.append((C@(V(v[:3])-rest[j]))*scale);sc.append((max(.000001,v[6]),)*3)
  pb.location=loc[0];pb.rotation_quaternion=rot[0];pb.scale=sc[0]
  for prop,seq in [('location',loc),('rotation_quaternion',rot),('scale',sc)]:key(act,pb,prop,seq)
 rig.select_set(False);print('BUILT',name,len(act.fcurves),flush=True)
collection=S.collection
for f,nm in [(1,'Покой'),(10,'Движение'),(27,'Раскрытие'),(46,'I'),(72,'II'),(98,'III'),(110,'Возврат')]:S.timeline_markers.new(nm,frame=f)
camera=b.data.cameras.new('Full cast');cam=make('Camera',camera);camera.type='ORTHO';S.camera=cam
cam.location=(0,-40,.12);cam.rotation_euler=(math.pi/2,0,0);camera.ortho_scale=24.6
for j,(loc,col,power,sz) in enumerate([((-5,-9,10),(.72,.86,1),4100,12),((8,-6,-2),(1,.72,.54),2100,10),((0,3,3),(.28,.65,1),5300,13),((-8,-5,-5),(.7,.82,1),1250,6)]):
 a=b.data.lights.new('Softbox','AREA');a.energy=power;a.color=col;a.shape='DISK';a.size=sz;o=make('Studio '+str(j),a);o.location=loc;o.rotation_euler=(-V(loc)).to_track_quat('-Z','Y').to_euler()
S.frame_set(39);b.context.view_layer.objects.active=None
for area in b.context.screen.areas:
 if area.type=='VIEW_3D':
  sp=area.spaces.active;sp.region_3d.view_perspective='CAMERA';sp.overlay.show_overlays=False;sp.shading.color_type='TEXTURE';sp.shading.light='STUDIO'
b.ops.file.pack_all();S.render.filepath='//shots/chorus-';b.context.preferences.filepaths.save_version=0
b.ops.wm.save_as_mainfile(filepath=str(here/'release/Chorus-Bestiary.blend'),compress=True)
S.render.filepath=str(here/'review.png');b.ops.render.render(write_still=True)
