#!/bin/bash
set -eu
echo '9bb9d49fac855f05140080d169d56a1b8ef73a0c713435238ea9cc91046668f1  base.jar' | sha256sum -c -
cd deps
if [ ! -f jre8/lib/rt.jar ]; then
  : "${JAVA8_HOME:?Set JAVA8_HOME to your Java 8 home}"
  root=$(cd "$JAVA8_HOME" && pwd)
  if [ -f "$root/jre/lib/rt.jar" ]; then root="$root/jre"; fi
  test -f "$root/lib/rt.jar" && test -x "$root/bin/java" || { echo "Java 8 required"; exit 1; }
  ln -s "$root" jre8
fi
if [ ! -e forge-installer.jar ]; then
  curl -fSL --retry 3 https://maven.minecraftforge.net/net/minecraftforge/forge/1.16.5-36.2.39/forge-1.16.5-36.2.39-installer.jar -o forge-installer.jar
fi
echo 'bc23bd0e0c6f17a7dfdddbea65f008c8126ad8f9bb84b9a47069a2ba8d02fccd  forge-installer.jar' | sha256sum -c -
python3 ../fetch.py
