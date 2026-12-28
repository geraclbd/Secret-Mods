from pathlib import Path
import zipfile,json,hashlib,struct
z=zipfile.ZipFile(next(Path('release').glob('*.jar')))
base=zipfile.ZipFile('base.jar')
paths=set(z.namelist())
assert len(paths)==len(z.namelist()) and set(base.namelist())<=paths and z.testzip() is None
for path in paths:
 if path.startswith(('assets/theunseen/','com/theunseen/client/nightfall/')) or path in ('META-INF/MANIFEST.MF','META-INF/mods.toml'):continue
 assert z.read(path)==base.read(path),path
for path in ['META-INF/MANIFEST.MF','META-INF/mods.toml']:
 assert b'1.3.0-preview4-foundry1' in z.read(path)
print('PASS archive, metadata, unchanged registries, server and data')
modelcnt=cubes=overrides=0
for n in Path('changes.txt').read_text().splitlines():
 if not n.startswith('assets/theunseen/models/item/'):continue
 d=json.loads(z.read(n))
 for texture in d['textures'].values():
  assert texture.startswith('theunseen:')
  im=z.read('assets/theunseen/textures/'+texture.split(':')[1]+'.png')
  assert im.startswith(b'\x89PNG\r\n\x1a\n') and struct.unpack('>II',im[16:24])==(512,512),n
 for ref in d.get('overrides',[]):
  assert ref['predicate']=={'blocking':1}
  assert 'assets/theunseen/models/'+ref['model'].split(':')[1]+'.json' in paths
  overrides+=1
 assert d['elements']
 for e in d['elements']:
  assert all(-16<=a<b<=32 for a,b in zip(e['from'],e['to'],strict=True)),(n,e)
  assert set(e['faces'])==set('up down north south east west'.split())
  for face in e['faces'].values():
   assert face['texture']=='#metal' and len(face['uv'])==4 and all(0<=v<=16 for v in face['uv']),(n,face)
  cubes+=1
 modelcnt+=1
assert modelcnt==41 and overrides==3
print('PASS',modelcnt,'models,',cubes,'elements including variants, UV, textures and',overrides,'shield redirects')
print(hashlib.sha256(Path(z.filename).read_bytes()).hexdigest())
