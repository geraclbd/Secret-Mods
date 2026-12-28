set -eu
mkdir -p release
node models.cjs >gen.log
bash compile.sh
bash asm.sh
python3 pack.py
