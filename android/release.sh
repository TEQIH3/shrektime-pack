#!/usr/bin/env bash
# Prépare une mise à jour automatique : release.sh <ShrekTime-Launcher-Android-X.apk>
# Écrit android.json à côté de l'APK. Publier les deux fichiers dans la version GitHub « android » (marquée « pre-release »,
# pour que le launcher PC ne la prenne pas pour la sienne) : les applis installées proposent alors la mise à jour.
# ANDROID_HOME doit pointer vers le SDK.
set -euo pipefail
APK="$1"; NAME="$(basename "$APK")"
AAPT="$(ls -d "$ANDROID_HOME"/build-tools/*/aapt2 | tail -1)"
INFO="$("$AAPT" dump badging "$APK" | grep "^package:")"
CODE="$(sed -E "s/.*versionCode='([0-9]+)'.*/\1/" <<<"$INFO")"; VERSION="$(sed -E "s/.*versionName='([^']+)'.*/\1/" <<<"$INFO")"
printf '{"versionCode":%s,"version":"%s","url":"https://github.com/TEQIH3/shrektime-pack/releases/download/android/%s","size":%s,"sha256":"%s"}\n' \
  "$CODE" "$VERSION" "$NAME" "$(stat -c%s "$APK")" "$(sha256sum "$APK" | cut -d' ' -f1)" | tee "$(dirname "$APK")/android.json"
