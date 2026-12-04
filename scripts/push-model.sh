#!/usr/bin/env bash
# Copies the ONNX model onto a phone/emulator so the app can score without downloading it.
# Needed again after every uninstall or "Clear storage": Android deletes Android/data/<pkg>/ then.
#
# Usage: scripts/push-model.sh [device-serial]   (serial only needed when several devices are attached)
set -euo pipefail

PKG="in.inblocks.alif"
MODEL="ml/models/alif_phoneme_int8.onnx"
DEST="/sdcard/Android/data/$PKG/files/models"

cd "$(dirname "$0")/.."
ADB="$(command -v adb || echo "$HOME/Library/Android/sdk/platform-tools/adb")"
[[ -f "$MODEL" ]] || { echo "Missing $MODEL"; exit 1; }

if [[ $# -ge 1 ]]; then
  SERIAL="$1"
else
  DEVICES=$("$ADB" devices | awk 'NR>1 && $2=="device" {print $1}')
  COUNT=$(echo "$DEVICES" | grep -c . || true)
  [[ "$COUNT" -eq 1 ]] || { echo "Attached devices:"; echo "$DEVICES"; echo "Pass one: $0 <serial>"; exit 1; }
  SERIAL="$DEVICES"
fi
A=("$ADB" -s "$SERIAL")

"${A[@]}" shell pm list packages | grep -q "package:$PKG$" || { echo "$PKG is not installed on $SERIAL. Install the app first."; exit 1; }

"${A[@]}" shell am force-stop "$PKG"
"${A[@]}" shell mkdir -p "$DEST"
"${A[@]}" push "$MODEL" "$DEST/"

LOCAL=$(stat -f%z "$MODEL" 2>/dev/null || stat -c%s "$MODEL")
REMOTE=$("${A[@]}" shell stat -c%s "$DEST/$(basename "$MODEL")" | tr -d '\r')
[[ "$LOCAL" == "$REMOTE" ]] || { echo "Size mismatch: local $LOCAL, phone $REMOTE"; exit 1; }
echo "OK: model on $SERIAL ($REMOTE bytes). Open the app and tap the mic."
