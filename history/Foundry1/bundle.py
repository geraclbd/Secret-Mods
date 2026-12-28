from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
f=Path('release/Foundry1-Patch.zip')
spec='base.jar README-RU.md DEVLOG.md results.log viewtest.log gen.log changes.txt src/*.java *.java models.cjs compose.cjs viewtest.cjs viewer.template run.sh test.sh export.sh regression.sh compile.sh asm.sh links.sh recheck.sh studio.sh film.sh encode.sh pack.py data.py studio.py film.py stubs.py visual/geometry.py viewer.py assets.py bundle.py'
with ZipFile(f,'w',compression=ZIP_DEFLATED) as z:
 for s in spec.split():
  matches=sorted(Path('.').glob(s))
  assert matches,s
  for p in matches:z.write(p)
with ZipFile(f) as z:
 assert not z.testzip()
 print(len(z.namelist()),'files')
