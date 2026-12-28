from pathlib import Path
import hashlib,zipfile
base=Path('base.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='f0cc6e8374120c63967ce263c78e96a207170f1de00e94432062f2668c827f10'
dest=Path('release/theunseen-1.3.0-preview4-foundry1.jar')
changes={p.relative_to(folder).as_posix():p.read_bytes() for folder in ('build','resources') for p in Path(folder).rglob('*') if p.is_file()}
assert all(k.startswith(('assets/theunseen/','com/theunseen/')) for k in changes)
with zipfile.ZipFile(base) as old,zipfile.ZipFile(dest,'w') as new:
 for n in ('META-INF/MANIFEST.MF','META-INF/mods.toml'):
  changes[n]=old.read(n).replace(b'1.3.0-preview4-chorus1',b'1.3.0-preview4-foundry1')
 for info in old.infolist():
  if info.filename not in changes:new.writestr(info,old.read(info.filename))
 for n,v in sorted(changes.items()):new.writestr(zipfile.ZipInfo(n,date_time=(2026,12,26,14,0,0)),v,compress_type=zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(dest) as z,zipfile.ZipFile(base) as old:
 assert not z.testzip() and len(z.namelist())==len(set(z.namelist()))
 assert set(old.namelist()).issubset(z.namelist())
 assert all(z.read(n)==old.read(n) for n in old.namelist() if n not in changes)
 assert not any(n.startswith('net/') for n in z.namelist())
 print(hashlib.sha256(dest.read_bytes()).hexdigest(),len(changes),'files patched or added')
 Path('changes.txt').write_text('\n'.join(sorted(changes)))
