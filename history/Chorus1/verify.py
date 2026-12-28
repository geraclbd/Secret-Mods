import bpy as b,json,math,os
from pathlib import Path
from mathutils import Matrix,Vector as V,Euler
os.chdir(Path(__file__).parent);s=b.context.scene;cast=json.load(open('stage/cast.json'))[0]
C=Matrix(((1,0,0),(0,0,1),(0,-1,0)))
rigs=sorted([o for o in s.objects if o.type=='ARMATURE'],key=lambda x:x.name)
assert len(rigs)==18 and len([im for im in b.data.images if im.packed_file])==36
data=[json.load(open('stage/%d.json'%i)) for i in sum(cast,[])]
err=0;count=0
for f in range(1,113):
 s.frame_set(f)
 for o,(_,mid,scale,bones,_,frames) in zip(rigs,data):
  assert len(o.pose.bones)==len(bones)
  t=[]
  for (name,p),q in zip(bones,frames[f-1]):
   base=t[p] if p>=0 else Matrix.Translation(-(C@V(mid))*scale)
   m=base@Matrix.Translation((C@V(q[:3]))*scale)@(C@Euler(q[3:6],'XYZ').to_matrix()@C.transposed()).to_4x4()@Matrix.Scale(max(.000001,q[6]),4)
   t.append(m);delta=o.pose.bones[name].matrix-m
   err=max(err,*(v.length for v in delta));count+=1
print('POSE CHECK',count,'max row error',err,flush=True)
assert err<.0002
