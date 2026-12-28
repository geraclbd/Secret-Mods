set -eu
mkdir -p frames
blender -b --disable-autoexec release/OtherYou-Echo.blend -t 8 --python-exit-code 1 -P render.py >movie.log 2>&1 || { tail -12 movie.log;exit 1; }
bash encode.sh
