#!/bin/bash
set -eu
cd "$(dirname "$0")"
bash prepare.sh
bash compile.sh deps
python3 build.py
bash test.sh deps
python3 pack.py deps release
