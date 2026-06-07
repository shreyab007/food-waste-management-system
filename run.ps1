# PowerShell Script to Setup, Compile, and Run the Food Waste Reduction System

$ErrorActionPreference = "Stop"

# Define project directories
$ProjectDir = $PSScriptRoot
$LibDir = Join-Path $ProjectDir "lib"
$BinDir = Join-Path $ProjectDir "bin"
$SrcDir = Join-Path $ProjectDir "src"

Write-Host "=== Food Waste Reduction and Donation Management System Setup ===" -ForegroundColor Cyan

# 1. Create directories if they do not exist
if (-not (Test-Path $LibDir)) {
    New-Item -ItemType Directory -Path $LibDir | Out-Null
    Write-Host "Created lib directory." -ForegroundColor Green
}
if (-not (Test-Path $BinDir)) {
    New-Item -ItemType Directory -Path $BinDir | Out-Null
    Write-Host "Created bin directory." -ForegroundColor Green
}

# 2. Download libraries if missing
$FlatLafJar = Join-Path $LibDir "flatlaf-3.4.1.jar"
$SqliteJar = Join-Path $LibDir "sqlite-jdbc-3.36.0.3.jar"

if (-not (Test-Path $FlatLafJar)) {
    Write-Host "Downloading FlatLaf Look & Feel library..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/formdev/flatlaf/3.4.1/flatlaf-3.4.1.jar" -OutFile $FlatLafJar
    Write-Host "FlatLaf downloaded successfully." -ForegroundColor Green
} else {
    Write-Host "FlatLaf library already present." -ForegroundColor Gray
}

if (-not (Test-Path $SqliteJar)) {
    Write-Host "Downloading SQLite JDBC driver..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar" -OutFile $SqliteJar
    Write-Host "SQLite JDBC driver downloaded successfully." -ForegroundColor Green
} else {
    Write-Host "SQLite JDBC driver already present." -ForegroundColor Gray
}

# 3. Find all Java source files
Write-Host "Locating Java source files..." -ForegroundColor Cyan
$JavaFiles = Get-ChildItem -Path $SrcDir -Filter *.java -Recurse | Resolve-Path | ForEach-Object { $_.ProviderPath }

if ($JavaFiles.Count -eq 0) {
    Write-Host "No Java source files found in src/." -ForegroundColor Red
    Exit 1
}

# 4. Compile Java source files
Write-Host "Compiling Java files..." -ForegroundColor Cyan
$Classpath = "$FlatLafJar;$SqliteJar"

# Clean bin directory
Remove-Item -Path "$BinDir\*" -Recurse -Force -ErrorAction SilentlyContinue

# Execute javac
$CompileCmd = "javac -cp `"$Classpath`" -d `"$BinDir`" " + ($JavaFiles -join " ")
Invoke-Expression $CompileCmd

Write-Host "Compilation completed successfully!" -ForegroundColor Green

# 5. Run the application
Write-Host "Launching application..." -ForegroundColor Cyan
$RunClasspath = "$BinDir;$FlatLafJar;$SqliteJar"
java -cp "$RunClasspath" com.foodwaste.Main

Write-Host "Application stopped." -ForegroundColor Cyan
