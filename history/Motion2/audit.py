"""Offline check of a rebuilt Motion 2 jar and the corresponding mrpack."""
import hashlib, json, re, struct, sys, zipfile
from pathlib import Path as P
out=P(sys.argv[1]) if len(sys.argv)>1 else P('release')
jar=out/'theunseen-1.3.0-preview4-motion2.jar'
pack=out/'TheUnseen-Motion2.mrpack'
with zipfile.ZipFile('base.jar') as base,zipfile.ZipFile(jar) as z:
 assert z.testzip()==None
 names=set(z.namelist())
 assert len(names)==len(z.namelist()) and not set(base.namelist())-names
 print('Foundry entries',len(base.namelist()),'Motion 2 entries',len(names))
 assert not any(n.startswith(('lab/','net/minecraft/','dev/tr7zw/')) for n in names)
 items=[n for n in names if n.startswith(('assets/','data/'))]
 for n in items:
  assert z.read(n)==base.read(n)
 print('Foundry assets and data retained',len(items))
 for n in sorted(names):
  if n.endswith('.class'): assert z.read(n)[6:8]==bytes([0,52]),n
  if re.search(r'/armor/nightfall_mk[1-4]_layer_1.png$',n):
   size=struct.unpack('>II',z.read(n)[16:24])
   assert size==(512,512),size
   print('Glove atlas',n,size)
 for m in ('client.MotionHeldMixin','client.MotionPlayerMixin'):
  assert m in json.loads(z.read('theunseen.mixins.json'))['client']
 assert b'8-motion' in z.read('com/theunseen/network/ModNetworking.class')
 assert b'1.3.0-preview4-motion2' in z.read('META-INF/MANIFEST.MF')
 assert len([n for n in names if re.search(r'/armor/nightfall_mk[1-4]_layer_1.png$',n)])==4
 print('PASS Java 8, mixins, protocol, metadata, no QA or third-party classes')
with zipfile.ZipFile(pack) as z:
 assert z.testzip()==None and len(z.namelist())==2
 assert z.read('overrides/mods/'+jar.name)==jar.read_bytes()
 ix=json.loads(z.read('modrinth.index.json'))
 assert ix['dependencies']=={'minecraft':'1.16.5','forge':'36.2.39'}
 for f in ix['files']:
  assert f['env']=={'client':'required','server':'unsupported'}
  assert f['downloads'][0].startswith('https://cdn.modrinth.com/data/')
  assert len(f['hashes']['sha512'])==128
 assert len(ix['files'])==2
 print('PASS mrpack, embedded JAR and client dependencies')
for p in [jar,pack]:
 print(hashlib.sha256(p.read_bytes()).hexdigest(),p.name)
