"""Read-only source/resource checks. Python 3.9+. Pass a project root to compare another revision."""
from pathlib import Path
import hashlib,json,re,sys,csv,io
here=Path(__file__).resolve().parent
project=Path(sys.argv[1]) if len(sys.argv)>1 else here.parent
src=project/'src/main/java/com/theunseen'
res=project/'src/main/resources'
def source(p):return (src/(p+'.java')).read_text(encoding='utf8')
def read(p):return json.loads(p.read_text(encoding='utf8'))
errors=[]
def check(key, expr):
    print(('PASS' if expr else 'FAIL'),key)
    if not expr: errors.append(key)
data=source('data/HorrorWorldData')
events=source('horror/HorrorEventHandler')
park=source('horror/HorrorParkourManager')
secret=source('horror/Day21EndlessDirector')
voice=source('compat/voicechat/UnseenVoicechatPlugin')
cfg=source('config/ModConfig')
chron=source('horror/TwentyDayChronicleDirector')
view=source('client/ClientHorrorEvents')
if (src/'client/FarmIllusion.java').exists():view+=source('client/FarmIllusion')
cmd=source('command/UnseenCommand')
check('P0-00 metadata','The Unseen 1.1.0' not in (res/'META-INF/mods.toml').read_text('utf8'))
check('P0-01 independent clock','"CampaignTicks"' in data and 'data.advanceProgressionTime(overworld.getDayTime()' not in events)
check('P0-01 no direct daylight fallback',all('ModConfig.getEffectiveDay(' not in p.read_text('utf8') for p in src.rglob('*.java') if p.name!='HorrorEventHandler.java') and events.count('ModConfig.getEffectiveDay(')==1)
check('P0-01 pause at server tick','campaignRunning = ModGameRules.isCountdownEnabled(overworld)' in events)
check('P0-02 no animal search or removal in server director','vanishNearbyWildAnimals' not in chron and 'AnimalEntity' not in chron)
check('P0-02 bounded client effect and unload checks','AUX_FARM_ILLUSION' in chron and 'RenderLivingEvent.Pre' in view and 'world.getEntity(a.getId()) != a' in view and 'world != illusionWorld' in view and 'Math.min(100, ticks)' in view)
check('P0-03 no restart of active arena','data.canStartFinalParkour()' in park.split('void startParkour(')[1].split('buildParkourArena(')[0])
check('P0-03 only registered boss can trigger victory','claimParkourVictory(' in park and 'claimSecretVictory(' in secret)
check('P0-03 no secondary boss drop on a repeated callback','!deathRewardsHandled' in source('entity/HorrorGodEntity') and 'deathRewardsHandled = true;' in source('entity/HorrorGodEntity'))
check('P0-03 command gate before mutation','desiredDay >= 20 && data.isParkourActive()' in cmd and cmd.index('desiredDay >= 20 && data.isParkourActive()')<cmd.index('overworld.setDayTime(targetDayTime)'))
check('P0-03 keep offline returns','data.clearReturnPositions()' not in park and 'this.returnPositions.clear()' not in data.split('void resetForNewGamePlus()')[1].split('void load(')[0])
check('P0-03 no cleanup in overworld','(realm != null) ? realm : overworld' not in park and 'NIGHTMARE_REALM.equals(overworld.dimension())' in park)
check('P0-05 fresh config + fallback + GUI reset','.define("enableVoicechatIntegrationV2", false)' in cfg and 'COMMON_SPEC.isLoaded() && ENABLE_VOICECHAT_INTEGRATION.get()' in cfg and 'this.enableVoicechat = false;' in source('client/gui/UnseenConfigScreen'))
check('P0-05 gate before packet and after queue',0<=voice.find('VoiceConsent.current(')<voice.find('event.getPacket()')<voice.find('VoiceConsent.matches('))
checks=list(res.rglob('*.json'))
for p in checks:read(p)
print('Parsed JSON sources:',len(checks))
languages=[read(res/('assets/theunseen/lang/'+lang+'.json')) for lang in ('ru_ru','en_us')]
check('P0-00 ru/en keys '+str(len(languages[0])),languages[0].keys()==languages[1].keys())
keys=set(re.findall(r'"(command.theunseen.(?:voice|campaign)\.[a-z_]+)"',cmd))
check('P0-05 command translations',len(keys)==7 and keys.issubset(languages[0]))
tables={p.stem:read(p) for p in (res/'data/theunseen/loot_tables/chests').glob('nightfall*.json')}
recipes={p.stem:read(p) for p in (res/'data/theunseen/recipes').glob('*.json')}
missing={1:['leggings','boots'],2:['helmet','boots'],3:['leggings','boots']}
chests=['outpost','armory','secret_lab','final_bunker']
paths={}
for tier in range(1,5):
    for slot in ('helmet','chestplate','leggings','boots'):
        name='nightfall_mk%d_%s'%(tier,slot)
        key='theunseen:'+name
        assert '"'+name+'"' in source('init/ModItems') and 'item.theunseen.'+name in languages[0] and (res/('assets/theunseen/models/item/'+name+'.json')).exists(),name
        paths[name]=[t for t,table in tables.items() if any(e.get('name')==key and e.get('weight',1)>0 for pool in table['pools'] for e in pool['entries'])]
        assert not paths[name] or 'nightfall_'+chests[tier-1] in paths[name],name
