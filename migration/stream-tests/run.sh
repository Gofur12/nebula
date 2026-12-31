#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
p=src/main/java/dev/nebula/client/streamruntime
javac -d "$out" "$p/StreamLiveTimer.java" "$p/StreamBgmPolicy.java" migration/stream-tests/StreamFoundationTest.java
java -cp "$out" dev.nebula.client.streamruntime.StreamFoundationTest
