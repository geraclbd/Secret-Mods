set -eu
bash test.sh >results.log 2>&1 || { tail -12 results.log; exit 1; }
python3 data.py
python3 viewer.py
node viewtest.cjs >viewtest.log 2>&1 || { tail -5 viewtest.log;exit 1; }
