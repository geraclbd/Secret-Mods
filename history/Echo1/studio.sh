set -eu
blender -b --factory-startup --disable-autoexec -t 8 --python-exit-code 1 -P scene.py >build.log 2>&1 || { tail -16 build.log; exit 1; }
