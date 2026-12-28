set -eu
jar=release/theunseen-1.3.0-preview4-foundry1.jar
java -m jdk.compiler/com.sun.tools.javac.Main -cp "visual/api:$jar" -d qa Check.java Test.java Reload.java WorldTest.java
for c in Check com.theunseen.nightfall.weapon.Reload com.theunseen.hunt.WorldTest;do java -Xverify:all -ea -cp "qa:visual/api:$jar" "$c";done
(cd qa;java -Xverify:all -ea -cp ".:../visual/api:../$jar" Test)
java -m jdk.compiler/com.sun.tools.javac.Main -cp "visual/api:$jar" -d qa BattleTest.java
java -Xverify:all -ea -cp "qa:visual/api:$jar" BattleTest
java -m jdk.compiler/com.sun.tools.javac.Main -cp "qa:visual/api:$jar" -d qa KitTest.java
java -Xverify:all -ea -cp "qa:visual/api:$jar" KitTest
