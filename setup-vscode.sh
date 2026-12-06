#!/usr/bin/env bash
# Menulis konfigurasi VS Code agar import JavaFX dikenali oleh ekstensi Java.
set -euo pipefail

cd "$(dirname "$0")"

JAVAFX_DIR="${JAVAFX_MODULE_PATH:-/usr/share/java/java-openjfx}"

if [ ! -f "$JAVAFX_DIR/javafx.controls.jar" ]; then
    echo "JavaFX tidak ditemukan di '$JAVAFX_DIR'." >&2
    echo "Set JAVAFX_MODULE_PATH ke folder yang berisi javafx.controls.jar." >&2
    echo "Contoh: JAVAFX_MODULE_PATH=/path/to/javafx-sdk/lib ./setup-vscode.sh" >&2
    exit 1
fi

mkdir -p .vscode
cat > .vscode/settings.json <<EOF
{
    "java.project.sourcePaths": [
        "src"
    ],
    "java.project.outputPath": "out",
    "java.project.referencedLibraries": [
        "$JAVAFX_DIR/**/*.jar"
    ],
    "java.configuration.updateBuildConfiguration": "automatic"
}
EOF

echo "Konfigurasi VS Code dibuat di .vscode/settings.json"
echo "Jalankan 'Developer: Reload Window' dari Command Palette agar classpath dimuat ulang."
