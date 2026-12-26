<#
.SYNOPSIS
    Build BlueMoon final report PDF (docs/04_final_report/build/bao_cao.pdf) with modular LaTeX + SyncTeX.
.PARAMETER Quick
    Run XeLaTeX 1 pass instead of 2 passes (faster draft preview).
.PARAMETER OnlyTex
    Skip Markdown -> LaTeX sync and compile existing build/bao_cao.tex + build/tex/*.tex directly.
.PARAMETER ForceSync
    Force re-convert all Markdown files into build/tex/ (backs up hand-edited .tex files to *.tex.bak).
#>
param(
    [switch]$Quick,
    [switch]$OnlyTex,
    [switch]$ForceSync
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# Ensure freshly installed Pandoc & MiKTeX are visible in current PATH
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

if (-not (Get-Command xelatex -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay xelatex/MiKTeX."
}

if (-not $OnlyTex) {
    Write-Host "1/2 Dang dong bo Markdown -> LaTeX modular (sync_tex.ps1)..."
    & (Join-Path $PSScriptRoot 'sync_tex.ps1') -Force:$ForceSync
    if ($LASTEXITCODE -ne 0) {
        throw "sync_tex.ps1 dung do co xung dot 3-way merge. Hay xu ly xung dot trong build/tex/ roi chay lai .\build.ps1 -OnlyTex"
    }
} else {
    Write-Host "1/2 Bo qua dong bo Markdown (-OnlyTex), dung truc tiep build/bao_cao.tex..."
}

$passes = if ($Quick) { 1 } else { 2 }
Write-Host "2/2 Dang bien dich LaTeX -> PDF (xelatex -synctex=1 x$passes)..."

Push-Location (Join-Path $PSScriptRoot 'build')
try {
    for ($pass = 1; $pass -le $passes; $pass++) {
        Write-Host "    - Luot bien dich $pass/$passes..."
        & xelatex -synctex=1 -interaction=nonstopmode -halt-on-error bao_cao.tex | Out-Null
        if ($LASTEXITCODE -ne 0) {
            throw "xelatex failed on pass $pass (exit code $LASTEXITCODE). Xem build/bao_cao.log"
        }
    }
} finally {
    Pop-Location
}

Write-Host "OK: build/bao_cao.pdf (SyncTeX: build/bao_cao.synctex.gz)"
