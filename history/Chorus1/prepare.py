import os,json,zipfile,math
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
z=zipfile.ZipFile(next(Path('release').glob('*.jar')))
labels=json.loads(z.read('assets/theunseen/lang/ru_ru.json'))
names='ceiling_dweller colossus crawler error_entity faceless frenzied hollow horror_god mimic the_nothing other_you rootborn sleepless smiling_one thousand_eyes unseen watcher weeping_mother'.split()
groups=[[10,8,3],[2,0,5],[6,13,12],[11,4,17],[16,14,15],[1,9,7]]
D=Path('stage');D.mkdir(exist_ok=True)
json.dump([groups,[labels['entity.theunseen.'+n] for n in names]],open(D/'cast.json','w'),ensure_ascii=False)
nboxes=nbones=0
for i,name in enumerate(names):
 def read(n):return z.read('assets/theunseen/textures/entity/'+n+'.png')
 (D/f'{i}.png').write_bytes(read(name))
 (D/f'{i}e.png').write_bytes(read(name+('_echo' if i==10 else '_eyes')))
 if i==10:
  d=json.load(open('rig.json'));b=[];fs=[]
  for key,p,loc,skin,flesh in d['bones']:
   b.append([key,p,[v+[0] for v in skin if not(key in ['Mask','Jaw'] and v[6]==32)]+[v+[1] for v in flesh]])
  ticks=np.interp(np.arange(1,113),[1,6,36,39,46,56,63,72,82,86,98,108,112],[1,28,78,101,108,118,130,139,149,160,172,182,200])
  for f in ticks:
   row=d['frames'][int(round(f))-1]
   fs.append([list(np.array(q[:3])+loc)+q[3:] for q,(_,_,loc,_,_) in zip(row,d['bones'])])
  size=64
 else:
  d=json.load(open(f'visual/{i}.json'));b=d['bones'];fs=d['frames'];size=d['size']
  for k,p,boxes in b:
   for v in boxes:v.append(0)
 F=np.asarray(fs,dtype=float);N=len(F);B=len(b)
 R=Rotation.from_euler('xyz',F[:,:,3:6].reshape(-1,3)).as_matrix().reshape(N,B,3,3)*F[:,:,6,None,None]
 T=F[:,:,:3].copy();points=[];faces=[];maps=[];vlist=[]
 for j,(key,parent,boxes) in enumerate(b):
  assert parent<j
  if parent>=0:
   R[:,j]=R[:,parent]@R[:,j];T[:,j]=T[:,parent]+(R[:,parent]@T[:,j,:,None])[:,:,0]
  for x,y,z0,w,h,d,u,v,r,mir,tile in boxes:
   assert u+2*d+2*w<=size+.01 and v+d+h<=size+.01 and u>=0 and v>=0,(name,key)
   local=np.array([[x+(w+r if bool(k&1)^bool(mir) else -r),y+(h+r if k&2 else -r),z0+(d+r if k&4 else -r)] for k in range(8)])
   ii=len(points)*8;points.append((R[:,j]@local.T).transpose(0,2,1)+T[:,j,None,:])
   for a,rt,l,U,V,du,dv in [[0,1,2,u+d,v+d,w,h],[5,4,7,u+d*2+w,v+d,w,h],[4,0,6,u,v+d,d,h],[1,5,3,u+d+w,v+d,d,h],[4,5,0,u+d,v,w,d],[2,3,6,u+d+w,v,w,d]]:
    faces.append([ii+a,ii+rt,ii+l,tile]);maps.append([U/size,V/size,du/size,dv/size])
    vlist.append([j,local[[a,l,l^a^rt,rt]].tolist(),int(mir),int(tile),maps[-1]])
 P=np.concatenate(points,axis=1);lo=P.min(axis=(0,1));hi=P.max(axis=(0,1));mid=(lo+hi)*.5
 width=max(hi[0]-lo[0],(hi[2]-lo[2])*.74)
 scale=min(3.28/width,3.55/(hi[1]-lo[1]))
 print(i,name,B,len(points),np.round((hi-lo)*scale,2),np.round(lo,1),np.round(hi,1))
 np.savez(D/f'{i}.npz',points=(P-mid)*scale,faces=np.int32(faces),uv=np.float32(maps))
 json.dump([name,mid.tolist(),scale,[[k,p] for k,p,t in b],vlist,F.tolist()],open(D/f'{i}.json','w'))
 nbones+=B;nboxes+=len(points)
print('TOTAL',nbones,nboxes)
