$ErrorActionPreference = "Stop"

# Este script compila el proyecto y ejecuta las pruebas con JUnit si el jar esta disponible.
$projectRoot = Split-Path $PSScriptRoot -Parent
$junitJar = Join-Path $projectRoot "lib\junit-platform-console-standalone.jar"
$outMain = Join-Path $projectRoot "out\main"
$outTest = Join-Path $projectRoot "out\test"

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

$java = Resolve-JavaTool "java.exe"

# Sin el jar standalone no se pueden correr los tests por consola.
if (-not (Test-Path $junitJar)) {
    throw "Falta lib\junit-platform-console-standalone.jar."
}

# Primero se compila codigo principal y tests.
& (Join-Path $PSScriptRoot "compilar.ps1")

# Luego se ejecuta el descubrimiento automatico de pruebas.
& $java -jar $junitJar --class-path "$outMain;$outTest" --scan-class-path

if ($LASTEXITCODE -ne 0) {
    throw "La ejecucion de las pruebas fallo."
}
