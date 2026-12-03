# Builds the submission zip the brief asks for: A2-username.zip
#
# The package holds the sources, the documentation and the dashboard, and leaves
# out the compiled classes, the git history and the files the program generates
# while it runs. Use:
#   tools\package.ps1

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$projectName = Split-Path -Leaf $projectRoot
$outputPath = Join-Path (Split-Path -Parent $projectRoot) "$projectName.zip"

# Compile first so a broken build is never packaged.
& (Join-Path $PSScriptRoot "build.ps1")

$staging = Join-Path ([System.IO.Path]::GetTempPath()) ("a2-package-" + [System.Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $staging | Out-Null

try {
    foreach ($item in @("src", "docs", "tools", "web-demo", "README.md", ".gitignore")) {
        $source = Join-Path $projectRoot $item
        if (Test-Path $source) {
            Copy-Item -Path $source -Destination $staging -Recurse -Force
        }
    }

    if (Test-Path $outputPath) {
        Remove-Item -Path $outputPath -Force
    }
    Compress-Archive -Path (Join-Path $staging "*") -DestinationPath $outputPath -CompressionLevel Optimal
    Write-Host "Packaged $projectName as $outputPath"
}
finally {
    Remove-Item -Path $staging -Recurse -Force -ErrorAction SilentlyContinue
}
