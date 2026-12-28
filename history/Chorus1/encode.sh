set -eo pipefail
node compose.cjs | ffmpeg -y -v error -f rawvideo -pix_fmt rgba -s 1152x648 -r 20 -i pipe:0 -vf "gblur=sigma=0.68,hqdn3d=9:7:8:6,unsharp=5:5:0.45:5:5:0" -an -c:v libx264 -threads 5 -crf 16 -preset veryfast -pix_fmt yuv420p -movflags +faststart release/Chorus-Bestiary.mp4
ffprobe -v error -show_entries stream=codec_name,width,height,nb_frames,duration -of default=nw=1 release/Chorus-Bestiary.mp4
