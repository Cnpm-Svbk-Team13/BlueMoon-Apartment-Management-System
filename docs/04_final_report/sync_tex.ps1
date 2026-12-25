<#
.SYNOPSIS
    Smart incremental Markdown -> modular LaTeX synchronizer with 3-Way Merge (git merge-file) and SyncTeX support.
.DESCRIPTION
    Converts each .md listed in manifest.txt into an individual .tex file under build/tex/
    and generates build/bao_cao.tex referencing all subfiles via \input{...}.
    Preserves manual LaTeX edits in build/tex/ by performing automatic 3-way merges via `git merge-file`
    using ancestor snapshots stored in build/.sync_base/.
.PARAMETER Force
    Re-convert all Markdown files into build/tex/ (backs up hand-edited .tex files to *.tex.bak first).
.PARAMETER Watch
    Continuously watch chapters/, appendices/, references.md, latex/, and manifest.txt and sync changes automatically.
.PARAMETER InstallHook
    Install (or idempotently append) a local Git post-merge hook in .git/hooks/post-merge to auto-sync after `git pull`.
.PARAMETER Quiet
    Suppress per-file skip/update chatter (still prints merges, conflicts, and summary).
#>
param(
    [switch]$Force,
    [switch]$Watch,
    [switch]$InstallHook,
    [switch]$Quiet
)

$ErrorActionPreference = 'Stop'
$ReportRoot = $PSScriptRoot
Set-Location $ReportRoot

# Ensure Pandoc & Git & MiKTeX are visible in PATH
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

# Guard against PowerShell 7 (pwsh) PSModulePath shadowing Windows PowerShell 5.1 built-in modules
if ($PSVersionTable.PSEdition -eq 'Desktop' -and $env:PSModulePath) {
    $cleanModules = ($env:PSModulePath -split ';') | Where-Object {
        $_ -and ($_ -notmatch '(?i)\\PowerShell\\Modules\\?$') -and ($_ -notmatch '(?i)WindowsApps\\Microsoft\.PowerShell')
    }
    $env:PSModulePath = ($cleanModules -join ';')
}

if (-not (Get-Command pandoc -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay pandoc. Hay cai dat: winget install --id JohnMacFarlane.Pandoc -e"
}
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay git (can thiet cho 3-Way Merge)."
}

$Utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$BuildDir = Join-Path $ReportRoot 'build'
$TexDir = Join-Path $BuildDir 'tex'
$BaseDir = Join-Path $BuildDir '.sync_base'
$ManifestJsonPath = Join-Path $BuildDir '.sync_manifest.json'
$ManifestListPath = Join-Path $ReportRoot 'manifest.txt'
$TemplatePath = Join-Path $ReportRoot 'latex\template.tex'
$CoverPath = Join-Path $ReportRoot 'latex\cover.tex'
$MetadataPath = Join-Path $ReportRoot 'latex\metadata.yaml'
$LuaFilterPath = Join-Path $ReportRoot 'latex\fix-img-path.lua'
$TableLayoutLuaPath = Join-Path $ReportRoot 'latex\table-layout.lua'

function Get-FileSha256 {
    param([string]$FilePath)
    $sha = [System.Security.Cryptography.SHA256]::Create()
    $stream = [System.IO.File]::OpenRead($FilePath)
    try {
        $hashBytes = $sha.ComputeHash($stream)
        return ([System.BitConverter]::ToString($hashBytes) -replace '-', '').ToLowerInvariant()
    } finally {
        $stream.Dispose()
        $sha.Dispose()
    }
}

function Get-StringSha256 {
    param([string]$Text)
    $sha = [System.Security.Cryptography.SHA256]::Create()
    try {
        $bytes = $Utf8NoBom.GetBytes($Text)
        $hashBytes = $sha.ComputeHash($bytes)
        return ([System.BitConverter]::ToString($hashBytes) -replace '-', '').ToLowerInvariant()
    } finally {
        $sha.Dispose()
    }
}

function Ensure-ParentDir {
    param([string]$FilePath)
    $parent = Split-Path -Parent $FilePath
    if (-not (Test-Path -LiteralPath $parent)) {
        New-Item -ItemType Directory -Force -Path $parent | Out-Null
    }
}

