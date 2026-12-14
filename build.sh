#!/usr/bin/env bash
# FaceBiometricFix — PGIM10 / ColorOS 14 adaptation
# Copyright (C) 2026 PensiveCar5231
#
# This file is part of the GPL-3.0-only adaptation of FaceBiometricFix
# (https://github.com/WAYYYAW/FaceBiometricFix).
# SPDX-License-Identifier: GPL-3.0-only

set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/root/asdk}}"
API_LEVEL="${API_LEVEL:-34}"
BUILD_TOOLS_VERSION="${BUILD_TOOLS_VERSION:-34.0.0}"
BT="$SDK/build-tools/$BUILD_TOOLS_VERSION"
ANDROID_JAR="$SDK/platforms/android-$API_LEVEL/android.jar"
LIBXPOSED_JAR="$ROOT/libs/libxposed-api-102.jar"
OUT="$ROOT/build"
DIST="$ROOT/dist"
KEYSTORE="$ROOT/debug.keystore"

if [ ! -f "$ANDROID_JAR" ]; then
    echo "找不到 $ANDROID_JAR，请设置 ANDROID_HOME / ANDROID_SDK_ROOT" >&2
    exit 1
fi
if ! command -v aapt >/dev/null 2>&1; then
    echo "找不到 aapt（本机为 arm64，需用系统/Ubuntu 的原生 aapt）" >&2
    exit 1
fi

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/dex" "$DIST"

echo "[1/7] aapt package"
aapt package -f -0 arsc \
    -M "$ROOT/AndroidManifest.xml" \
    -S "$ROOT/res" \
    -I "$ANDROID_JAR" \
    --min-sdk-version 30 \
    --target-sdk-version 34 \
    -F "$OUT/unsigned.apk"

echo "[3/7] javac"
find "$ROOT/src" -name '*.java' -print0 | xargs -0 javac \
    -source 11 -target 11 \
    -classpath "$ANDROID_JAR:$LIBXPOSED_JAR" \
    -d "$OUT/classes"

echo "[4/7] d8"
jar cf "$OUT/classes.jar" -C "$OUT/classes" .
"$BT/d8" --lib "$ANDROID_JAR" --min-api 30 --output "$OUT/dex" "$OUT/classes.jar"

echo "[5/7] package"
cp "$OUT/unsigned.apk" "$OUT/packaged.apk"
(cd "$OUT/dex" && zip -q -j "$OUT/packaged.apk" classes.dex)
(cd "$ROOT" && zip -q -r "$OUT/packaged.apk" META-INF)

echo "[6/7] zipalign"
zipalign -f 4 "$OUT/packaged.apk" "$OUT/aligned.apk"

if [ ! -f "$KEYSTORE" ]; then
    echo "[7/7] generate local signing key + sign"
    keytool -genkeypair \
        -keystore "$KEYSTORE" -alias facebiometricfix \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -storepass android -keypass android \
        -dname "CN=FaceBiometricFix PGIM10" >/dev/null 2>&1
else
    echo "[7/7] sign"
fi

"$BT/apksigner" sign \
    --ks "$KEYSTORE" --ks-key-alias facebiometricfix \
    --ks-pass pass:android --key-pass pass:android \
    --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
    --out "$DIST/FaceBiometricFix-PGIM10.apk" \
    "$OUT/aligned.apk"
"$BT/apksigner" verify "$DIST/FaceBiometricFix-PGIM10.apk"

echo "OK: $DIST/FaceBiometricFix-PGIM10.apk"
