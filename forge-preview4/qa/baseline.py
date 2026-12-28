"""Compare untouched preview4 sources and JARs. Usage: python qa/baseline.py <directory>."""
import sys,hashlib,json,zipfile,collections
from pathlib import Path
sources=Path(sys.argv[1])
name="theunseen-1.3.0-preview4"
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
src=sources/(name+'-project.zip')
jar=sources/(name+'.jar')
assert digest(src)=='a6dfd99ff2c184bfcf2d826cec18a818260acff55c373ed46921bc46e37d43ab'
assert digest(jar)=='287b70b28086265793816f074bb5f9cb38198bae58d86d6eb7e0479bd33aef32'
def fingerprints(z):return {p:hashlib.sha256(z.read(p)).hexdigest() for p in z.namelist() if not p.endswith('/')}
def label(p):return p.name+'  '+digest(p)
with zipfile.ZipFile(src) as z,zipfile.ZipFile(jar) as base:
    assert z.testzip() is None and base.testzip() is None
    print(label(src))
    j={n[len('src/main/java/'):-5] for n in z.namelist() if n.startswith('src/main/java/') and n.endswith('.java')}
    res={n[len('src/main/resources/'):]:z.read(n) for n in z.namelist() if n.startswith('src/main/resources/') and not n.endswith('/')}
    assert {n[:-6].split('$')[0] for n in base.namelist() if n.endswith('.class')}==j
    assert all(base.read(n)==raw for n,raw in res.items())
    print('PASS main compilation unit paths:',len(j),'matching resources:',len(res))
    bf=fingerprints(base)
    for suffix in ('','-echo1','-chorus1'):
        path=sources/(name+suffix+'.jar')
        if not path.is_file():continue
        print(label(path))
        with zipfile.ZipFile(path) as a:
            assert a.testzip() is None
            f=fingerprints(a)
            classes=[n for n in f if n.endswith('.class')]
            bc=collections.Counter(int.from_bytes(a.read(n)[6:8],'big') for n in classes)
            for n in f:
                if n.endswith('.json'):json.loads(a.read(n))
            print('  classes by major:',dict(bc),'JSON:',sum(n.endswith('.json') for n in f))
            common=set(bf)&set(f)
            print('  versus preview4 changed:',sum(bf[n]!=f[n] for n in common),'added:',len(f.keys()-bf.keys()),'removed:',len(bf.keys()-f.keys()))
            print('  Changed init or network registry:', [n for n in common if f[n]!=bf[n] and ('/init/' in n or n.endswith('ModNetworking.class'))])
            for n in ['ModConfig','HorrorWorldData','TwentyDayChronicleDirector','UnseenVoicechatPlugin','HorrorParkourManager','Day21EndlessDirector']:
                k=next(k for k in bf if k.endswith('/'+n+'.class'))
                print(' ',n,'same' if bf[k]==f[k] else 'different')
            for tag in ('outpost','armory','secret_lab','final_bunker'):
                k='data/theunseen/loot_tables/chests/nightfall_'+tag+'.json'
                def weights(z):
                    return {i['name']:i.get('weight',1) for i in json.loads(z.read(k))['pools'][0]['entries'] if 'name' in i}
                was,now=weights(base),weights(a)
                print(' ',tag,'changed weights:',{k:[w,now.get(k)] for k,w in was.items() if now.get(k)!=w},'new entries:',sorted(now.keys()-was.keys()))
