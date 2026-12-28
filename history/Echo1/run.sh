set -eu
mkdir -p release resources/assets/theunseen/textures/entity
java bake.java
cp other_you_echo.png resources/assets/theunseen/textures/entity/
bash compile.sh
bash asm.sh
python3 pack.py
CP=visual/api:release/theunseen-1.3.0-preview4-echo1.jar
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$CP" -d qa Export.java
java -Xverify:all -ea -cp "$CP:qa" Export
