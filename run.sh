#!/usr/bin/env bash
# Jalankan dari folder proyek agar data/ dapat dipakai oleh semua mode.
set -euo pipefail
cd "$(dirname "$0")"

compile_backend() {
    mkdir -p out/web-mode
    find src -name '*.java' ! -path 'src/gui/*' | sort > out/web-mode/sources.txt
    javac -encoding UTF-8 --release 17 -d out/web-mode @out/web-mode/sources.txt
}

run_web_mode() {
    compile_backend
    exec java -cp "out/web-mode:src" app.Main --web "$@"
}

if [[ " $* " == *" --web "* ]]; then
    run_web_mode "$@"
fi

if [[ " $* " == *" --cli "* ]]; then
    compile_backend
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

if [[ " $* " != *" --native "* ]]; then
    webkit_found=0
    for dir in "$native_path" "$module_path"; do
        for lib in libjfxwebkit.so libjfxwebkit.dylib jfxwebkit.dll; do
            if [[ -f "$dir/$lib" ]]; then
                webkit_found=1
            fi
        done
    done
    if [[ "$webkit_found" -eq 0 ]]; then
        echo "JavaFX WebView (WebKit) tidak tersedia di paket JavaFX sistem ini." >&2
        echo "Membuka antarmuka toko di browser sebagai gantinya..." >&2
        echo "Untuk jendela desktop, pasang JavaFX SDK lengkap lalu set JAVAFX_MODULE_PATH dan JAVAFX_LIB_PATH." >&2
        run_web_mode "$@"
    fi
fi

mkdir -p out/desktop
find src -name '*.java' | sort > out/desktop/sources.txt
javac -encoding UTF-8 --release 17 --module-path "$module_path" --add-modules javafx.controls,javafx.web \
    -d out/desktop @out/desktop/sources.txt
options=(--module-path "$module_path" --add-modules javafx.controls,javafx.web -cp "out/desktop:src")
if java --enable-native-access=javafx.graphics -version >/dev/null 2>&1; then
    options+=(--enable-native-access=javafx.graphics)
fi
if [[ -d "$native_path" ]]; then options+=("-Djava.library.path=$native_path"); fi
exec java "${options[@]}" app.Main "$@"