check('P0-04 direct chest paths %s/16'%sum(bool(x) for x in paths.values()),all(paths.values()))
print('Missing:',[k for k,v in paths.items() if not v])
for i,slots in missing.items():
    table=tables['nightfall_'+chests[i-1]]
    names={'theunseen:nightfall_mk%d_%s'%(i,s) for s in slots}
    pool=table['pools'][-1]
    counts=[e.get('name','empty') for e in pool['entries'] for _ in range(e.get('weight',1))]
    check('P0-04 independent pool MK-'+str(i)+' (10 equiprobable weight slots)',len(table['pools'])==2 and pool['rolls']==1 and len(counts)==10 and counts.count('empty')==8 and set(counts)==names|{'empty'})
    for n in sorted(names):
        r=recipes.get(n.split(':')[-1],{})
        expected='theunseen:nightfall_mk%d_'%(i-1)+n.split('_')[-1] if i>1 else 'minecraft:iron_'+n.split('_')[-1]
        check('P0-04 upgrade '+n,r.get('result',{}).get('item')==n and r.get('type')=='minecraft:smithing' and r.get('base',{}).get('item')==expected)
for k,t in read(here/'baseline-pools.json').items():
    candidate=dict(tables[k])
    candidate['pools']=candidate['pools'][:len(t['pools'])]
    check('P0-04 original pools '+k,t==candidate)
available={'minecraft:iron_'+x for x in ('helmet','leggings','boots')} | {'theunseen:shadow_remnant','minecraft:diamond','minecraft:netherite_ingot'}
for _ in range(3):
    for rec in recipes.values():
        if rec.get('type')=='minecraft:smithing' and rec['base']['item'] in available and rec['addition']['item'] in available:
            available.add(rec['result']['item'])
check('P0-04 six reachable by smithing from iron and materials',all('theunseen:nightfall_mk%d_%s'%(i,slot) in available for i in missing for slot in missing[i]))
check('P0-04 remnant source without chests',any('theunseen:shadow_remnant' in p.read_text('utf8') for p in (res/'data/theunseen/loot_tables/entities').glob('*.json')))
common=[p for pkg in ['entity','horror','data','command','init','item','block'] for p in (src/pkg).rglob('*.java')]
print('Existing ITooltipFlag imports:',sum('import net.minecraft.client.util.ITooltipFlag;' in p.read_text('utf8') for p in common))
check('P0-00 no direct renderer imports in common packages',not any(re.search(r'^import (?:net\.minecraft\.client|com\.theunseen\.client)\.(?!util\.ITooltipFlag;)',p.read_text('utf8'),re.M) for p in common))
def ids():
    for p in sorted((src/'init').glob('Mod*.java')):
        for field,name in re.findall(r'\b(\w+)\s*=\s*(?:\w+\.)?register(?:Sound)?\(\s*"([^"]+)"',p.read_text(encoding='utf8')):
            yield [p.stem,field,('' if p.stem=='ModGameRules' else 'theunseen:')+name]
with (here/'registry.csv').open(encoding='utf8') as f:
    registry=list(csv.reader(f))[1:]
check('P0-00 stable init registry and game rules '+str(len(registry)),list(ids())==registry)
check('P0-00 network 7 retained','PROTOCOL_VERSION = "7"' in source('network/ModNetworking'))
sounds=read(res/'assets/theunseen/sounds.json')
check('P0-00 registered sounds listed',set(row[2].split(':')[-1] for row in registry if row[0]=='ModSounds')==sounds.keys())
audio=[v if isinstance(v,str) else v['name'] for sound in sounds.values() for v in sound['sounds']]
check('P0-00 referenced local OGG files present',all((res/('assets/theunseen/sounds/'+path.split(':',1)[1]+'.ogg')).exists() for path in audio if path.startswith('theunseen:')))
gen=''.join(p.read_text(encoding='utf8') for p in (src/'worldgen/nightfall').glob('*.java'))
for chest in chests:
    check('P0-04 worldgen link '+chest,any('placeLootChest' in line and '"nightfall_'+chest+'"' in line for line in gen.splitlines()))
check('P0-00 no conflict markers',all('<<<<<<<' not in p.read_text('utf8') for p in src.rglob('*.java')))
print('Static failures:',len(errors))
sys.exit(bool(errors))

