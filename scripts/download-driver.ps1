# =========================================================================
# Driver Downloader Utility (Optional convenience script)
# Downloads MySQL Connector/J 8.3.0 into lib/
# =========================================================================

$libDir = "lib"
if (-not (Test-Path $libDir)) {
    New-Item -ItemType Directory -Path $libDir -Force | Out-Null
}

$driverVersion = "8.3.0"
$jarName = "mysql-connector-j-$driverVersion.jar"
$targetPath = Join-Path $libDir $jarName
$url = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/$driverVersion/$jarName"

if (Test-Path $targetPath) {
    Write-Host "[INFO] MySQL Connector/J already present at: $targetPath" -ForegroundColor Green
    exit 0
}

Write-Host "Downloading MySQL Connector/J from Maven Central..." -ForegroundColor Yellow
try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $url -OutFile $targetPath -UseBasicParsing
    Write-Host "[SUCCESS] Downloaded: $targetPath" -ForegroundColor Green
} catch {
    Write-Host "[WARN] Driver download failed: $_. Running in offline/fallback mode is supported." -ForegroundColor Yellow
}
