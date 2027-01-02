#!/usr/bin/env bash
# Construit le launcher Android ShrekTime : Amethyst (commit fixé) + nos modifications (shrektime.patch).
# Il faut : JDK 21, JDK 25 (JAVA25_HOME, pour le mod ShrekTime Mobile), ANDROID_HOME (SDK 37, NDK 27.3.13750724), un accès à dl.google.com et jitpack.io.
# Signature : SHREK_KEYSTORE (chemin du .jks, alias « shrektime ») et SHREK_KEYSTORE_PASSWORD ; sinon clé de test.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
WORK="${1:-$HERE/build}"
COMMIT=b0c24f8b7646aeda6dba23bdbb1c71d778ef904f
if [ ! -d "$WORK/.git" ]; then
  git init -q "$WORK"
  git -C "$WORK" remote add origin https://github.com/AngelAuraMC/Amethyst-Android.git
  git -C "$WORK" fetch -q --depth 1 origin "$COMMIT"
  git -C "$WORK" checkout -q FETCH_HEAD
  git -C "$WORK" submodule update -q --init --depth 1 MioLibPatcher androidnsbypass
  git -C "$WORK" apply --binary "$HERE/shrektime.patch"
fi
cd "$WORK"
bash scripts/languagelist_updater.sh
# Écrans du launcher PC, repris de son installeur (il faut 7z et python3)
PC_VERSION=1.2.2
PC_SETUP="${SHREK_PC_LAUNCHER:-}"
if [ -z "$PC_SETUP" ]; then
  PC_SETUP="$WORK/launcher-pc-$PC_VERSION.exe"
  [ -f "$PC_SETUP" ] || curl -fL --retry 3 -o "$PC_SETUP" "https://github.com/TEQIH3/shrektime-pack/releases/download/v$PC_VERSION/ShrekTime-Launcher-Setup-$PC_VERSION.exe"
fi
python3 "$HERE/ui/prepare_ui.py" "$PC_SETUP" app_pojavlauncher/src/main/assets/shrekui
# Commandes façon Bedrock : TouchController, BedrockIfy et notre mod, livrés dans l'appli
ASSETS=app_pojavlauncher/src/main/assets/bedrock
python3 "$HERE/mod/fetch_deps.py" "$WORK/mod-deps"
mkdir -p "$ASSETS"
cp "$WORK"/mod-deps/bedrock/*.jar "$ASSETS/"
bash "$HERE/mod/build.sh" "$WORK/mod-deps/client.jar" "$WORK/mod-deps/libs" "$WORK/mod-deps/mods" "$PWD/$ASSETS/shrektime-mobile.jar"
./gradlew --no-daemon :app_pojavlauncher:assembleRelease
ls -l app_pojavlauncher/build/outputs/apk/release/*.apk
