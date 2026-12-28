import os,json,bpy as b,math
from pathlib import Path
from mathutils import Vector as V,Matrix,Euler
here=Path(__file__).resolve().parent;os.chdir(here);D=json.load(open('studio.json'))
b.ops.wm.read_factory_settings(use_empty=True)
S=b.context.scene;S.name='FOUNDRY / NIGHTFALL'
S.frame_start=1;S.frame_end=90;S.render.fps=20
S.render.engine='CYCLES';S.cycles.device='CPU';S.cycles.samples=6;S.cycles.use_denoising=False;S.cycles.max_bounces=1;S.cycles.diffuse_bounces=1
S.render.resolution_x=1920;S.render.resolution_y=2122;S.render.resolution_percentage=100
S.view_settings.view_transform='AgX';S.view_settings.look='AgX - Medium High Contrast'
S.world=b.data.worlds.new('Studio');S.world.color=(.21,.26,.34);S.render.film_transparent=True
def obj(name,data=None):
 o=b.data.objects.new(name,data);collection.objects.link(o);return o
def mat(key,luminous=False):
 m=b.data.materials.new(key+(' • glow' if luminous else ''));m.use_nodes=True;nt=m.node_tree;bs=nt.nodes.get('Principled BSDF')
 bs.inputs['Roughness'].default_value=.5;bs.inputs['Metallic'].default_value=.15
 tx=nt.nodes.new('ShaderNodeTexImage');tx.image=b.data.images.load(str(here/'resources/assets/theunseen'/D['textures'][key]),check_existing=True);tx.interpolation='Closest';tx.location=(-360,220)
 nt.links.new(tx.outputs[0],bs.inputs['Base Color'])
 if luminous:nt.links.new(tx.outputs[0],bs.inputs['Emission Color']);bs.inputs['Emission Strength'].default_value=1.35
 return m
