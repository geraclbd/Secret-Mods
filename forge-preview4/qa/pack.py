"""Build just the optional armor data pack. The target must be a new file."""
import json,sys,zipfile
from pathlib import Path
res=Path(__file__).resolve().parents[1]/'src/main/resources'
tables=res/'data/theunseen/loot_tables/chests'
items=sorted((res/'data/theunseen/recipes').glob('nightfall_mk*.json'))
assert len(items)==8
items += [tables/('nightfall_'+name+'.json') for name in ('outpost','armory','secret_lab')]
entries={p.relative_to(res).as_posix():p.read_bytes() for p in items}
entries['pack.mcmeta']=json.dumps({'pack':{'pack_format':6,'description':'The Unseen preview4 | P0.1 | Nightfall armor only'}}).encode()
target=Path(sys.argv[1])
with zipfile.ZipFile(target,'x') as z:
    for name in sorted(entries):
        i=zipfile.ZipInfo(name,(2026,12,27,0,0,0))
        i.external_attr=0o100644<<16
        z.writestr(i,entries[name],compress_type=zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(target) as z:
    assert z.testzip() is None and len(z.namelist())==12 and set(z.namelist())==set(entries)
    for k,v in entries.items():assert json.loads(z.read(k))==json.loads(v)
    print('PASS 12 entries, pack.mcmeta, 3 loot tables, 8 smithing recipes, CRC and content')
