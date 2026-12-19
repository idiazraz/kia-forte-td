#!/bin/sh
# Builds forte-home.apk with plain SDK tools (no Gradle).
set -e
cd "$(dirname "$0")"
BT=~/Library/Android/sdk/build-tools/36.0.0
JAR=~/Library/Android/sdk/platforms/android-34/android.jar
# MOCK=1 ./build.sh adds the emulator TWUtil stand-in and writes forte-home-mock.apk (never install that on the car).
SRC="src ../forte-audio/src"; APK=forte-home.apk
[ -n "$MOCK" ] && SRC="$SRC ../mock" && APK=forte-home-mock.apk
rm -rf out && mkdir -p out/classes
$BT/aapt2 compile --dir res -o out/res.zip
$BT/aapt2 link -I $JAR --manifest AndroidManifest.xml -A assets -o out/base.apk out/res.zip
javac -nowarn --release 8 -cp $JAR -d out/classes $(find $SRC -name '*.java')  # ponytail: no pipe, so a compile error stops the build
$BT/d8 --min-api 26 --lib $JAR --output out $(find out/classes -name '*.class')
(cd out && cp base.apk unsigned.apk && zip -q unsigned.apk classes.dex)
$BT/zipalign -f 4 out/unsigned.apk out/aligned.apk
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=forte-home" >/dev/null 2>&1
$BT/apksigner sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out $APK out/aligned.apk
echo built $APK
