set -eu
mkdir -p frames
blender -b --disable-autoexec release/Nightfall-Foundry.blend -t 8 --python-exit-code 1 -P film.py >film.log 2>&1 || { tail -12 film.log;exit 1; }
