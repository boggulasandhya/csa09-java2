# =========================================================================
# Campus Bus Pass Data Persistence Engineering System
# Windows PowerShell Execution Runner
# =========================================================================

param(
    [string]$Target = "all"
)

$javaPath = "java"
if (Test-Path "C:\Program Files\Java\jdk-21\bin\java.exe") {
    $javaPath = "C:\Program Files\Java\jdk-21\bin\java.exe"
}

$buildDir = "build/classes"
if (-not (Test-Path $buildDir)) {
    Write-Host "[WARN] Build directory not found. Triggering automated build first..." -ForegroundColor Yellow
    & .\scripts\build.ps1
}

$cp = "$buildDir"
if (Test-Path "lib/mysql-connector-j-*.jar") {
    $driverJar = (Get-ChildItem "lib/mysql-connector-j-*.jar" | Select-Object -First 1).FullName
    $cp = "$buildDir;$driverJar"
}

Write-Host "======================================================" -ForegroundColor Cyan
Write-Host "   CAMPUS BUS PASS SYSTEM - EXECUTING: $Target" -ForegroundColor Cyan
Write-Host "======================================================" -ForegroundColor Cyan

switch ($Target.ToLower()) {
    "task01" { & $javaPath -cp Task01/src Task01Runner }
    "task02" { & $javaPath -cp Task02/src Task02Benchmark }
    "task03" { & $javaPath -cp Task03/src Task03Runner }
    "task04" { & $javaPath -cp Task04/src Task04Runner }
    "task05" { & $javaPath -cp Task05/src Task05Runner }
    "task06" { & $javaPath -cp Task06/src Task06Runner }
    default  { & $javaPath -cp $cp edu.simats.persistence.Main $Target }
}
