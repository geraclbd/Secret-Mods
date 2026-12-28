from pathlib import Path
import base64,zipfile,json
src=Path('viewer.template').read_text();zz=zipfile.ZipFile(next(Path('release').glob('*.jar')))
D=Path('stage');groups,ru=json.load(open(D/'cast.json'));data=[]
def inline(data,mime='image/png'):return 'data:'+mime+';base64,'+base64.b64encode(data).decode()
sounds='ceiling_click colossus_horn crawler_idle error_glitch faceless_breath frenzied hollow_idle god_ambient mimic_reveal ambient_day21_void other_you_shift rootborn_creak sleepless_twitch smiling_whisper thousand_eyes_hum unseen_attack watcher_stare weeping_cry'.split()
sounds[5]='frenzied_idle'
for i,n in enumerate(ru):
 name,mid,scale,nodes,_,frames=json.load(open(D/f'{i}.json'))
 if i==10:
  rig=json.load(open('rig.json'))
  parts=[[key,p,[],[v+[0] for v in skin if not(key in ['Mask','Jaw'] and v[6]==32)]+[v+[1] for v in flesh]] for key,p,loc,skin,flesh in rig['bones']]
  size=64
 else:
  j=json.load(open(f'visual/{i}.json'));size=j['size'];parts=[[key,p,[],bs] for key,p,bs in j['bones']]
 uv=inline((D/f'{i}.png').read_bytes());aux=inline((D/f'{i}e.png').read_bytes())
 samples=[[round(v*1000) for q in f for v in q] for f in frames]
 fx=inline(zz.read('assets/theunseen/sounds/hunt_'+sounds[i]+'.ogg'),'audio/ogg')
 data.append([n,[size,parts],uv,aux if i!=10 else '',aux if i==10 else '',fx,samples,[mid,scale]])
forest=inline(zz.read('assets/theunseen/textures/gui/menu/layer_forest_far.png'))
Path('release/Chorus-Bestiary.html').write_text(src.replace('___DATA___',json.dumps(data,ensure_ascii=False,separators=(',',':'))).replace('___FOREST___',forest))
