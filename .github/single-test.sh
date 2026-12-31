set -euo pipefail
O=aa.contactmerger P=io.github.alfly_alyx.contactmerger D=/data/data/io.github.alfly_alyx.contactmerger
adb root; sleep 3; adb wait-for-device
adb install -r old.apk
# two obvious duplicates and an unrelated contact
R=content://com.android.contacts/raw_contacts T=content://com.android.contacts/data
n=0
for x in "Jean Dupont:0612345678" "Jean Dupont:0612345678" "Zoe Martin:0799999999"; do
  n=$((n+1))
  adb shell content insert --uri $R --bind account_type:s:t$n --bind account_name:s:n$n --bind aggregation_mode:i:3
  id=$(adb shell content query --uri $R --projection _id --sort "'_id DESC'" | head -1 | sed 's/.*_id=\([0-9]*\).*/\1/' | tr -d '\r')
  adb shell "content insert --uri $T --bind raw_contact_id:i:$id --bind mimetype:s:vnd.android.cursor.item/name --bind data1:s:'${x%%:*}'"
  adb shell "content insert --uri $T --bind raw_contact_id:i:$id --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:'${x##*:}'"
done
adb shell content query --uri content://com.android.contacts/contacts --projection _id:display_name
echo "== 1.3 store edition next to 1.2"
adb install store.apk
for q in $O $P; do adb shell pm path $q; done
adb shell dumpsys package $P | grep -E 'versionName|versionCode'
for p in READ_CONTACTS WRITE_CONTACTS; do adb shell pm grant $P android.permission.$p; done
adb shell pm grant $P android.permission.POST_NOTIFICATIONS || true
if adb shell dumpsys package $P | grep -E 'permission.INTERNET|INSTALL_PACKAGES'; then echo "UNEXPECTED PERMISSION"; exit 1; fi
echo "== analysis"
adb logcat -c || true
adb shell am start -W -n $P/aa.contactmerger.MergeActivity; sleep 3
adb shell am startservice -n $P/aa.contactmerger.AnalyzerService --ez forceRunning true
ok=
for i in $(seq 1 30); do sleep 2; if adb shell ls $D/databases/contactsgraph/model.kryo.gz 2>/dev/null; then ok=1; break; fi; done
sleep 3
adb logcat -d | grep -E 'FATAL|AndroidRuntime|AA-ContactMerger|Lucene' | tail -40 || true
[ -n "$ok" ] || { echo "ANALYSIS FAILED"; exit 1; }
adb shell pidof $P
adb shell am force-stop $P; adb shell am start -W -n $P/aa.contactmerger.MergeActivity; sleep 5
adb shell uiautomator dump /sdcard/u.xml; adb shell cat /sdcard/u.xml | grep -o 'text="[^"]*"' | sort -u
adb shell cat /sdcard/u.xml | grep -q 'Jean Dupont' && echo "DUPLICATE FOUND"
grep -q "Jean Dupont" <(adb shell cat /sdcard/u.xml) || { echo "NOT FOUND"; exit 1; }
tap() { # taps the first node whose text matches $1
  for i in $(seq 1 15); do
    adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1 || true
    b=$(adb shell cat /sdcard/u.xml | grep -oiE "text=\"($1)\"[^>]*bounds=\"\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]" | head -1 | grep -oE '[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+' | tr '][' ',,' | tr -s ,) || true
    if [ -n "$b" ]; then IFS=, read -r x1 y1 x2 y2 <<< "$b"; adb shell input tap $(((x1+x2)/2)) $(((y1+y2)/2)); echo "tapped $1"; return 0; fi
    sleep 2
  done
  echo "no button $1"; adb shell cat /sdcard/u.xml | grep -o 'text="[^"]*"' | sort -u; return 1
}
mark() { U=$(adb shell stat -c %u $D | tr -d '\r'); adb shell "echo '<map><long name=\"start_scan\" value=\"1234567\" /></map>' > $D/shared_prefs/scan_preferences.xml; chown $U:$U $D/shared_prefs/scan_preferences.xml; restorecon -R $D"; }
kept() { adb shell cat $D/shared_prefs/scan_preferences.xml | grep -q 1234567; adb shell ls $D/databases/contactsgraph/model.kryo.gz; adb shell dumpsys package $P | grep 'READ_CONTACTS: granted=true'; adb shell dumpsys package $P | grep versionName; }
PID=$(adb shell dumpsys package $P | grep -m1 -oE 'userId=[0-9]+' | cut -d= -f2)
adb logcat -d --uid=$PID > app.log; wc -l app.log; grep -c -E 'Hit|Reference' app.log
if grep -niE 'dupont|martin|12345678|99999999' app.log; then echo "CONTACT DATA IN LOG"; exit 1; fi; echo "LOG CLEAN"
echo "== store -> github -> store -> github"
adb shell am force-stop $P; adb shell mkdir -p $D/shared_prefs; mark
adb install -r github.apk; kept; adb shell dumpsys package $P | grep -m1 permission.INTERNET
adb install -r store.apk; kept; if adb shell dumpsys package $P | grep permission.INTERNET; then exit 1; fi
adb install -r github.apk; kept
echo "== built-in update 1.2.9 -> 1.3"
adb uninstall $P; adb install previous.apk
for p in READ_CONTACTS WRITE_CONTACTS; do adb shell pm grant $P android.permission.$p; done
adb shell pm grant $P android.permission.POST_NOTIFICATIONS || true
adb shell appops set $P REQUEST_INSTALL_PACKAGES allow
mkdir -p www; cp github.apk www/AA-ContactMerger-1.3-github.apk; cp store.apk www/AA-ContactMerger-1.3-store.apk
a() { echo "{\"name\":\"AA-ContactMerger-1.3-$1.apk\",\"size\":$(stat -c %s www/AA-ContactMerger-1.3-$1.apk),\"browser_download_url\":\"http://10.0.2.2:8000/AA-ContactMerger-1.3-$1.apk\"}"; }
echo "{\"tag_name\":\"v1.3\",\"draft\":false,\"prerelease\":false,\"body\":\"Notes\",\"assets\":[$(a store),$(a github)]}" > www/latest
python3 -m http.server 8000 --bind 127.0.0.1 --directory www > http.log 2>&1 & H=$!
adb shell am start -W -n $P/aa.contactmerger.MergeActivity
tap 'update'
done_=
for i in $(seq 1 30); do
  sleep 2
  if adb shell dumpsys package $P | tr -d '\r' | grep 'versionName=AA-1.3.1$' >/dev/null; then done_=1; break; fi
  [ $i = 5 ] && { tap 'update|install' || true; }
done
cat http.log; kill $H
adb logcat -d | grep -E 'FATAL|UpdateManager' | tail || true
[ -n "$done_" ] || { echo "UPDATE FAILED"; exit 1; }
grep -q 'GET /AA-ContactMerger-1.3-github.apk' http.log; if grep -q 'store.apk' http.log; then exit 1; fi
adb shell dumpsys package $P | grep -m1 permission.INTERNET
echo "BUILT-IN UPDATE OK"
echo "== uninstall 1.2"
adb uninstall $O; adb shell pm path $P
echo "OK all"
