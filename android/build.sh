#!/usr/bin/env bash
# Construit le launcher Android ShrekTime : Amethyst (commit fixé) + nos modifications (shrektime.patch).
# Il faut : JDK 21, ANDROID_HOME (SDK 37, NDK 27.3.13750724), un accès à dl.google.com et jitpack.io.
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
./gradlew --no-daemon :app_pojavlauncher:assembleRelease
ls -l app_pojavlauncher/build/outputs/apk/release/*.apk
