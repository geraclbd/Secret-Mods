set -eu
node compose.cjs
ffmpeg -v error -y -framerate 20 -start_number 1 -i shots/s%04d.jpg -vf "gblur=sigma=0.56,hqdn3d=8:6:8:6,unsharp=5:5:0.4:5:5:0" -pix_fmt yuv420p -c:v libx264 -threads 6 -preset veryfast -crf 16 -movflags +faststart release/Nightfall-Foundry.mp4
ffprobe -v error -select_streams v -show_entries stream=codec_name,width,height,nb_frames,duration release/Nightfall-Foundry.mp4
