from pathlib import Path as P
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
import json, hashlib, csv, re
version="1.3.0-preview4-motion2-p0.2"
def sha(b):return hashlib.sha256(b).hexdigest()
def load(path):
    with ZipFile(path) as z:
        assert len(set(z.namelist()))==len(z.namelist()) and z.testzip() is None
        return {k:z.read(k) for k in z.namelist()}
def put(path, data):
    with ZipFile(path,'w') as z:
        for name,blob in data.items():
            zi=ZipInfo(name,(2026,12,27,0,0,0))
            zi.external_attr=(0o40755<<16|0x10) if name.endswith('/') else 0o100644<<16
            z.writestr(zi,blob,compress_type=ZIP_DEFLATED,compresslevel=9)
def encode(o):return (json.dumps(o,ensure_ascii=False,indent=2)+'\n').encode()
def build(jar,overlay,out):
    base=load(jar)
    new=dict(base)
    for f in sorted(overlay.rglob("*.class")):
        name=f.relative_to(overlay).as_posix()
        assert name.startswith("com/theunseen/")
        new[name]=f.read_bytes()
    for lang in ['ru_ru','en_us']:
        path='assets/theunseen/lang/'+lang+'.json'
        catalog=json.loads(new[path])
        catalog.update(json.loads(P('resources/'+lang+'.json').read_bytes()))
        new[path]=encode(catalog)
    for f in sorted(P('resources').glob('nightfall_mk*.json')):
        path='data/theunseen/recipes/'+f.name
        assert path not in base
        new[path]=f.read_bytes()
    for p in ['META-INF/MANIFEST.MF','META-INF/mods.toml']:
        new[p]=new[p].replace(b'1.3.0-preview4-motion2',version.encode())
        if p.endswith('MF'):new[p]=re.sub(rb'Implementation-Timestamp:[^\r\n]*\r?\n',b'',new[p])
        assert version.encode() in new[p]
    out.mkdir(exist_ok=True)
    target=out/('theunseen-'+version+'.jar')
    put(target,new)
    result=load(target)
    assert result==new and base.keys()<=result.keys()
    diff=[k for k in new if k not in base or new[k]!=base[k]]
    (out/'delta.txt').write_text(''.join(('A ' if k not in base else 'M ')+k+'\n' for k in sorted(diff)),encoding='utf8')
    print("Archive files",len(base),"->",len(result),"; changed",len(diff),"including",len(new)-len(base),"added")
    for p in diff:
        if p.endswith('.class') and '/client/' not in p:
            refs=lambda b:set(re.findall(rb'(?:net/minecraft|com/theunseen)/client/[A-Za-z0-9/$_]+',b))
            assert not refs(result[p])-refs(base.get(p,b'')),p
            if refs(result[p]):print('Existing client descriptor:',p,refs(result[p]))
    print("PASS changed common classes have no new client references")
    for key in ('/motion/','/client/nightfall/','/client/model/','/client/renderer/','/client/hunt/','/nightfall/','/hunt/','/stability/','/mixin/','/network/','/init/','/textures/','/sounds/','/loot_tables/'):
        unchanged=[k for k in base if key in k and not k.endswith('/')]
        assert unchanged and all(base[k]==result[k] for k in unchanged),key
        print("PASS preserved",key,len(unchanged))
    assert b'8-motion' in result['com/theunseen/network/ModNetworking.class']
    assert b'enableVoicechatIntegrationV2' in result['com/theunseen/config/ModConfig.class']
    assert result['theunseen.mixins.json']==base['theunseen.mixins.json']
    assert b'de/maxhenkel/' not in result['com/theunseen/compat/voicechat/VoicechatCompat.class']
    texts={k:json.loads(v) for k,v in result.items() if k.endswith(('.json','.mcmeta'))}
    languages=[texts['assets/theunseen/lang/'+l+'.json'] for l in ['ru_ru','en_us']]
    assert languages[0].keys()==languages[1].keys()
    print("PASS protocol 8-motion, JSON + mcmeta",len(texts),"RU=EN",len(languages[0]))
    items={x['id'] for x in csv.DictReader(P('qa/registry.csv').open()) if x['class']=='ModItems'}
    armor={f'theunseen:nightfall_mk{tier}_{item}' for tier in range(1,5) for item in ('helmet','chestplate','leggings','boots')}
    loot={e.get('name') for k,v in texts.items() if '/loot_tables/chests/nightfall_' in k for pool in v['pools'] for e in pool['entries'] if e.get('weight',1)>0}
    assert armor<=items and armor<=loot
    valid={'theunseen:shadow_remnant','minecraft:diamond','minecraft:netherite_ingot'}|{'minecraft:iron_'+x for x in ['helmet','boots','leggings']}
    for f in sorted(P('resources').glob('nightfall_mk*.json')):
        d=texts['data/theunseen/recipes/'+f.name]
        assert d['type']=='minecraft:smithing' and d['base']['item'] in valid and d['addition']['item'] in valid and d['result']['item'] in armor
        valid.add(d['result']['item'])
    assert len(armor&valid)==8 and 'theunseen:shadow_remnant' in items
    print("PASS 16/16 armor IDs in existing loot, 8 connected smithing recipes")
    return target
def modpack(pack,target,out):
    assert sha(pack.read_bytes())=='e12539e31eb3cee814f0357a6573383717173b099f6718bed059b7b8198dfa83'
    p=load(pack)
    assert sha(p['overrides/mods/theunseen-1.3.0-preview4-motion2.jar'])=='521cf95ecd4d11029fefe69417d74df3a65929efc89f1b4bc25da37d697bebea'
    idx=json.loads(p['modrinth.index.json'])
    idx.update(versionId=version,name='The Unseen | Motion 2 / P0.2')
    name=out/'TheUnseen-Motion2-P0.2.mrpack'
    content={'modrinth.index.json':encode(idx),'overrides/mods/'+target.name:target.read_bytes()}
    put(name,content)
    assert load(name)==content and idx['dependencies']==dict(minecraft='1.16.5',forge='36.2.39')
    print("PASS MRPACK, exact JAR, Forge 36.2.39, both client-only dependencies unchanged")
    return name
