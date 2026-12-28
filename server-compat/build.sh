#!/usr/bin/env bash
# Build against an installed 26.3 server without modifying its libraries or mods.
set -euo pipefail
src=$(cd "$(dirname "$0")" && pwd)
server=$(realpath "${1:?Usage: bash build.sh SERVER C2ME_JAR UNBOUND_JAR}")
c2me=$(realpath "${2:?C2ME jar}")
unbound=$(realpath "${3:?Unbound jar}")
build="$src/build"
mkdir -p "$build"
tmp=$(mktemp -d "$build/work.XXXXXXXX")
trap 'rm -rf -- "$tmp"' EXIT
mkdir "$tmp/classes"
unzip -p "$c2me" '*rewrites-chunk-system*.jar' > "$tmp/rs.jar"
unzip -p "$c2me" '*rxjava-*.jar' > "$tmp/rx.jar"
unzip -p "$c2me" '*reactive-streams-*.jar' > "$tmp/streams.jar"
unzip -p "$unbound" '*unbound_pack.jar' > "$tmp/unbound.jar"
cd "$server"
v=26.3.0.119
nf="libraries/net/neoforged/neoforge/$v"
cp=$(awk '/^-classpath$/{getline;print;exit}' "$nf/unix_args.txt")
test -n "$cp"
cp="$cp:$nf/neoforge-$v-universal.jar:libraries/net/neoforged/minecraft-server-patched/$v/minecraft-server-patched-$v.jar:$tmp/*"
javac --release 25 -encoding UTF-8 -proc:none -cp "$cp" -d "$tmp/classes" "$src"/src/*.java "$src"/src/*/*.java
jar cf "$tmp/solarbridge.jar" -C "$tmp/classes" . -C "$src/resources" .
mv "$tmp/solarbridge.jar" "$build/solarbridge-26.3-0.1.0.jar"
sha256sum "$build/solarbridge-26.3-0.1.0.jar"
