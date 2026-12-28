import os,json,hashlib,zipfile,subprocess,sys,concurrent.futures as cf
from pathlib import Path as P
def get(path,info):
 p=P(path)
 p.parent.mkdir(parents=True,exist_ok=True)
 def valid():return p.exists() and all(not info.get(key) or hashlib.new(key,p.read_bytes()).hexdigest()==info[key] for key in ('sha1','sha512'))
 if valid(): return True
 urls=[info["url"]]
 if info.get('path'):urls+=['https://repo.maven.apache.org/maven2/'+info['path'],'https://maven.minecraftforge.net/'+info['path'],'https://libraries.minecraft.net/'+info['path']]
 for url in dict.fromkeys(urls):
  if not url:continue
  if subprocess.run(['curl','-Ls','-f','--max-time','55',url,'-o',path]).returncode==0 and valid():return True
 print('FAILED',path,urls[0],p.stat().st_size if p.exists() else '')
 return False
def loc(key):
 key=key.strip('[]'); part,_,ext=key.partition('@'); args=part.split(':')
 return 'libraries/'+args[0].replace('.','/')+'/'+args[1]+'/'+args[2]+'/'+'-'.join(args[1:])+'.'+(ext or 'jar')
inst=zipfile.ZipFile("forge-installer.jar")
for f in inst.namelist():
 if f.startswith('maven/') and f.endswith('.jar'):
  a=P('libraries/'+f[6:]);a.parent.mkdir(parents=True,exist_ok=True);a.write_bytes(inst.read(f))
if not get('mc.json',next(v for v in json.load(open('versions.json'))['versions'] if v['id']=='1.16.5')):sys.exit(1)
mc=json.load(open('mc.json'));profile=json.load(inst.open('install_profile.json'));forge=json.load(inst.open('version.json'))
jobs={'client.jar':mc['downloads']['client']}
for mod in ['not-enough-animations','first-person-model']:
 info=json.load(open(mod+'.json'))[0]['files'][0]
 jobs['mods/'+info['filename']]={'url':info['url'],**info['hashes']}
cp={};natives=[]
for source in [profile,mc,forge]:
 for lib in source['libraries']:
  if not any(r.get('action')=='allow' and r.get('os',{}).get('name','linux')=='linux' or r.get('action')=='disallow' and r.get('os',{}).get('name')!='linux' for r in lib.get('rules',[{'action':'allow'}])):continue
  dl=lib['downloads']; a=dl.get('artifact')
  if a:
   path='libraries/'+a['path']
   if a['url']:jobs[path]=a
   if source!=profile:cp[':'.join(lib['name'].split(':')[:2])]=path
  n=dl.get('classifiers',{}).get('natives-linux')
  if n:
   path='libraries/'+n['path'];jobs[path]=n;natives.append(path)
print(len(jobs),'dependencies')
with cf.ThreadPoolExecutor(12) as pool:
 results=list(pool.map(lambda p:get(p,jobs[p]),jobs))
print(sum(results),'ok')
if not all(results):sys.exit('Some dependencies could not be verified')
for f in natives:
 if not P(f).exists():continue
 with zipfile.ZipFile(f) as z:
  for a in z.namelist():
   if a.endswith('.so'):z.extract(a,'natives')
vals={k:loc(v['client']) if v['client'].startswith('[') else v['client'].strip("'") for k,v in profile['data'].items()}
P('bin.lzma').write_bytes(inst.read('data/client.lzma'))
vals.update(MINECRAFT_JAR='client.jar',BINPATCH='bin.lzma')
P('cp.txt').write_text(':'.join(list(cp.values())+[vals['PATCHED'],loc('net.minecraftforge:forge:1.16.5-36.2.39:universal'),vals['MC_EXTRA'],vals['MC_SRG']]))
def arg(s):
 if s.startswith('['):return loc(s)
 if s.startswith('{'):return vals[s[1:-1]]
 return s
for pr in profile['processors']:
 main=loc(pr['jar'])
 if not P(main).is_file():sys.exit('Missing '+main)
 entry=zipfile.ZipFile(main).read('META-INF/MANIFEST.MF').decode().split('Main-Class: ')[-1].splitlines()[0]
 params=['java','-Xmx1200m','-cp',':'.join([main]+list(map(loc,pr['classpath']))),entry]+list(map(arg,pr['args']))
 print(entry);subprocess.run(params,check=True)
 for k,v in pr.get('outputs',{}).items():
  digest=hashlib.sha1(P(arg(k)).read_bytes()).hexdigest()
  print(k,digest,arg(v))
  if digest!=arg(v):sys.exit('Output digest mismatch '+k)
