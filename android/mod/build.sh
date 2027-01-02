#!/bin/bash
# Compile le mod ShrekTime Mobile sans Gradle (Minecraft 26.x n'est plus obscurci).
# usage : build.sh <client.jar> <dossier des bibliothèques> <dossier des mods> <jar de sortie>
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
client=$1 libs=$2 mods=$3 out=$4
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp/nested" "$tmp/classes"
# les mods contiennent leurs API dans META-INF/jars
for m in "$mods"/fabric-api-*.jar "$mods"/modmenu-*.jar "$mods"/TouchController-*.jar "$mods"/fabric-language-kotlin-*.jar; do
  d="$tmp/nested/$(basename "$m" .jar)"; mkdir -p "$d"; unzip -qo "$m" 'META-INF/jars/*' -d "$d"
done
cp=$client:$(find "$libs" "$tmp/nested" -name '*.jar' | sort | tr '\n' ':')$(ls "$mods"/modmenu-*.jar):$(ls "$mods"/qcommand-*.jar)
"${JAVA25_HOME:+$JAVA25_HOME/bin/}javac" --release 25 -proc:none -nowarn -d "$tmp/classes" -cp "$cp" $(find "$here/src" -name '*.java')
cp -r "$here"/resources/. "$tmp/classes/"
rm -f "$out"
"${JAVA25_HOME:+$JAVA25_HOME/bin/}jar" --create --file "$out" --date 2027-01-01T00:00:00Z -C "$tmp/classes" .
