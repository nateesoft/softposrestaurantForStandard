#!/usr/bin/env bash
# Compile and run SoftPOS without opening NetBeans.
#
#   ./run.sh           compile (only when sources changed) and run
#   ./run.sh build     compile only
#   ./run.sh clean     delete build/classes, compile and run
#
# Needs a JDK 8 that includes JavaFX. To choose one: JAVA_HOME=/path/to/jdk ./run.sh
set -euo pipefail
cd "$(dirname "$0")"   # connect.ini, fonts/, sounds/ are read from the project root

MAIN_CLASS=com.softpos.main.login.Login
CLASSES=build/classes
STAMP=build/.run-stamp
CMD=${1:-run}

case "$CMD" in
    run|build|clean) ;;
    *) echo "usage: $0 [run|build|clean]" >&2; exit 2 ;;
esac

has_javafx() {
    [ -x "$1/bin/javac" ] && [ -f "$1/jre/lib/ext/jfxrt.jar" ]
}

find_jdk() {
    local home
    # 1) JAVA_HOME  2) the JDK configured in NetBeans  3) usual install folders
    for home in \
        "${JAVA_HOME:-}" \
        $(sed -n 's/^platforms\.JDK_1\.8_with_JavaFX\.home=//p' \
            "$HOME/Library/Application Support/NetBeans/"*/build.properties 2>/dev/null) \
        "$HOME"/jdk8fx/*/Contents/Home \
        /Library/Java/JavaVirtualMachines/*/Contents/Home; do
        if [ -n "$home" ] && has_javafx "$home"; then
            echo "$home"
            return
        fi
    done
    return 1
}

if ! JDK=$(find_jdk); then
    echo "JDK 8 with JavaFX not found (e.g. Azul Zulu 8 'JDK FX'). Set JAVA_HOME and try again." >&2
    exit 1
fi

# Same jars in the same order as NetBeans (javac.classpath in project.properties)
CP=$(awk '
    /^file\.reference\./ { eq = index($0, "="); ref[substr($0, 1, eq - 1)] = substr($0, eq + 1) }
    /^javac\.classpath=/ { incp = 1; next }
    incp {
        line = $0
        if (match(line, /\$\{[^}]+\}/)) list[++n] = substr(line, RSTART + 2, RLENGTH - 3)
        if (line !~ /\\$/) incp = 0
    }
    END { for (i = 1; i <= n; i++) if (list[i] in ref) out = out (out ? ":" : "") ref[list[i]]; print out }
' nbproject/project.properties)

[ "$CMD" = clean ] && rm -rf "$CLASSES" "$STAMP"

# Directories are checked too, so that deleted or renamed files trigger a rebuild
if [ ! -f "$STAMP" ] || [ ! -d "$CLASSES" ] ||
    [ -n "$(find src lib nbproject/project.properties -newer "$STAMP" -print | head -n 1)" ]; then
    echo "Compiling with $JDK"
    rm -rf "$CLASSES" "$STAMP"
    mkdir -p "$CLASSES"
    touch build/.run-start

    find src -name '*.java' > build/.sources
    "$JDK/bin/javac" -nowarn -encoding UTF-8 -source 1.8 -target 1.8 \
        -cp "$CP" -d "$CLASSES" @build/.sources

    # Images, reports, properties and other resources
    (cd src && find . -type f ! -name '*.java' ! -name '*.form' ! -name '.DS_Store' -print0 |
        while IFS= read -r -d '' f; do
            mkdir -p "../$CLASSES/$(dirname "$f")"
            cp "$f" "../$CLASSES/$f"
        done)

    mv build/.run-start "$STAMP"
    echo "Build finished"
fi

[ "$CMD" = build ] && exit 0

if [ ! -f connect.ini ]; then
    echo "connect.ini not found. Copy connect.example.ini to connect.ini and edit it." >&2
    exit 1
fi

exec "$JDK/bin/java" -Dfile.encoding=utf8 -cp "$CP:$CLASSES" "$MAIN_CLASS"
