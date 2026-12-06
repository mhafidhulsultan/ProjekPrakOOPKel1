#!/usr/bin/env bash
# Menjalankan Armory Marketplace (JavaFX) atau mode CLI dengan --cli.
set -euo pipefail

cd "$(dirname "$0")"

MODULE_PATH="${JAVAFX_MODULE_PATH:-/usr/share/java/java-openjfx}"
NATIVE_PATH="${JAVAFX_LIB_PATH:-/usr/lib/java-openjfx}"

if [ ! -f "$MODULE_PATH/javafx.controls.jar" ]; then
    echo "JavaFX tidak ditemukan di '$MODULE_PATH'." >&2
    echo "Set JAVAFX_MODULE_PATH ke folder yang berisi javafx.controls.jar." >&2
    echo "Contoh: JAVAFX_MODULE_PATH=/path/to/javafx-sdk/lib ./run.sh" >&2
    exit 1
fi

echo "[1/3] Mengompilasi sumber Java..."
mkdir -p out
find src -name '*.java' -print0 | xargs -0 javac \
    --module-path "$MODULE_PATH" \
    --add-modules javafx.controls \
    -d out

echo "[2/3] Menyalin stylesheet..."
mkdir -p out/gui
cp src/gui/style.css out/gui/style.css

echo "[3/3] Menjalankan Armory Marketplace..."
JAVA_ARGS=(--module-path "$MODULE_PATH" --add-modules javafx.controls -cp out)
if java --enable-native-access=javafx.graphics -version >/dev/null 2>&1; then
    JAVA_ARGS+=(--enable-native-access=javafx.graphics)
fi
if [ -d "$NATIVE_PATH" ]; then
    JAVA_ARGS+=("-Djava.library.path=$NATIVE_PATH")
fi
exec java "${JAVA_ARGS[@]}" app.Main "$@"