function Get-TexRootComment {
    param([string]$RelTexUnderTexDir)
    # Example: "chapters/01_tong_quan.tex" sits at build/tex/chapters/ -> depth 2 -> "../../bao_cao.tex"
    # Example: "references.tex" or "_cover.tex" sits at build/tex/ -> depth 1 -> "../bao_cao.tex"
    $norm = $RelTexUnderTexDir -replace '\\', '/'
    $segments = ($norm.Split('/')).Count
    $ups = ('../' * $segments)
    return "% !TEX root = ${ups}bao_cao.tex"
}

function Read-ManifestFileList {
    if (-not (Test-Path -LiteralPath $ManifestListPath)) {
        throw "Khong tim thay $ManifestListPath"
    }
    $lines = [System.IO.File]::ReadAllLines($ManifestListPath, [System.Text.Encoding]::UTF8)
    $result = New-Object System.Collections.Generic.List[string]
    foreach ($l in $lines) {
        $t = $l.Trim()
        if ($t.Length -eq 0 -or $t.StartsWith('#')) { continue }
        $result.Add(($t -replace '\\', '/'))
    }
    return $result
}

function Load-SyncState {
    $table = @{}
    if (Test-Path -LiteralPath $ManifestJsonPath) {
        $raw = [System.IO.File]::ReadAllText($ManifestJsonPath, [System.Text.Encoding]::UTF8)
        if ($raw.Trim().Length -gt 0) {
            $obj = $raw | ConvertFrom-Json
            foreach ($prop in $obj.PSObject.Properties) {
                $table[$prop.Name] = @{
                    srcHash     = [string]$prop.Value.srcHash
                    baseTexHash = [string]$prop.Value.baseTexHash
                }
            }
        }
    }
    return $table
}

function Save-SyncState {
    param([hashtable]$State)
    Ensure-ParentDir $ManifestJsonPath
    $json = $State | ConvertTo-Json -Depth 4
    [System.IO.File]::WriteAllText($ManifestJsonPath, $json, $Utf8NoBom)
}

function Convert-MdToTexContent {
    param(
        [string]$SrcMdAbs,
        [string]$RelTexUnderTexDir
    )
    $tmpOut = [System.IO.Path]::GetTempFileName()
    try {
        & pandoc $SrcMdAbs `
            --from markdown `
            --to latex `
            --lua-filter $LuaFilterPath `
            --lua-filter $TableLayoutLuaPath `
            --top-level-division=chapter `
            --syntax-highlighting=none `
            -o $tmpOut
        if ($LASTEXITCODE -ne 0) {
            throw "pandoc failed on $SrcMdAbs (exit code $LASTEXITCODE)"
        }
        $body = [System.IO.File]::ReadAllText($tmpOut, [System.Text.Encoding]::UTF8)
        $header = Get-TexRootComment $RelTexUnderTexDir
        return "$header`n$body"
    } finally {
        if (Test-Path -LiteralPath $tmpOut) { Remove-Item -LiteralPath $tmpOut -Force }
    }
}

function Convert-CoverToTexContent {
    $tmpIn = [System.IO.Path]::GetTempFileName()
    $tmpOut = [System.IO.Path]::GetTempFileName()
    try {
        [System.IO.File]::WriteAllText($tmpIn, "", $Utf8NoBom)
        & pandoc $tmpIn `
            --from markdown `
            --to latex `
            --standalone `
            --template $CoverPath `
            --metadata-file $MetadataPath `
            -o $tmpOut
        if ($LASTEXITCODE -ne 0) {
            throw "pandoc failed rendering cover.tex (exit code $LASTEXITCODE)"
        }
        $body = [System.IO.File]::ReadAllText($tmpOut, [System.Text.Encoding]::UTF8)
        $header = Get-TexRootComment "_cover.tex"
        return "$header`n$body"
    } finally {
        if (Test-Path -LiteralPath $tmpIn) { Remove-Item -LiteralPath $tmpIn -Force }
        if (Test-Path -LiteralPath $tmpOut) { Remove-Item -LiteralPath $tmpOut -Force }
    }
}

