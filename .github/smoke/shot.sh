#!/bin/sh
# Walks through the app's first screens and prints a picture of each (base64, between "===SHOT name===" and "===END==="),
# so the look can be checked without a phone. Taps by the words on the screen.
adb shell wm size 1080x2340
adb shell wm density 440
adb shell am force-stop "$PKG"
adb shell pm clear "$PKG" >/dev/null
sleep 2
adb shell am start -n "$PKG/$ACT"
sleep 10
tap() {   # tap "words": the first thing on screen whose text or description starts with them
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  b=$(adb shell cat /sdcard/u.xml | tr '>' '\n' | grep -E "(text|content-desc)=\"$1" | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p' | head -1)
  if [ -z "$b" ]; then echo "WALK: no '$1' on screen"; return 1; fi
  set -- $b "$1"
  adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
  echo "WALK: tapped $5"
  sleep 4
}
shot() {
  adb exec-out screencap -p > s.png
  python3 -c "from PIL import Image; m=Image.open('s.png').convert('RGB'); m.thumbnail((540,1170)); m.save('s.jpg',quality=70)" 2>/dev/null || cp s.png s.jpg
  echo "===SHOT $1==="
  base64 -w 200 s.jpg | sed 's/^/B64 /'
  echo "===END==="
}
shot home
tap "Motorcycle"; shot type
tap "Pair this phone"; sleep 2; shot pair
tap "While using"; tap "Allow"; sleep 3; shot pair2
adb shell input keyevent 4; sleep 3
tap "Set up the boards"; shot confirm
tap "$(adb shell cat /sdcard/u.xml >/dev/null; echo Yes)" || tap "OK" || tap "Continue" || tap "Turn"; shot connect
adb shell input keyevent 4; sleep 2; adb shell input keyevent 4; sleep 3; shot home2
tap "What the light means"; shot lights
adb shell pidof "$PKG" && echo "WALK: still running" || echo "WALK: NOT RUNNING"
