#!/bin/sh
# Builds ps.dex (root CLI, run with app_process). Usage on unit: CLASSPATH=/data/local/tmp/ps.dex app_process / Ps get|on|off [iface]
set -e
cd "$(dirname "$0")"
BT=~/Library/Android/sdk/build-tools/36.0.0
JAR=~/Library/Android/sdk/platforms/android-34/android.jar
rm -rf out && mkdir -p out/classes
javac -nowarn --release 8 -cp $JAR -d out/classes src/*.java  # ponytail: fails the build on errors (it used to hide them and ship a stale dex)
$BT/d8 --min-api 26 --lib $JAR --output out out/classes/*.class
cp out/classes.dex ps.dex
echo built ps.dex
