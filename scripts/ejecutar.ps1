$ErrorActionPreference = "Stop"

# Este script compila el proyecto y ejecuta la aplicacion principal.
$projectRoot = Split-Path $PSScriptRoot -Parent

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

# Primero se compila para asegurarse de tener clases actualizadas.
& (Join-Path $PSScriptRoot "compilar.ps1")

# Luego se ejecuta la clase principal del menu.
& $java -cp (Join-Path $projectRoot "out\main") tp.progra2.logistica.app.LogiUadeApp

if ($LASTEXITCODE -ne 0) {
    throw "La ejecucion de la aplicacion fallo."
}
