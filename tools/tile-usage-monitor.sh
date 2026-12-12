#!/usr/bin/env bash
# Count TomTom overlay tile downloads on the test phone by watching OsmAnd's tile cache.
# Each new file or changed mtime = one tile request. Samples every INTERVAL seconds.
# Usage: tile-usage-monitor.sh [duration_seconds] [interval_seconds]
set -u
D=${ADB_DEVICE:?set ADB_DEVICE to the phone's adb address (ip:port)}
DIR='/sdcard/Android/data/net.osmand.plus.traffic/files/tiles/TomTom Traffic'
DUR=${1:-1800}; INT=${2:-20}
OUT=${OUT:-tile-usage-$(date +%Y%m%d-%H%M).log}

snap() { adb -s "$D" shell "cd '$DIR' 2>/dev/null && find . -name '*.tile' -exec stat -c '%n %Y' {} +" 2>/dev/null | sort; }

declare -A seen
total=0; start=$(date +%s); first=1
echo "# start $(date -Is) device=$D interval=${INT}s" | tee "$OUT"
while (( $(date +%s) - start < DUR )); do
  new=0
  while read -r path mtime; do
    [[ -z ${path:-} ]] && continue
    if [[ "${seen[$path]:-}" != "$mtime" ]]; then seen[$path]=$mtime; ((new++)); fi
  done < <(snap)
  if (( first )); then echo "# baseline: $new tiles already cached (not counted)" | tee -a "$OUT"; new=0; first=0; fi
  ((total+=new))
  el=$(( $(date +%s) - start ))
  printf '%s t=%4ss new=%3d total=%5d rate=%.1f/min files=%d\n' "$(date +%T)" "$el" "$new" "$total" \
    "$(echo "$total*60/($el+1)" | bc -l)" "${#seen[@]}" | tee -a "$OUT"
  sleep "$INT"
done
echo "# end $(date -Is) total_requests=$total unique_tiles=${#seen[@]}" | tee -a "$OUT"
