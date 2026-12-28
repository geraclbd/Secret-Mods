import json,base64
from pathlib import Path
d=json.load(open('studio.json'))
for k,f in d['textures'].items():
 d['textures'][k]='data:image/png;base64,'+base64.b64encode((Path('resources/assets/theunseen')/f).read_bytes()).decode()
Path('release/Nightfall-Foundry.html').write_text(Path('viewer.template').read_text().replace('__KIT__',json.dumps(d,ensure_ascii=False,separators=(',',':'))))
