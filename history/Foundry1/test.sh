set -eu
bash run.sh
bash regression.sh
bash export.sh

bash links.sh
python3 assets.py
