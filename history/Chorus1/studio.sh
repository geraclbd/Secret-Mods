set -eu
blender -b --factory-startup --disable-autoexec -t 7 --python-exit-code 1 -P studio.py >studio.log 2>&1 || { tail -12 studio.log;exit 1; }
