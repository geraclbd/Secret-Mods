import bpy as b,json,math
from mathutils import Vector as V, Matrix, Euler
from pathlib import Path
from bpy_extras.object_utils import world_to_camera_view
s=b.context.scene;rig=b.data.objects['Other You   /   Controls'];d=json.loads((Path(__file__).parent/'rig.json').read_text())
assert len(s.timeline_markers)==11 and all(i.packed_file for i in b.data.images if i.source=='FILE')
C=Matrix(((1,0,0),(0,0,1),(0,-1,0)))
err=0;safe=1;num=0
for f,frame in enumerate(d['frames'],1):
 s.frame_set(f);out=[]
 for (name,parent,offset,skin,flesh),pose in zip(d['bones'],frame):
  base=out[parent] if parent>=0 else Matrix.Translation((0,0,2.4))
  local=Matrix.Translation(C@(V(offset)+V(pose[:3]))*.1)@(C@Euler(pose[3:6],'XYZ').to_matrix()@C.transposed()).to_4x4()@Matrix.Scale(max(.0001,pose[6]),4)
  m=base@local;out.append(m)
  actual=rig.pose.bones[name].matrix
  err=max(err,max(abs(a-bb) for j in range(4) for a,bb in zip(m[j],actual[j])));num+=1
 ob=b.data.objects['Other You   /   Body'].evaluated_get(b.context.evaluated_depsgraph_get())
 for v in ob.data.vertices:
  x,y,_=world_to_camera_view(s,s.camera,v.co)
  safe=min(safe,x,y,1-x,1-y)
print('VERIFY',num,'joint matrices | max delta',err,'| min camera margin',safe)
assert err<.0001 and safe>0
