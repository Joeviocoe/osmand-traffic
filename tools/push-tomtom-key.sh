#!/usr/bin/env bash
# Copies the TomTom API key from .secrets/tomtom.key into OsmAnd's private files dir on the phone, for the Traffic plugin
# (debug build: run-as). The key is piped, never printed.
set -euo pipefail
D=${ADB_DEVICE:?set ADB_DEVICE to the phone's adb address (ip:port)}
KEY_FILE="$(dirname "$0")/../.secrets/tomtom.key"
[ -s "$KEY_FILE" ] || { echo "missing $KEY_FILE" >&2; exit 1; }
adb -s "$D" shell "run-as net.osmand.plus.traffic sh -c 'mkdir -p files && cat > files/tomtom.key && chmod 600 files/tomtom.key'" < "$KEY_FILE"
adb -s "$D" shell "run-as net.osmand.plus.traffic sh -c 'wc -c < files/tomtom.key'" | sed 's/^/key bytes on phone: /'
