#!/bin/bash
set -eu
d=${1:-../deps}
d=$(cd "$d";pwd)
cp=$(sed "s@libraries/@$d/libraries/@g" "$d/cp.txt")
mkdir -p build
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -bootclasspath "$d/jre8/lib/rt.jar" -proc:none -cp "base.jar:$cp:$(echo "$d"/mods/*.jar | tr " " ":")" -d build src/*.java
java --add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED --add-exports java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED --add-exports java.base/jdk.internal.org.objectweb.asm.tree.analysis=ALL-UNNAMED Patch.java