function Sync-SingleItem {
    param(
        [string]$Key,
        [string]$SrcHash,
        [string]$WorkTexPath,
        [string]$BaseTexPath,
        [scriptblock]$GenerateTexContent,
        [hashtable]$State,
        [switch]$ForceOverwrite,
        [ref]$Counters
    )

    $workExists = Test-Path -LiteralPath $WorkTexPath
    $baseExists = Test-Path -LiteralPath $BaseTexPath
    $entry = $State[$Key]

    # Fast skip: source unchanged and working .tex exists
    if (-not $ForceOverwrite -and $workExists -and $entry -and ($entry.srcHash -eq $SrcHash)) {
        $Counters.Value.Skipped++
        return
    }

    $newContent = & $GenerateTexContent
    $tmpNewPath = [System.IO.Path]::GetTempFileName()
    try {
        [System.IO.File]::WriteAllText($tmpNewPath, $newContent, $Utf8NoBom)
        $newBaseHash = Get-FileSha256 $tmpNewPath

        $wasHandEdited = $false
        if ($workExists -and $baseExists) {
            $curWorkHash = Get-FileSha256 $WorkTexPath
            $oldBaseHash = Get-FileSha256 $BaseTexPath
            if ($curWorkHash -ne $oldBaseHash) {
                $wasHandEdited = $true
            }
        }

        Ensure-ParentDir $WorkTexPath
        Ensure-ParentDir $BaseTexPath

        if (-not $workExists -or -not $wasHandEdited) {
            Copy-Item -LiteralPath $tmpNewPath -Destination $WorkTexPath -Force
            Copy-Item -LiteralPath $tmpNewPath -Destination $BaseTexPath -Force
            $State[$Key] = @{ srcHash = $SrcHash; baseTexHash = $newBaseHash }
            $Counters.Value.Updated++
            if (-not $Quiet) {
                Write-Host "  [UPDATE] $Key"
            }
        } elseif ($ForceOverwrite) {
            $bakPath = "$WorkTexPath.bak"
            Copy-Item -LiteralPath $WorkTexPath -Destination $bakPath -Force
            Copy-Item -LiteralPath $tmpNewPath -Destination $WorkTexPath -Force
            Copy-Item -LiteralPath $tmpNewPath -Destination $BaseTexPath -Force
            $State[$Key] = @{ srcHash = $SrcHash; baseTexHash = $newBaseHash }
            $Counters.Value.Updated++
            Write-Host "  [FORCE+BAK] $Key (da luu ban cu tai $bakPath)" -ForegroundColor Yellow
        } else {
            # 3-Way Merge via git merge-file: preserve manual .tex edits while pulling in new .md content!
            $bakPath = "$WorkTexPath.bak"
            Copy-Item -LiteralPath $WorkTexPath -Destination $bakPath -Force

            $prevEap = $ErrorActionPreference
            $ErrorActionPreference = 'Continue'
            & git merge-file `
                -L "Ban_Tex_Son_Sua" `
                -L "Ban_Pandoc_Cu" `
                -L "Ban_MD_Moi_Pull" `
                $WorkTexPath $BaseTexPath $tmpNewPath 2>&1 | Out-Null
            $mergeExit = $LASTEXITCODE
            $ErrorActionPreference = $prevEap

            if ($mergeExit -eq 0) {
                # Clean 3-way merge: remove temporary backup and advance base
                Remove-Item -LiteralPath $bakPath -Force -ErrorAction SilentlyContinue
                Copy-Item -LiteralPath $tmpNewPath -Destination $BaseTexPath -Force
                $State[$Key] = @{ srcHash = $SrcHash; baseTexHash = $newBaseHash }
                $Counters.Value.Merged++
                Write-Host "  [MERGED] $Key -> 3-way merge sach, giu nguyen chinh sua .tex!" -ForegroundColor Green
            } elseif ($mergeExit -gt 0 -and $mergeExit -lt 128) {
                # Conflict markers inserted into WorkTexPath; keep .bak and advance base
                Copy-Item -LiteralPath $tmpNewPath -Destination $BaseTexPath -Force
                $State[$Key] = @{ srcHash = $SrcHash; baseTexHash = $newBaseHash }
                $Counters.Value.Conflicts++
                Write-Host "  [CONFLICT] $Key -> co $mergeExit vi tri trung dong! Backup: $bakPath" -ForegroundColor Red
                Write-Host "             Mo file $WorkTexPath trong VS Code de chon thay doi." -ForegroundColor Red
            } else {
                # Unexpected git merge-file error: restore from backup
                Copy-Item -LiteralPath $bakPath -Destination $WorkTexPath -Force
                throw "git merge-file loi ($mergeExit) tren $WorkTexPath (da khoi phuc tu backup)."
            }
        }
    } finally {
        if (Test-Path -LiteralPath $tmpNewPath) { Remove-Item -LiteralPath $tmpNewPath -Force }
    }
}

