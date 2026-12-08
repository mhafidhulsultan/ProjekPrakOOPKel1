#!/usr/bin/env bash
# Jalankan dari folder proyek agar data/ dapat dipakai oleh semua mode.
set -euo pipefail
cd "$(dirname "$0")"

if [[ " $* " == *" --web "* || " $* " == *" --cli "* ]]; then
    mkdir -p out/web-mode
    find src -name '*.java' ! -path 'src/gui/*' | sort > out/web-mode/sources.txt
    javac -encoding UTF-8 --release 17 -d out/web-mode @out/web-mode/sources.txt
    exec java -cp "out/web-mode:src" app.Main "$@"
fi

module_path="${JAVAFX_MODULE_PATH:-/usr/share/java/java-openjfx}"
native_path="${JAVAFX_LIB_PATH:-/usr/lib/java-openjfx}"
if [[ ! -f "$module_path/javafx.web.jar" && -f /usr/share/openjfx/lib/javafx.web.jar && -z "${JAVAFX_MODULE_PATH:-}" ]]; then
    module_path=/usr/share/openjfx/lib
fi
if [[ ! -f "$module_path/javafx.web.jar" ]]; then
    echo "Gunakan mvn clean javafx:run, atau atur JAVAFX_MODULE_PATH ke SDK JavaFX lengkap." >&2
    echo "Versi browser dapat dibuka dengan ./run.sh --web." >&2
    exit 1
fi

mkdir -p out/desktop
find src -name '*.java' | sort > out/desktop/sources.txt
javac -encoding UTF-8 --release 17 --module-path "$module_path" --add-modules javafx.controls,javafx.web \
    -d out/desktop @out/desktop/sources.txt
options=(--module-path "$module_path" --add-modules javafx.controls,javafx.web -cp "out/desktop:src")
if [[ -d "$native_path" ]]; then options+=("-Djava.library.path=$native_path"); fi
exec java "${options[@]}" app.Main "$@"
