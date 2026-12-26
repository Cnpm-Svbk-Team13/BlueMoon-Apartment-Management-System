<#
.SYNOPSIS
    Build standalone BlueMoon Installation & User Guide PDF
    (docs/04_final_report/build/huong_dan_cai_dat_va_su_dung.pdf)
    from docs/03_operations_and_guides/USER_GUIDE_V1.md.
.PARAMETER Quick
    Run XeLaTeX 1 pass instead of 2 passes (faster draft preview).
#>
param(
    [switch]$Quick
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# Ensure freshly installed Pandoc & MiKTeX are visible in current PATH
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

if (-not (Get-Command pandoc -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay pandoc. Hay cai dat: winget install --id JohnMacFarlane.Pandoc -e"
}
if (-not (Get-Command xelatex -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay xelatex/MiKTeX."
}

$GuideSource = Resolve-Path (Join-Path $PSScriptRoot '..\03_operations_and_guides\USER_GUIDE_V1.md')
$BuildDir    = Join-Path $PSScriptRoot 'build'
$TexOut      = Join-Path $BuildDir 'huong_dan_cai_dat_va_su_dung.tex'

New-Item -ItemType Directory -Force -Path $BuildDir | Out-Null

Write-Host "1/2 Dang chuyen USER_GUIDE_V1.md -> LaTeX (pandoc)..."
& pandoc $GuideSource `
    --from markdown `
    --to latex `
    --standalone `
    --template (Join-Path $PSScriptRoot 'latex\template_guide.tex') `
    --metadata-file (Join-Path $PSScriptRoot 'latex\metadata.yaml') `
    --lua-filter (Join-Path $PSScriptRoot 'latex\fix-img-path.lua') `
    --lua-filter (Join-Path $PSScriptRoot 'latex\table-layout.lua') `
    --top-level-division=chapter `
    --syntax-highlighting=none `
    --resource-path ".;figures" `
    -o $TexOut
if ($LASTEXITCODE -ne 0) {
    throw "pandoc failed on USER_GUIDE_V1.md (exit code $LASTEXITCODE)"
}

$passes = if ($Quick) { 1 } else { 2 }
Write-Host "2/2 Dang bien dich LaTeX -> PDF (xelatex x$passes)..."

Push-Location $BuildDir
try {
    for ($pass = 1; $pass -le $passes; $pass++) {
        Write-Host "    - Luot bien dich $pass/$passes..."
        & xelatex -interaction=nonstopmode -halt-on-error huong_dan_cai_dat_va_su_dung.tex | Out-Null
        if ($LASTEXITCODE -ne 0) {
            throw "xelatex failed on pass $pass (exit code $LASTEXITCODE). Xem build/huong_dan_cai_dat_va_su_dung.log"
        }
    }
} finally {
    Pop-Location
}

Write-Host "OK: build/huong_dan_cai_dat_va_su_dung.pdf"
