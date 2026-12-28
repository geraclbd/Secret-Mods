set -eu
mkdir -p visual/api build qa
(cd visual;python3 geometry.py;java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -cp ../base.jar -d api $(find test-api -name '*.java'))
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -cp visual/api:base.jar -d build src/*.java
