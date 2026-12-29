#!/bin/sh
# Usage: ./build.sh JDK21_BIN PAPER_SERVER_DIR
# PAPER_SERVER_DIR is a Paper 1.21.4 (build 232) folder that has been started once: it needs libraries/.
# On Linux and macOS run it with PATHSEP=: in front. The result is out/survival-fenix-1.0.0.jar.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out/classes
CP="$(find "$2/libraries" -name '*.jar' | tr '\n' "${PATHSEP:-;}")"
"$1/javac" -proc:none -encoding UTF-8 --release 21 -Xlint:all,-classfile,-path -cp "$CP" -d out/classes src/fenix/survival/*.java
cp resources/* out/classes/
"$1/jar" cf out/survival-fenix-1.0.0.jar -C out/classes . src
