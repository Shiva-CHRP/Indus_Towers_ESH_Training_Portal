param(
    [string]$AppVersion = "1.0.0",
    [switch]$SkipMaven,
    [switch]$NoZip
)

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$RepoRoot = Resolve-Path (Join-Path $ScriptDir "..")
Set-Location $RepoRoot

$AppName = "IndusESHAutomation"
$JarPath = Join-Path $RepoRoot "target\automation.jar"
$InputDir = Join-Path $RepoRoot "target\jpackage-input"
$DestDir = Join-Path $RepoRoot "target\portable"
$AppDir = Join-Path $DestDir $AppName

Write-Host "========================================================================" -ForegroundColor Cyan
Write-Host "  Building Portable Windows Application: $AppName v$AppVersion" -ForegroundColor Cyan
Write-Host "========================================================================" -ForegroundColor Cyan

# 1. Resolve jpackage
$JpackageCmd = Get-Command jpackage -ErrorAction SilentlyContinue
if (-not $JpackageCmd -and $env:JAVA_HOME) {
    $Candidate = Join-Path $env:JAVA_HOME "bin\jpackage.exe"
    if (Test-Path $Candidate) {
        $JpackageCmd = Get-Command $Candidate
    }
}
if (-not $JpackageCmd) {
    throw "jpackage.exe not found on PATH or JAVA_HOME. Install JDK 17+ (with jpackage) and try again."
}
Write-Host "[1/5] Using jpackage: $($JpackageCmd.Source)"

# 2. Build executable fat JAR via Maven
if (-not $SkipMaven) {
    Write-Host "[2/5] Running Maven Shade build (mvn clean package -DskipTests)..."
    & mvn clean package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed with exit code $LASTEXITCODE"
    }
} else {
    Write-Host "[2/5] Skipping Maven build (-SkipMaven set)."
}

if (-not (Test-Path $JarPath)) {
    throw "Expected executable JAR not found at $JarPath"
}

# 3. Stage clean jpackage input directory
Write-Host "[3/5] Staging jpackage input directory..."
if (Test-Path $InputDir) { Remove-Item $InputDir -Recurse -Force }
if (Test-Path $AppDir) { Remove-Item $AppDir -Recurse -Force }
New-Item -ItemType Directory -Path $InputDir -Force | Out-Null
New-Item -ItemType Directory -Path $DestDir -Force | Out-Null
Copy-Item $JarPath (Join-Path $InputDir "automation.jar") -Force

# 4. Run jpackage to produce self-contained Windows app-image
Write-Host "[4/5] Creating Windows app-image with bundled Java runtime..."
$Modules = "java.base,java.logging,java.xml,java.sql,java.desktop,java.management,java.naming,java.net.http,java.scripting,java.instrument,jdk.crypto.ec,jdk.zipfs,jdk.unsupported"

& $JpackageCmd.Source `
    --type app-image `
    --name $AppName `
    --input $InputDir `
    --main-jar automation.jar `
    --main-class indus.runner.AutomationMain `
    --dest $DestDir `
    --app-version $AppVersion `
    --vendor "Indus Towers Automation" `
    --description "Indus Towers ESH Training Portal Portable Automation" `
    --win-console `
    --add-modules $Modules `
    --java-options '-Dapp.home=$APPDIR\..' `
    --java-options '-Dfile.encoding=UTF-8'

if ($LASTEXITCODE -ne 0) {
    throw "jpackage failed with exit code $LASTEXITCODE"
}

# 5. Prepare portable runtime directories & external config overrides
Write-Host "[5/5] Preparing config, logs, screenshots, and reports folders..."
$ConfigOut = Join-Path $AppDir "config"
$TestDataOut = Join-Path $ConfigOut "testdata"
New-Item -ItemType Directory -Path $TestDataOut -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $AppDir "logs") -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $AppDir "screenshots") -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $AppDir "reports") -Force | Out-Null

$SrcTestData = Join-Path $RepoRoot "src\main\resources\testdata"
if (Test-Path $SrcTestData) {
    Copy-Item (Join-Path $SrcTestData "*") $TestDataOut -Recurse -Force
    # Also place GlobalData.properties and config.properties directly in config/ for easy editing
    $GlobalProps = Join-Path $SrcTestData "GlobalData.properties"
    $AppProps = Join-Path $SrcTestData "config.properties"
    if (Test-Path $GlobalProps) { Copy-Item $GlobalProps $ConfigOut -Force }
    if (Test-Path $AppProps) { Copy-Item $AppProps $ConfigOut -Force }
}

$ReadmeSrc = Join-Path $ScriptDir "README-DEPLOYMENT.md"
if (Test-Path $ReadmeSrc) {
    Copy-Item $ReadmeSrc (Join-Path $AppDir "README.md") -Force
}

$ZipPath = Join-Path $DestDir "$AppName-win64-$AppVersion.zip"
if (-not $NoZip) {
    if (Test-Path $ZipPath) { Remove-Item $ZipPath -Force }
    Write-Host "Creating distribution archive: $ZipPath"
    Compress-Archive -Path $AppDir -DestinationPath $ZipPath -CompressionLevel Optimal
}

Write-Host ""
Write-Host "========================================================================" -ForegroundColor Green
Write-Host "  Portable Build Complete!" -ForegroundColor Green
Write-Host "  Folder : $AppDir" -ForegroundColor Green
Write-Host "  EXE    : $(Join-Path $AppDir "$AppName.exe")" -ForegroundColor Green
if (-not $NoZip) {
    Write-Host "  ZIP    : $ZipPath" -ForegroundColor Green
}
Write-Host "========================================================================" -ForegroundColor Green
