set -eo pipefail
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf out; mkdir -p out/gen out/cls
for f in aidl/moe/shizuku/server/*.aidl; do aidl -Istub -Iaidl $f -oout/gen; done
javac -encoding utf8 -nowarn --release 8 -cp $J -d out/cls $(find src out/gen -name '*.java') 2>&1 | tail -15
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/cls
aarch64-linux-gnu-gcc -O2 -static -s fmouse.c -o lib/arm64-v8a/libfmouse.so
aapt package -f -M AndroidManifest.xml -S res -I $J -F out/u.apk
(cd out && zip -q u.apk classes.dex); zip -q out/u.apk lib/arm64-v8a/libfmouse.so
zipalign -f -p 4 out/u.apk out/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass android -keypass android -alias k -keyalg RSA -validity 9000 -dname CN=fm
apksigner sign --ks key.jks --ks-pass pass:android --out /mnt/user-data/outputs/FixedMouse13.apk out/a.apk
apksigner verify /mnt/user-data/outputs/FixedMouse13.apk && echo SIGNED
