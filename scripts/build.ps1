# =========================================================================
# Campus Bus Pass Data Persistence Engineering System
# Windows PowerShell Build Script (Java 21)
# =========================================================================

$ErrorActionPreference = "Stop"

Write-Host "======================================================" -ForegroundColor Cyan
Write-Host "   CAMPUS BUS PASS SYSTEM - COMPILATION PROCESS" -ForegroundColor Cyan
Write-Host "======================================================" -ForegroundColor Cyan

# 1. Resolve JDK 21 Compiler
$javacPath = "javac"
if (Test-Path "C:\Program Files\Java\jdk-21\bin\javac.exe") {
    $javacPath = "C:\Program Files\Java\jdk-21\bin\javac.exe"
}

Write-Host "[1/3] Checking Java Compiler..." -ForegroundColor Yellow
& $javacPath -version
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] javac not found or failed!" -ForegroundColor Red
    exit 1
}

# 2. Prepare Output Directory
$buildDir = "build/classes"
if (-not (Test-Path $buildDir)) {
    New-Item -ItemType Directory -Path $buildDir -Force | Out-Null
}

# 3. Locate Classpath / Drivers
$cp = "$buildDir"
if (Test-Path "lib/mysql-connector-j-*.jar") {
    $driverJar = (Get-ChildItem "lib/mysql-connector-j-*.jar" | Select-Object -First 1).FullName
    $cp = "$buildDir;$driverJar"
    Write-Host "[INFO] Included JDBC driver on classpath: $driverJar" -ForegroundColor Green
}

# 4. Gather Sources
Write-Host "[2/3] Collecting Java source files..." -ForegroundColor Yellow
$sources = Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName

# Add Task-specific sources as well
$taskSources = Get-ChildItem -Path "Task01/src", "Task02/src", "Task03/src", "Task04/src", "Task05/src", "Task06/src" -Filter "*.java" -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName

Write-Host "[INFO] Compiling $($sources.Count) core architecture source files..." -ForegroundColor Gray
& $javacPath -d $buildDir -cp $cp $sources
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Compilation of core packages failed!" -ForegroundColor Red
    exit 1
}

# Compile each task standalone folder as well
foreach ($task in @("Task01", "Task02", "Task03", "Task04", "Task05", "Task06")) {
    $taskSrc = "$task/src"
    if (Test-Path $taskSrc) {
        Write-Host "[INFO] Compiling standalone $task sources..." -ForegroundColor Gray
        $tFiles = Get-ChildItem -Path $taskSrc -Filter "*.java" | Select-Object -ExpandProperty FullName
        & $javacPath -cp $taskSrc $tFiles
    }
}

# Copy resources to build/classes
if (Test-Path "src/main/resources") {
    Copy-Item -Path "src/main/resources/*" -Destination $buildDir -Recurse -Force
}

Write-Host "[3/3] BUILD SUCCESSFUL!" -ForegroundColor Green
Write-Host "Compiled classes are located in: $buildDir" -ForegroundColor Green
