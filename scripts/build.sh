#!/bin/bash
# =========================================================================
# Campus Bus Pass Data Persistence Engineering System
# Linux / macOS Bash Build Script (Java 21)
# =========================================================================

set -e

echo "======================================================"
echo "   CAMPUS BUS PASS SYSTEM - BASH COMPILATION PROCESS"
echo "======================================================"

BUILD_DIR="build/classes"
mkdir -p "$BUILD_DIR"

CP="$BUILD_DIR"
if compgen -G "lib/mysql-connector-j-*.jar" > /dev/null; then
    CP="$BUILD_DIR:$(ls lib/mysql-connector-j-*.jar | head -n 1)"
    echo "[INFO] JDBC driver included on classpath."
fi

echo "[1/2] Compiling core framework packages..."
find src/main/java -name "*.java" > sources.tmp
javac -d "$BUILD_DIR" -cp "$CP" @sources.tmp
rm sources.tmp

echo "[2/2] Compiling standalone Task folders..."
for task in Task01 Task02 Task03 Task04 Task05 Task06; do
    if [ -d "$task/src" ]; then
        echo "Compiling $task/src/*.java..."
        javac -cp "$task/src" "$task"/src/*.java
    fi
done

if [ -d "src/main/resources" ]; then
    cp -r src/main/resources/* "$BUILD_DIR/"
fi

echo "BUILD SUCCESSFUL! All modules compiled cleanly."
