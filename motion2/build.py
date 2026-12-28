"""JDK 21, Python 3.10+, no network. Use only a hash-pinned Motion2 distribution."""
from pathlib import Path as P
import subprocess as sp, shutil, sys, os, json, zipfile, hashlib
from qa import fixtures
folder=P(__file__).resolve().parent
os.chdir(folder)

pack=P("Motion2.mrpack")
def sha(b):return hashlib.sha256(b).hexdigest()
if sha(pack.read_bytes())!="e12539e31eb3cee814f0357a6573383717173b099f6718bed059b7b8198dfa83":raise SystemExit("Need original Motion2.mrpack")
work=P("build")
if sys.flags.optimize:raise SystemExit("Run with assertions")
if work.exists():
    if not (work/'.p02-temp').is_file():raise SystemExit("Move the existing build directory first.")
    shutil.rmtree(work)
work.mkdir()
(work/'.p02-temp').touch()
jar=work/"motion2.jar"
with zipfile.ZipFile(pack) as z:
    jar.write_bytes(z.read("overrides/mods/theunseen-1.3.0-preview4-motion2.jar"))
if sha(jar.read_bytes())!="521cf95ecd4d11029fefe69417d74df3a65929efc89f1b4bc25da37d697bebea":raise SystemExit("Incorrect input, need Motion2")
print("Input JAR",sha(jar.read_bytes()),flush=True)
stubs=work/'fixture-src'
fixtures.create(stubs)
asm=["--add-exports=java.base/jdk.internal.org.objectweb.asm"+s+"=ALL-UNNAMED" for s in ["",".commons",".tree",".tree.analysis"]]
compiler=['java','-m','jdk.compiler/com.sun.tools.javac.Main','-proc:none','-encoding','UTF-8','-source','8','-target','8','-Xlint:-options','-g:source,lines']
def execj(*args):sp.run(['java',*map(str,args)],check=True)
def compile(out,sources,cp=None):
    out.mkdir(exist_ok=True)
    sp.run(compiler+['-d',str(out)]+(['-cp',str(cp)] if cp else [])+sorted(map(str,sources)),check=True)
    if out==api:shutil.copytree(api,work/'named')
    execj(*asm,'qa/Srg.java',out)
def run(main,*cp):execj('-Xverify:all','-ea','-cp',os.pathsep.join(map(str,cp)),main)
api=work/'api'
compile(api,stubs.rglob('*.java'),jar)
before=work/'before'
compile(before,[P('test/FakeMic.java'),P('test/Probe.java')],os.pathsep.join(map(str,(work/'named',jar))))
run('Probe',before,api,jar)
if '--probe' in sys.argv:sys.exit(0)
overlay=work/'overlay'
compile(overlay,P("src").glob("*.java"),os.pathsep.join(map(str,(work/'named',jar))))
tests=work/'tests'
compile(tests,[p for p in P("test").glob("*.java") if p.stem!='Probe'],os.pathsep.join(map(str,(work/'named',overlay,jar))))
def check(target):
    for name in ['CampaignCheck','com.theunseen.p0.HooksCheck','VoiceCheck','com.theunseen.client.FarmCheck']:
        run(name,tests,api,target)
    shutil.move(api/'de',work/'de')
    try: run('NoVoice',tests,api,target)
    finally:shutil.move(work/'de',api/'de')
check(overlay)
execj(*asm,'qa/Patch.java',jar,overlay)
from qa import release
out=work/'release'
target=release.build(jar,overlay,out)
execj(*asm,'qa/Verify.java',jar,target,out/'external.txt')
print("Retest packaged classes",flush=True)
check(target)
run('com.theunseen.client.nightfall.anim.BodyTest',tests,api,target)
bundle=release.modpack(pack,target,out)
for f in [target,bundle]: print(sha(f.read_bytes()),f.name)
