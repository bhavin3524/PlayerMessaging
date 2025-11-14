#!/usr/bin/env bash
set -euo pipefail

MODE="${1:-same}"

# Build (source only is delivered; we compile locally)
mvn -q -DskipTests=true compile

CP="target/classes"

case "$MODE" in
  same)
    exec java -cp "$CP" io.playercomm.Main same
    ;;
  separate-server|server)
    exec java -cp "$CP" io.playercomm.Main separate-server
    ;;
  separate-client|client)
    exec java -cp "$CP" io.playercomm.Main separate-client
    ;;
  separate-both|both)
    # Launch server in background, then client
    java -cp "$CP" io.playercomm.Main separate-server &
    SERVER_PID=$!
    echo "Server PID: $SERVER_PID"
    # Give server a moment to bind
    sleep 0.5
    java -cp "$CP" io.playercomm.Main separate-client
    # Wait for server to finish after client disconnects
    wait $SERVER_PID || true
    ;;
  *)
    echo "Unknown mode: $MODE"
    echo "Usage: $0 {same|separate-server|separate-client|separate-both}"
    exit 1
    ;;
esac