def key(o):o.keyframe_insert(data_path='rotation_quaternion',frame=f);o.keyframe_insert(data_path='location',frame=f)
for i,(name,parts,tex,opts) in enumerate(D['titles']):
 gun=i<9;suit=9<=i<13
 C=Matrix(((0,0,1),(1,0,0),(0,1,0))) if gun else Matrix(((1,0,0),(0,0,1),(0,-1 if suit else 1,0)))
 det=C.determinant();x,y,w,h=D['layout'][name]
 collection=b.data.collections.new(f'{i+1:02d}   {name}');S.collection.children.link(collection)
 container=obj(name+'   /   Pivot');container.empty_display_size=.22;container.location=((x+w/2-960)*.01,0,(1061-y-h/2)*.01)
 parent=obj(name+'   /   Motion');parent.parent=container;parent.rotation_mode='QUATERNION';parent.empty_display_size=.12
 material=[mat(tex),mat(tex,True)]
 raw=list(D['kit'][name]);points=[];geometry={}
 if suit:
  # Display-only dark lining stands in for the player visible behind the plates.
  for side,arm,leg in [(1,'left','bootL'),(-1,'right','bootR')]:
   raw.append([arm,7,side-1.96,-1.89,-1.92,3.92,11.74,3.84])
   raw.append([leg,7,-1.92,.06,-1.93,3.84,11.78,3.86])
  raw.append(['helmet',0,-3.93,-7.94,-4,7.86,7.84,7.95])
 for group in parts:
  v=[];polys=[];uv=[];mats=[]
  offset=V({'left':(5,2,0),'right':(-5,2,0),'bootL':(2,12,0),'bootR':(-2,12,0)}.get(group,(0,0,0)))
  for g,m,X,Y,Z,W,H,d in raw:
   if g!=group:continue
   n=len(v);u=1+64*(m%4);t=73+40*(m//4)
   for k in range(8):
    q=C@V((X+(W if k&1 else 0),Y+(H if k&2 else 0),Z+(d if k&4 else 0)))
    v.append(q);points.append(q+C@offset)
   for a,rt,l,U,T,du,dv in [[0,1,2,u+d,t+d,W,H],[5,4,7,u+d*2+W,t+d,W,H],[4,0,6,u,t+d,d,H],[1,5,3,u+d+W,t+d,d,H],[4,5,0,u+d,t,W,d],[2,3,6,u+d+W,t,W,d]]:
    face=[n+a,n+l,n+(l^a^rt),n+rt];txy=[(U,T),(U,T+dv),(U+du,T+dv),(U+du,T)]
    polys.append(face if det>0 else face[::-1]);uv.extend([(xx/256,1-yy/256) for xx,yy in (txy if det>0 else txy[::-1])]);mats.append(int(m==5))
  if not v:continue
  me=b.data.meshes.new(name+'.'+group);me.from_pydata(v,[],polys);me.update()
  model=obj(name+' / '+group,me);model.parent=parent;model.rotation_mode='QUATERNION'
  model.location=C@offset;geometry[group]=model
  for mat0 in material:me.materials.append(mat0)
  for face,m in zip(me.polygons,mats):face.material_index=m
  layer=me.uv_layers.new(name='Nightfall')
  for l,xy in enumerate(uv):layer.data[l].uv=xy
  if gun and group in D['attachments'].values() and group not in opts:
   model.hide_render=True;model.hide_viewport=True
 lo=V(map(min,zip(*points)));hi=V(map(max,zip(*points)));dim=hi-lo;center=(hi+lo)/2
 scale=(min(w*.83/(dim.x+.13*dim.y),h*.77/(dim.z+.2*dim.y+3)) if gun else min(w*.79/(dim.x+.28*dim.y),h*.82/(dim.z+.14*dim.y)))*.01
 parent.scale=(scale,)*3
 for f in range(1,91):
  if gun:
   act,t=(2,(f-1)/14) if f<16 else (4,(f-16)/49) if f<66 else (8,(f-66)/24)
   rows=D['frames'][name][str(act)];pos=t*(len(rows)-1);s0=rows[int(pos)];s1=rows[min(len(rows)-1,int(pos)+1)]
   pose=[a+(r-a)*(pos-int(pos)) for a,r in zip(s0,s1)];ang=[math.radians(p) for p in pose[3:6]]
   R=C@Euler(ang,'XYZ').to_matrix()@C.transposed()
   rot=Euler((.19,0,-.27+.18*math.sin(2*math.pi*f/90)),'XYZ').to_matrix()@R
   for idx,g in enumerate(parts):
    if g not in geometry or g=='bodyGroup':continue
    q=geometry[g];v=pose[(idx+1)*6:(idx+2)*6]
    q.location=C@V(v[:3]);q.rotation_quaternion=(C@Euler(v[3:],'XYZ').to_matrix()@C.transposed()).to_quaternion();key(q)
  else:
   az=(-.29+math.sin(2*math.pi*(f-1)/90)*.46) if i>=20 else (2*math.pi*(f-1)/90-.31)
   rot=Euler((.1+.04*math.sin(f*.07),0,az),'XYZ').to_matrix()
   if suit:
    for side,g in [(1,'left'),(-1,'right'),(1,'bootR'),(-1,'bootL')]:
     q=geometry[g];q.rotation_quaternion=Euler((.14*side*math.sin(4*math.pi*f/90),-.09*side if g in ('left','right') else 0,0),'XYZ').to_quaternion();key(q)
  parent.rotation_quaternion=rot.to_quaternion();parent.location=-(rot@center)*scale
  if gun:parent.location.x+=min(.14,max(-.14,(pose[2]-rows[-1][2])*.63))
  key(parent)
# Centre the complete animation envelope of each item in its own camera cell.
slots=sorted([o for o in S.objects if ' /   Pivot' in o.name],key=lambda o:o.name)
assert len(slots)==24
for a in b.data.actions:
 for c in a.fcurves:
  for k in c.keyframe_points:k.interpolation='LINEAR'
index={}
for name,parts,tex,opts in D['titles']:
 item=b.data.objects[name+'   /   Pivot'];index[name]=(item,[o for o in item.children_recursive if o.type=='MESH' and not o.hide_render],[])
for f in range(1,91):
 S.frame_set(f)
 for name,(item,models,limits) in index.items():
  for model in models:
   v=model.matrix_world
   for q in model.bound_box:
    pt=v@V(q)-item.location;limits.append((pt.x,pt.z))
for name,(item,models,limits) in index.items():
 xs,zs=zip(*limits);w,h=D['layout'][name][2:]
 fac=min(.93*w*.01/(max(xs)-min(xs)),.916*h*.01/(max(zs)-min(zs)),1.28)
 item.scale=(fac,)*3
 item.location.x-=fac*(max(xs)+min(xs))*.5;item.location.z-=fac*(max(zs)+min(zs))*.5
 print('FIT',name,round(fac,3))

collection=S.collection
for a in b.data.actions:
 for c in a.fcurves:
  for k in c.keyframe_points:k.interpolation='LINEAR'
for f,name in [(1,'Выстрел'),(16,'Перезарядка'),(66,'Осмотр')]:S.timeline_markers.new(name,frame=f)
camdata=b.data.cameras.new('Studio lens');cam=obj('Camera',camdata);camdata.type='ORTHO';camdata.ortho_scale=21.22
cam.location=(0,-40,0);cam.rotation_euler=(math.pi/2,0,0);S.camera=cam
for j,(loc,col,power,sz) in enumerate([((-5,-9,10),(.82,.92,1),4800,12),((8,-6,-2),(1,.81,.65),2220,10),((0,3,3),(.45,.75,1),6000,13),((-8,-5,-5),(.71,.86,1),1680,6)]):
 a=b.data.lights.new('Softbox','AREA');a.energy=power;a.color=col;a.shape='DISK';a.size=sz;o=obj('Studio '+str(j),a);o.location=loc;o.rotation_euler=(-V(loc)).to_track_quat('-Z','Y').to_euler()
S.frame_set(1)
for area in b.context.screen.areas:
 if area.type=='VIEW_3D':
  sp=area.spaces.active;sp.region_3d.view_perspective='CAMERA';sp.overlay.show_overlays=False;sp.shading.color_type='TEXTURE';sp.shading.light='STUDIO'
b.ops.file.pack_all();S.render.filepath='//shots/foundry-';b.context.preferences.filepaths.save_version=0
b.ops.wm.save_as_mainfile(filepath=str(here/'release/Nightfall-Foundry.blend'),compress=True)
for f in [35]:
 S.frame_set(f);S.render.filepath=str(here/f'review{f}.png');b.ops.render.render(write_still=True)
