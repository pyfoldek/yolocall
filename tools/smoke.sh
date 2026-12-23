#!/bin/bash
# Checks YoloCall.apk on a running emulator. "ui" walks through the screens, "calls" makes real calls.
set -uo pipefail
PKG=org.pyfold.yolocall
OUT=screens
PART=${1:?ui or calls}
mkdir -p "$OUT"
failed=0

shot() { sleep "${2:-2}"; adb exec-out screencap -p > "$OUT/$1.png"; }
dump() { adb shell "uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; cat /sdcard/ui.xml; rm -f /sdcard/ui.xml" 2>/dev/null; }
# Taps the middle of the first element whose text or description is exactly $1.
tap() {
  local at
  at=$(dump | python3 -c '
import re, sys
want = sys.argv[1]
for node in re.findall(r"<node [^>]*>", sys.stdin.read()):
    if f"text=\"{want}\"" in node or f"content-desc=\"{want}\"" in node:
        a, b, c, d = map(int, re.search(r"bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", node).groups())
        print((a + c) // 2, (b + d) // 2)
        break
' "$1")
  if [ -z "$at" ]; then echo "FAIL: no \"$1\" on screen"; failed=1; return; fi
  adb shell input tap $at
  sleep 1
}
expect() {
  if dump | grep -qF "$1"; then echo "ok: $1"; else echo "FAIL: expected \"$1\""; failed=1; fi
}
contact() {
  local raw
  adb shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n:
  raw=$(adb shell content query --uri content://com.android.contacts/raw_contacts --projection _id | tail -1 | grep -oE '_id=[0-9]+' | cut -d= -f2)
  adb shell "content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:$raw --bind mimetype:s:vnd.android.cursor.item/name --bind data1:s:'$1'"
  adb shell "content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:$raw --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:'$2' --bind data2:i:2"
}
log_count() { adb shell content query --uri content://call_log/calls --projection number | grep -c "$1"; }

adb root; sleep 3; adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global hide_error_dialogs 1
adb shell cmd uimode night yes
adb install -r YoloCall.apk || exit 1
for p in READ_CONTACTS WRITE_CONTACTS READ_CALL_LOG WRITE_CALL_LOG CALL_PHONE READ_PHONE_STATE POST_NOTIFICATIONS; do
  adb shell pm grant $PKG android.permission.$p
done
for try in 1 2 3 4 5; do
  adb shell cmd role add-role-holder android.app.role.DIALER $PKG >/dev/null 2>&1
  adb shell cmd role get-role-holders android.app.role.DIALER | grep -q $PKG && break
  sleep 5
done
adb shell cmd role get-role-holders android.app.role.DIALER | grep -q $PKG || { echo "FAIL: not the default dialer"; exit 1; }
contact 'Егор Жуков' 5550001
contact 'Анна Белова' 5550002
contact 'Mark Dogan' 5550003
contact 'Света' 5550004
now=$(($(date +%s) * 1000))
i=0
for row in "5550001 1 65" "5550002 3 0" "5550009 3 0" "5550003 2 320" "5550001 2 12"; do
  set -- $row
  i=$((i + 1))
  adb shell content insert --uri content://call_log/calls --bind number:s:$1 --bind type:i:$2 --bind duration:i:$3 --bind date:l:$((now - i * 4000000)) --bind new:i:0
done
adb logcat -c

if [ "$PART" = ui ]; then
adb shell am start -W -n $PKG/com.chooloo.www.koler.ui.main.MainActivity
shot 01-recents 5
expect Recents
tap Contacts; shot 02-contacts; expect "Mark Dogan"
tap Dialpad; sleep 1
for k in 3 2 5; do tap $k; done
shot 03-dialpad; expect "Егор Жуков"
adb shell input keyevent BACK; sleep 1
tap "Mark Dogan"; shot 04-caller; expect Note
adb shell input keyevent BACK; sleep 1
tap Settings; shot 05-settings; expect Shield
tap Appearance; shot 06-look; expect "Colour"
tap Green; tap Large; shot 07-look-green
tap Violet; adb shell input swipe 500 1500 500 700 300; sleep 1; tap Normal; shot 07b-look-bottom
adb shell input keyevent BACK; sleep 1
tap Privacy; shot 08-privacy; expect "App lock"
adb shell input keyevent BACK; sleep 1
tap Shield; shot 09-shield; expect "Hidden numbers"
echo "== cold start"
for n in 1 2 3; do
  adb shell am force-stop $PKG; sleep 1
  adb shell am start -W -n $PKG/com.chooloo.www.koler.ui.main.MainActivity | grep TotalTime
done
else
echo "== incoming call"
adb emu gsm call 5550001
sleep 5
shot 10-incoming
adb shell dumpsys telecom | grep -E 'mCalls|State|RINGING' | head -5
adb shell am start -n $PKG/com.chooloo.www.koler.ui.main.MainActivity; sleep 2
shot 11-banner
tap "Егор Жуков"; shot 12-incoming-full
tap "Accept Call"; shot 13-active 3; expect Mute
tap "Hangup Call"; sleep 3

echo "== untraced call"
adb shell am start -a android.intent.action.DIAL -d tel:5557777 -n $PKG/com.chooloo.www.koler.ui.main.MainActivity
sleep 2
tap "Call without a trace"; shot 14-untraced
tap Call; sleep 4
shot 15-outgoing
tap "Hangup Call"; sleep 12
echo "untraced entries left: $(log_count 5557777)"
[ "$(log_count 5557777)" = 0 ] || { echo "FAIL: the untraced call is in the log"; failed=1; }
[ "$(log_count 5550001)" -ge 3 ] || { echo "FAIL: ordinary calls are missing from the log"; failed=1; }

echo "== shield"
adb shell am start -n $PKG/com.chooloo.www.koler.ui.main.MainActivity; sleep 2
tap Settings; adb shell input keyevent BACK; tap Settings; tap Shield; tap Reject; shot 16-shield-on
adb shell input keyevent HOME
adb emu gsm call 5558888; sleep 5
if adb shell dumpsys telephony.registry | grep -q 'mCallState=1'; then echo "FAIL: a stranger rings"; failed=1; else echo "ok: stranger rejected"; fi
adb emu gsm cancel 5558888
sleep 2
adb emu gsm call 5550002; sleep 5
if adb shell dumpsys telephony.registry | grep -q 'mCallState=1'; then echo "ok: contact rings"; else echo "FAIL: a contact doesn't ring"; failed=1; fi
adb emu gsm cancel 5550002
fi

adb logcat -d > "$OUT/logcat.txt"
if grep -A25 "FATAL EXCEPTION" "$OUT/logcat.txt" | grep -A25 "$PKG"; then echo "FAIL: the app crashed"; failed=1; fi
exit $failed
