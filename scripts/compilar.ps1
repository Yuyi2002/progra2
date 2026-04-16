$ErrorActionPreference = "Stop"

# Este script compila el codigo principal y, si existe el jar de JUnit, tambien compila los tests.
$projectRoot = Split-Path $PSScriptRoot -Parent
$mainSrc = Join-Path $projectRoot "src\main\java"
$testSrc = Join-Path $projectRoot "src\test\java"
$outMain = Join-Path $projectRoot "out\main"
$outTest = Join-Path $projectRoot "out\test"
$junitJar = Join-Path $projectRoot "lib\junit-platform-console-standalone.jar"

function Resolve-JavaTool([string]$toolName) {
    $command = Get-Command $toolName -ErrorAction SilentlyContinue

    if ($command) {
        return $command.Source
    }

    $candidate = Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Recurse -Filter $toolName -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending |
        Select-Object -First 1 -ExpandProperty FullName

    if ($candidate) {
        return $candidate
    }

    throw "No se encontro la herramienta $toolName."
}

$javac = Resolve-JavaTool "javac.exe"

# Se crean las carpetas de salida si todavia no existen.
New-Item -ItemType Directory -Force -Path $outMain | Out-Null
New-Item -ItemType Directory -Force -Path $outTest | Out-Null

# Se obtienen todos los archivos Java del codigo principal.
$mainFiles = Get-ChildItem -Path $mainSrc -Recurse -Filter *.java | ForEach-Object { $_.FullName }

# Si no hay archivos fuente, se corta porque el proyecto estaria incompleto.
if ($mainFiles.Count -eq 0) {
    throw "No se encontraron archivos Java en src/main/java."
}

# Se compila el codigo principal.
& $javac -encoding UTF-8 -d $outMain @mainFiles

if ($LASTEXITCODE -ne 0) {
    throw "La compilacion del codigo principal fallo."
}

# Si existe el jar de JUnit, tambien se compilan los tests.
if (Test-Path $junitJar) {
    $testFiles = Get-ChildItem -Path $testSrc -Recurse -Filter *.java | ForEach-Object { $_.FullName }

    if ($testFiles.Count -gt 0) {
        & $javac -encoding UTF-8 -cp "$outMain;$junitJar" -d $outTest @testFiles

        if ($LASTEXITCODE -ne 0) {
            throw "La compilacion de las pruebas fallo."
        }
    }
}

Write-Host "Compilacion finalizada."
