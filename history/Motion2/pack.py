from pathlib import Path as P
import zipfile,hashlib,json,sys,shutil
source=P(sys.argv[1]) if len(sys.argv)>1 else P('../deps')
out=P(sys.argv[2]) if len(sys.argv)>2 else P('../out'); out.mkdir(parents=True,exist_ok=True)
version='1.3.0-preview4-motion2'
jar=P('theunseen-'+version+'.jar')
addons=[]
for project in ['first-person-model','not-enough-animations']:
 x=json.loads((source/(project+'.json')).read_bytes())[0]
 assert x['id'] in ['tt2mDlOP','XUvmWJbt'] and '1.16.5' in x['game_versions'] and 'forge' in x['loaders']
 f=x['files'][0]
 data=(source/'mods'/f['filename']).read_bytes()
 assert len(data)==f['size']
 assert all(hashlib.new(k,data).hexdigest()==f['hashes'][k] for k in ('sha1','sha512'))
 addons.append(dict(path='mods/'+f['filename'],downloads=[f['url']],fileSize=f['size'],hashes=f['hashes'],env={'client':'required','server':'unsupported'}))
index=dict(formatVersion=1,game='minecraft',versionId=version,name='The Unseen | Nightfall Motion 2',summary='The Unseen + First-person Model + Not Enough Animations. Forge 1.16.5.',dependencies={'minecraft':'1.16.5','forge':'36.2.39'},files=addons)
pack=out/'TheUnseen-Motion2.mrpack'
shutil.copyfile(jar,out/jar.name)
with zipfile.ZipFile(pack,'w',zipfile.ZIP_DEFLATED,compresslevel=5) as z:
 z.writestr('modrinth.index.json',json.dumps(index,ensure_ascii=False,indent=2))
 z.write(jar,'overrides/mods/'+jar.name)
with zipfile.ZipFile(pack) as z:
 assert not z.testzip()
 assert z.read('overrides/mods/'+jar.name)==(out/jar.name).read_bytes()
 assert len(z.namelist())==2
 i=json.loads(z.read('modrinth.index.json'))
 assert i['formatVersion']==1 and i['dependencies']['forge']=='36.2.39' and len(i['files'])==2
 for mod in i['files']:
  assert mod['downloads'][0].startswith('https://cdn.modrinth.com/data/') and (source/mod['path']).stat().st_size==mod['fileSize']
  print('OK client dependency:',mod['path'],mod['fileSize'],'bytes, SHA-1 + SHA-512')
for p in [jar,pack]:
 print(p.name,p.stat().st_size,hashlib.sha256(p.read_bytes()).hexdigest())
