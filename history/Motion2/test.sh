#!/bin/bash
set -eu
d=${1:-../deps}
d=$(cd "$d";pwd)
cp=$(sed "s@libraries/@$d/libraries/@g" "$d/cp.txt")
CP="theunseen-1.3.0-preview4-motion2.jar:$cp:$(echo "$d"/mods/*.jar | tr " " ":")"
mkdir -p tests
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -bootclasspath "$d/jre8/lib/rt.jar" -proc:none -cp "$CP" -d tests BodyTest.java
"$d/jre8/bin/java" -ea -Xverify:all -cp "tests:$CP" com.theunseen.client.nightfall.anim.BodyTest
