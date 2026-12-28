import json,zipfile
from pathlib import Path
k=json.load(open('kit.json')); z=zipfile.ZipFile(next(Path('release').glob('*.jar')))
ru=json.loads(z.read('assets/theunseen/lang/ru_ru.json'));dims=[(3,276)]*3+[(4,510),(7,314),(4,470)]
mask=list(k['attachments'].values())
names=k['ids']+['nightfall_mk'+str(i) for i in range(1,5)]+k['gren']+k['relics']
frames={};titles=[];labels={};layout={};top=0;idx=0
for n,h in dims:
 for j in range(n):
  name=names[idx];layout[name]=[1920*j/n,top,1920/n,h]
  labels[name]=ru.get('item.theunseen.'+name,name)
  if idx<9:
   lines=Path('qa/'+name+'.boxes').read_text().splitlines();bs=k['kit'][name]
   assert len(lines)==len(bs)
   for line,box in zip(lines,bs):
    g,*v=line.split();p=list(map(float,v));assert any(b[0]==g and b[2:]==p[:6] and p[6]==1+64*(b[1]%4) and p[7]==73+40*(b[1]//4) for b in bs)
   parts=['bodyGroup','boltOrSlide','magazine','feedCover','energyCore','trigger']+mask
   anim={}
   for l in open('qa/'+name+'.frames'):
    row=l.split();q=[float(x) for x in row[2:8]]
    for part in parts:
     o=row.index(part)+1;q.extend(map(float,row[o:o+6]))
    anim.setdefault(row[0],[]).append([round(x,6) for x in q])
   frames[name]=anim
  else:
   parts=list(dict.fromkeys(b[0] for b in k['kit'][name]))
  base=name if not 9<=idx<13 else name+'_layer_1'
  on=[] if idx>=9 else ['opticReflex'] if idx in [3,4,7] else ['opticScope'] if idx in [5,6] else []
  titles.append([name,parts,base,on])
  idx+=1
 top+=h
print('Render sheet',top,len(titles));json.dump(dict(titles=titles,layout=layout,frames=frames,labels=labels,**k),open('studio.json','w'),separators=(',',':'),ensure_ascii=False)
print({n:labels[n] for n in names[-11:]})
