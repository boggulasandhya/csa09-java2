#!/bin/bash
# =========================================================================
# Campus Bus Pass Data Persistence Engineering System
# Linux / macOS Bash Execution Runner
# =========================================================================

TARGET=${1:-all}
BUILD_DIR="build/classes"

if [ ! -d "$BUILD_DIR" ]; then
    echo "[INFO] Building project first..."
    bash scripts/build.sh
fi

CP="$BUILD_DIR"
if compgen -G "lib/mysql-connector-j-*.jar" > /dev/null; then
    CP="$BUILD_DIR:$(ls lib/mysql-connector-j-*.jar | head -n 1)"
fi

echo "======================================================"
echo "   CAMPUS BUS PASS SYSTEM - RUNNING: $TARGET"
echo "======================================================"

case "$TARGET" in
    task01|Task01) java -cp Task01/src Task01Runner ;;
    task02|Task02) java -cp Task02/src Task02Benchmark ;;
    task03|Task03) java -cp Task03/src Task03Runner ;;
    task04|Task04) java -cp Task04/src Task04Runner ;;
    task05|Task05) java -cp Task05/src Task05Runner ;;
    task06|Task06) java -cp Task06/src Task06Runner ;;
    *)             java -cp "$CP" edu.simats.persistence.Main "$TARGET" ;;
esac
