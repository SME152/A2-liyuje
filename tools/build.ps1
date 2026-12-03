# Compiles every Java source file into out\ and optionally runs the program.
# Usage:
#   tools\build.ps1          compile only
#   tools\build.ps1 -Run     compile and run

param(
    [switch]$Run
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location $projectRoot
try {
    $javac = "javac"
    $java = "java"
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\javac.exe"
        if (Test-Path $candidate) {
            $javac = $candidate
            $java = Join-Path $env:JAVA_HOME "bin\java.exe"
        }
    }

    $sources = Get-ChildItem -Path "src\*.java"
    if (-not $sources -or $sources.Count -eq 0) {
        throw "No Java sources found in src\."
    }

    New-Item -ItemType Directory -Force -Path "out" | Out-Null
    & $javac -encoding UTF-8 -d out $sources.FullName
    if ($LASTEXITCODE -ne 0) {
        throw "Compilation failed."
    }
    Write-Host "Compiled $($sources.Count) source files into out\."

    if ($Run) {
        Write-Host "Running AssignmentTwo..."
        & $java -cp out AssignmentTwo
    }
}
finally {
    Pop-Location
}