function Update-MainBaoCaoTex {
    param([System.Collections.Generic.List[string]]$MdList)

    $templateText = [System.IO.File]::ReadAllText($TemplatePath, [System.Text.Encoding]::UTF8)

    $inputLines = New-Object System.Collections.Generic.List[string]
    foreach ($relMd in $MdList) {
        $relTex = ($relMd -replace '\.md$', '.tex') -replace '\\', '/'
        $inputLines.Add("\input{tex/$relTex}")
    }
    $bodyBlock = $inputLines -join "`n"

    $mainText = $templateText.Replace('$cover.tex()$', '\input{tex/_cover.tex}').Replace('$body$', $bodyBlock)
    $headerComment = "% Auto-generated by sync_tex.ps1. Edit subfiles in build/tex/ or source .md files.`n"
    $finalText = $headerComment + $mainText

    $mainTexPath = Join-Path $BuildDir 'bao_cao.tex'
    Ensure-ParentDir $mainTexPath

    $shouldWrite = $true
    if (Test-Path -LiteralPath $mainTexPath) {
        $existing = [System.IO.File]::ReadAllText($mainTexPath, [System.Text.Encoding]::UTF8)
        if ($existing -eq $finalText) {
            $shouldWrite = $false
        }
    }
    if ($shouldWrite) {
        [System.IO.File]::WriteAllText($mainTexPath, $finalText, $Utf8NoBom)
        if (-not $Quiet) {
            Write-Host "  [MAIN] Da cap nhat build/bao_cao.tex ($($MdList.Count) file \input)"
        }
    }
}

