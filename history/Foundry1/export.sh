set -eu
cp=visual/api:release/theunseen-1.3.0-preview4-foundry1.jar
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$cp" -d qa Export.java Show.java
for name in Export Show;do java -Xverify:all -ea -cp "$cp:qa" $name;done
