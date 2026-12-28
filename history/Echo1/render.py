from pathlib import Path
import bpy as b
s=b.context.scene
assert len(b.data.objects['Other You   /   Controls'].pose.bones)==42
assert len([i for i in b.data.images if i.packed_file])==2
s.render.resolution_percentage=85
s.cycles.samples=4
s.render.image_settings.file_format='PNG';s.render.image_settings.color_mode='RGB'
s.render.image_settings.compression=8
s.render.filepath=str(Path(__file__).resolve().parent/'frames')+'/f'
b.ops.render.render(animation=True)
