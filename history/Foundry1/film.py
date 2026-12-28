import os,bpy as b
from pathlib import Path
s=b.context.scene;root=Path(__file__).resolve().parent
assert len([i for i in b.data.images if i.packed_file])==24
s.render.film_transparent=True
s.render.use_persistent_data=True;s.cycles.samples=3
s.render.image_settings.file_format='PNG';s.render.image_settings.color_mode='RGBA';s.render.image_settings.compression=8
s.render.filepath=str(root/'frames')+'/f'
b.ops.render.render(animation=True)
