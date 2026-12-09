$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "=== NEXUS DEFENSE: COMPILE ===" -ForegroundColor Cyan
$sources = Get-ChildItem -Path ".\src" -Filter "*.java" -Recurse |
    ForEach-Object { $_.FullName }

if (-not (Test-Path ".\out")) {
    New-Item -ItemType Directory -Path ".\out" | Out-Null
}

& javac -encoding UTF-8 -cp "lib/*" -d out $sources
if ($LASTEXITCODE -ne 0) {
    Write-Host "Compile gagal. Periksa pesan error di atas." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "Compile berhasil. Menjalankan NEXUS DEFENSE..." -ForegroundColor Green
& java -cp "out;lib/*" Main
