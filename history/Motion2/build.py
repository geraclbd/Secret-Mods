from pathlib import Path
import zipfile,json,hashlib
v='1.3.0-preview4-motion2'
target=Path('theunseen-'+v+'.jar')
def encoded(x):return json.dumps(x,separators=(',',':'),ensure_ascii=False).encode()
changes={str(p.relative_to('build')):p.read_bytes() for p in Path('build').rglob('*.class')}
with zipfile.ZipFile('base.jar') as old, zipfile.ZipFile(target,'w',compression=zipfile.ZIP_DEFLATED,compresslevel=7) as new:
    mx=json.loads(old.read('theunseen.mixins.json'))
    mx['client']+=['client.MotionPlayerMixin','client.MotionHeldMixin']
    changes['theunseen.mixins.json']=encoded(mx)
    for path in ['META-INF/mods.toml','META-INF/MANIFEST.MF']:
        changes[path]=old.read(path).replace(b'1.3.0-preview4-foundry1',v.encode())
    for name in old.namelist():
        if name not in changes:new.writestr(name,old.read(name))
    for name in sorted(changes):new.writestr(name,changes[name])
with zipfile.ZipFile(target) as z,zipfile.ZipFile('base.jar') as old:
    assert z.testzip()==None and len(z.namelist())==len(set(z.namelist()))
    assert not set(old.namelist())-set(z.namelist())
    for path in z.namelist():
        assert not path.startswith(('dev/tr7zw','net/minecraft','lab/'))
        if path.endswith('.class'):assert z.read(path)[6:8]==b'\0\x34'
        if path not in changes:assert z.read(path)==old.read(path)
    print('JAR',len(z.namelist()),'entries',len(changes),'changes',hashlib.sha256(target.read_bytes()).hexdigest())
