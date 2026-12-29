#!/usr/bin/env bash
# Поднимает Paper с собранным Geyser и заходит тестовым клиентом. $1 - путь к Geyser-Spigot.jar
set -uo pipefail
JAR=$(realpath "$1"); HERE=$(dirname "$(realpath "$0")"); RUN=/tmp/server; OUT=/tmp/join/${CASE:-base}
mkdir -p $RUN/plugins $OUT; cp "$JAR" $RUN/plugins/; cd $RUN

MC=26.3
URL=$(curl -fsS -A rupgeyser-ci "https://fill.papermc.io/v3/projects/paper/versions/$MC/builds/latest" | jq -r '.downloads["server:default"].url')
curl -fsSL -A rupgeyser-ci -o paper.jar "$URL"
echo eula=true > eula.txt
printf 'online-mode=false\nwhite-list=false\nenforce-whitelist=false\nlevel-type=minecraft\\:flat\nspawn-protection=0\nenforce-secure-profile=false\n' > server.properties

start() {
  rm -f in; mkfifo in
  java -Xmx2G -DGeyser.RakSendCookie=${COOKIE:-false} -jar paper.jar --nogui < in > "$1" 2>&1 &
  PID=$!; exec 3> in
  for i in $(seq 1 180); do grep -q 'Done (' "$1" && return 0; kill -0 $PID 2>/dev/null || return 1; sleep 2; done
  return 1
}
stop() { echo stop >&3; exec 3>&-; wait $PID; }

start $OUT/first-start.log; stop
CFG=plugins/Geyser-Spigot/config.yml
sed -i -E 's/^( *auth-type:).*/\1 offline/; s/^( *validate-bedrock-login:).*/\1 false/; s/^( *debug-mode:).*/\1 true/' $CFG
sed -i -E "s/^( *transport:).*/\1 ${TRANSPORT:-raknet}/; s/^( *webrtc-port:).*/\1 ${WEBRTC:-0}/" $CFG
cp $CFG $OUT/geyser-config.yml

start $OUT/server.log || echo "сервер не стартовал"
cd "$HERE"
npm install bedrock-protocol > $OUT/npm.log 2>&1
for mode in skip download; do timeout 90 node join.js $mode 2>&1 | head -c 200000 > $OUT/client-$mode.log; sleep 20; done
cd $RUN; stop
grep -h -E 'RESULT|SPAWNED|KICK|ERROR' $OUT/client-*.log