function Invoke-SyncOnce {
    param([switch]$ForceRun)

    New-Item -ItemType Directory -Force -Path $BuildDir, $TexDir, $BaseDir | Out-Null

    $mdList = Read-ManifestFileList
    $state = Load-SyncState
    $counters = @{ Updated = 0; Merged = 0; Conflicts = 0; Skipped = 0 }

    # 1. Sync cover page (_cover.tex) from latex/cover.tex + latex/metadata.yaml
    $coverSrcHash = Get-StringSha256 ((Get-FileSha256 $CoverPath) + ':' + (Get-FileSha256 $MetadataPath))
    Sync-SingleItem `
        -Key '_cover' `
        -SrcHash $coverSrcHash `
        -WorkTexPath (Join-Path $TexDir '_cover.tex') `
        -BaseTexPath (Join-Path $BaseDir '_cover.tex') `
        -GenerateTexContent { Convert-CoverToTexContent } `
        -State $state `
        -ForceOverwrite:$ForceRun `
        -Counters ([ref]$counters)

    # 2. Sync each Markdown file in manifest.txt (include Lua filter hashes so layout changes auto-sync via 3-way merge)
    $luaComboHash = Get-StringSha256 ((Get-FileSha256 $LuaFilterPath) + ':' + (Get-FileSha256 $TableLayoutLuaPath))
    foreach ($relMd in $mdList) {
        $srcMdAbs = Join-Path $ReportRoot ($relMd -replace '/', '\')
        if (-not (Test-Path -LiteralPath $srcMdAbs)) {
            throw "Khong tim thay file trong manifest.txt: $relMd"
        }
        $relTexUnderTex = ($relMd -replace '\.md$', '.tex') -replace '\\', '/'
        $workTexPath = Join-Path $TexDir ($relTexUnderTex -replace '/', '\')
        $baseTexPath = Join-Path $BaseDir ($relTexUnderTex -replace '/', '\')
        $mdHash = Get-StringSha256 ((Get-FileSha256 $srcMdAbs) + ':' + $luaComboHash)

        $localSrc = $srcMdAbs
        $localRel = $relTexUnderTex
        Sync-SingleItem `
            -Key $relMd `
            -SrcHash $mdHash `
            -WorkTexPath $workTexPath `
            -BaseTexPath $baseTexPath `
            -GenerateTexContent { Convert-MdToTexContent -SrcMdAbs $localSrc -RelTexUnderTexDir $localRel } `
            -State $state `
            -ForceOverwrite:$ForceRun `
            -Counters ([ref]$counters)
    }

    # 3. Generate/update build/bao_cao.tex
    Update-MainBaoCaoTex -MdList $mdList

    # 4. Persist hash manifest
    Save-SyncState -State $state

    Write-Host ("Sync xong: {0} cap nhat, {1} 3-way merge, {2} xung dot, {3} giu nguyen." -f `
        $counters.Updated, $counters.Merged, $counters.Conflicts, $counters.Skipped)

    return $counters.Conflicts
}

function Install-GitPostMergeHook {
    $repoRoot = (& git rev-parse --show-toplevel).Trim()
    if (-not $repoRoot) {
        throw "Khong xac dinh duoc thu muc goc Git."
    }
    $hooksDir = Join-Path ($repoRoot -replace '/', '\') '.git\hooks'
    New-Item -ItemType Directory -Force -Path $hooksDir | Out-Null
    $hookPath = Join-Path $hooksDir 'post-merge'
    $marker = '# BLUEMOON_FINAL_REPORT_SYNC_TEX'

    $snippet = @"
$marker
if git diff-tree -r --name-only --no-commit-id ORIG_HEAD HEAD 2>/dev/null | grep -q "^docs/04_final_report/"; then
  echo "[post-merge] Phat hien cap nhat trong docs/04_final_report/ -> dang dong bo .md sang build/tex/..."
  env -u PSModulePath powershell.exe -NoProfile -ExecutionPolicy Bypass -File "docs/04_final_report/sync_tex.ps1" -Quiet
fi
"@

    if (Test-Path -LiteralPath $hookPath) {
        $existing = [System.IO.File]::ReadAllText($hookPath, [System.Text.Encoding]::UTF8)
        if ($existing -match [regex]::Escape($marker)) {
            Write-Host "Git hook post-merge da duoc cai san tai: $hookPath"
            return
        }
        $updated = $existing.TrimEnd() + "`n`n" + $snippet + "`n"
        [System.IO.File]::WriteAllText($hookPath, $updated, $Utf8NoBom)
    } else {
        $content = "#!/bin/sh`n`n" + $snippet + "`n"
        [System.IO.File]::WriteAllText($hookPath, $content, $Utf8NoBom)
    }
    Write-Host "Da cai Git hook post-merge thanh cong tai: $hookPath"
}

if ($InstallHook) {
    Install-GitPostMergeHook
    if (-not $Watch) {
        exit 0
    }
}

$conflicts = Invoke-SyncOnce -ForceRun:$Force

if ($Watch) {
    Write-Host ""
    Write-Host "Dang bat che do -Watch (theo doi chapters/, appendices/, references.md, latex/, manifest.txt). Nhan Ctrl+C de dung..." -ForegroundColor Cyan

    $watcher = New-Object System.IO.FileSystemWatcher
    $watcher.Path = $ReportRoot
    $watcher.IncludeSubdirectories = $true
    $watcher.NotifyFilter = [System.IO.NotifyFilters]'LastWrite, FileName, Size'
    $watcher.EnableRaisingEvents = $true

    $script:pendingSync = $false
    $script:lastEventTime = [DateTime]::MinValue

    $handler = {
        $fullPath = $Event.SourceEventArgs.FullPath
        if ($fullPath -match '[\\/]build[\\/]') { return }
        if ($fullPath -match '\.(md|yaml|tex|txt|lua)$') {
            $script:pendingSync = $true
            $script:lastEventTime = [DateTime]::UtcNow
        }
    }

    $subs = @(
        (Register-ObjectEvent $watcher Changed -Action $handler),
        (Register-ObjectEvent $watcher Created -Action $handler),
        (Register-ObjectEvent $watcher Renamed -Action $handler)
    )

    try {
        while ($true) {
            Start-Sleep -Milliseconds 250
            if ($script:pendingSync -and (([DateTime]::UtcNow - $script:lastEventTime).TotalMilliseconds -ge 450)) {
                $script:pendingSync = $false
                Write-Host ("[{0}] Phat hien thay doi -> dang dong bo..." -f (Get-Date -Format 'HH:mm:ss'))
                try {
                    [void](Invoke-SyncOnce)
                } catch {
                    Write-Host "Loi dong bo: $_" -ForegroundColor Red
                }
            }
        }
    } finally {
        foreach ($s in $subs) { Unregister-Event -SubscriptionId $s.Id -ErrorAction SilentlyContinue }
        $watcher.EnableRaisingEvents = $false
        $watcher.Dispose()
    }
}

if ($conflicts -gt 0) {
    exit 1
}
exit 0
