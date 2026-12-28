set -eu
mkdir -p release
bash compile.sh
bash asm.sh
python3 pack.py
