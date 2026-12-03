#!/bin/bash
set -e
cd "$(dirname "$0")"
TOOLS="$HOME/workspace/tools"
export JAVA_HOME="$TOOLS/jdk17"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$TOOLS/android-sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"


# Restore binary image assets from base64 text (keeps the repo text-friendly)
python3 - <<'PYEOF2'
import base64, os
for dirpath, _, files in os.walk('.'):
    for f in files:
        if f.endswith('.png.b64'):
            src = os.path.join(dirpath, f)
            dst = src[:-4]
            if not os.path.exists(dst):
                with open(src) as fh:
                    data = base64.b64decode(fh.read())
                with open(dst, 'wb') as fh:
                    fh.write(data)
PYEOF2

rm -rf build
mkdir -p build/classes build/dex build/res-compiled build/gen

echo "[1/6] Compiling resources..."
"$BT/aapt2" compile --dir res -o build/res-compiled

echo "[2/6] Linking resources..."
"$BT/aapt2" link -o build/unsigned.apk \
  --java build/gen \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --version-code 4 \
  --version-name 3.1 \
  build/res-compiled/*.flat

echo "[3/6] Compiling Java..."
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d build/classes \
  $(find src build/gen -name "*.java")

echo "[4/6] Dexing..."
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output build/dex \
  $(find build/classes -name '*.class')

echo "[5/6] Packaging + aligning..."
python3 - <<'PYEOF'
import zipfile, shutil
shutil.copy('build/unsigned.apk', 'build/with-dex.apk')
with zipfile.ZipFile('build/with-dex.apk', 'a', zipfile.ZIP_DEFLATED) as z:
    z.write('build/dex/classes.dex', 'classes.dex')
PYEOF
"$BT/zipalign" -f 4 build/with-dex.apk build/aligned.apk

echo "[6/6] Signing..."
if [ ! -f xtreme-debug.keystore ]; then
  keytool -genkeypair -keystore xtreme-debug.keystore -alias xtreme \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass android -keypass android \
    -dname "CN=X-TREME CORPORATION, O=X-TREME, C=BD" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks xtreme-debug.keystore \
  --ks-pass pass:android --key-pass pass:android \
  --out X-TREME-FORECAST.apk build/aligned.apk

"$BT/apksigner" verify --verbose X-TREME-FORECAST.apk | head -4
"$BT/aapt2" dump badging X-TREME-FORECAST.apk | head -6
ls -lh X-TREME-FORECAST.apk
echo "BUILD OK"
