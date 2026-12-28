import os,bpy as b,math
from pathlib import Path
s=b.context.scene;root=Path(__file__).resolve().parent
s.render.film_transparent=True
s.render.resolution_x=2160;s.render.resolution_y=1188;s.camera.data.ortho_scale=24
s.render.use_persistent_data=True;s.cycles.samples=3
s.render.image_settings.file_format='PNG';s.render.image_settings.color_mode='RGBA';s.render.image_settings.compression=8
s.render.filepath=str(root/'frames')+'/f'
for obj in s.objects:
 if obj.type=='ARMATURE':
  for f,a in [(1,-.38),(39,.11),(58,.38),(78,.58),(90,.22),(105,-.32),(112,-.38)]:
   obj.rotation_euler.z=a;obj.keyframe_insert(data_path='rotation_euler',frame=f)
b.ops.render.render(animation=True)
