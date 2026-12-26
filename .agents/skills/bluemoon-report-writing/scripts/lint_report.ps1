<#
.SYNOPSIS
    Automated style, Pandoc-LaTeX, and privacy linter for BlueMoon final report Markdown files.
.DESCRIPTION
    Checks Markdown files under docs/04_final_report/ against the bluemoon-report-writing skill rules.
    Reports ERROR (hard violations) and WARN (style advisories).
.PARAMETER Path
    Path to a single .md file or a directory containing .md files.
.PARAMETER Strict
    If specified, exit with code 1 when any WARN is found (default exits 1 only on ERROR).
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$Path,

    [switch]$Strict
)

$ErrorActionPreference = 'Stop'

if (-not (Test-Path -LiteralPath $Path)) {
    Write-Error "Path not found: $Path"
    exit 2
}

$item = Get-Item -LiteralPath $Path
if ($item.PSIsContainer) {
    $files = Get-ChildItem -LiteralPath $Path -Filter '*.md' -Recurse |
        Where-Object {
            $_.Name -notin @('README.md', 'AGENTS.md', '_toc.md', '_begin.md', '00_so_ma_dinh_danh.md')
        } |
        Sort-Object FullName
} else {
    $files = @($item)
}

if ($files.Count -eq 0) {
    Write-Host "No target report Markdown files found at: $Path"
    exit 0
}

# Files where repo paths in prose are allowed (Ch7 source mapping, Ch9 install/setup, appendices)
$pathAllowedPattern = '(^|\\|/)(07[a-d]_|09[a-c]_|pl_)'

$findings = New-Object System.Collections.ArrayList

function Add-Finding {
    param(
        [string]$Severity,
        [string]$Rule,
        [string]$File,
        [int]$Line,
        [string]$Message
    )
    [void]$findings.Add([PSCustomObject]@{
        Severity = $Severity
        Rule     = $Rule
        File     = $File
        Line     = $Line
        Message  = $Message
    })
}

# Precompiled regex patterns
$rxSecret = [regex]'password\s*=|secret\s*=|token\s*=|PRIVATE KEY|jdbc:postgresql://[^l]'
$rxCccd = [regex]'(?<![0-9A-Za-z_-])\d{12}(?![0-9A-Za-z_-])'
$rxPlaceholderImg = [regex]'placeholder\.png'
$rxPlaceholderTxt = [regex]'\[(?:t\u00EAn\s|m\u00E3\b|\u0111i\u1EC1n\s|nh\u1EADp\s|ghi\s|TODO\b|TBD\b)[^\]]*\]'
$rxHardcodedHeading = [regex]'^#{1,6}\s+\d+[\.\)]'
$rxHardcodedRef = [regex]'(?<!\\)\b(?:B\u1EA3ng|H\u00ECnh)\s+\d+(?:\.\d+)?'
# Emoji / dingbat / pictograph characters (BMP symbols + UTF-16 surrogate pairs U+1F000..U+1FAFF)
$rxEmoji = [regex]'([\u2600-\u27BF]|[\uD83C-\uD83E][\uDC00-\uDFFF])'
$rxNestedParen = [regex]'\([^()]*\([^()]*\)[^()]*\)'
$rxMdLink = [regex]'!?\[[^\]]*\]\([^)]*\)'
$rxParenGroup = [regex]'\(([^()]+)\)'
$rxBacktickSpan = [regex]'`([^`]+)`'
$rxVnDiacritic = [regex]'[\u00C0-\u00FF\u0102-\u0103\u0110-\u0111\u0128-\u0129\u0168-\u0169\u01A0-\u01B0\u1EA0-\u1EF9]'
$rxRepoPath = [regex]'(?:docs|src|database|chapters|appendices)/[A-Za-z0-9_./-]+|\b[A-Za-z0-9_-]+\.(?:java|sql|md|html|ps1|yaml|yml|xml)\b'
$rxEmDash = [regex]'\u2014'
$rxBoldSpan = [regex]'\*\*[^*]+\*\*'
$rxVnDotMoney = [regex]'\b\d{1,3}(?:\.\d{3})+\s*(?:VN\u0110|VND|\u0111\u1ED3ng)\b'

foreach ($f in $files) {
    $lines = [System.IO.File]::ReadAllLines($f.FullName, [System.Text.Encoding]::UTF8)
    $inHtmlComment = $false
    $inCodeBlock = $false
    $allowFilePaths = ($f.FullName -match $pathAllowedPattern)

    for ($i = 0; $i -lt $lines.Count; $i++) {
        $lineNum = $i + 1
        $raw = $lines[$i]
        $trimmed = $raw.Trim()

        # Always check secrets & 12-digit CCCD everywhere (even in comments/code blocks)
        if ($rxSecret.IsMatch($raw)) {
            Add-Finding 'ERROR' 'ERR-SECRET' $f.Name $lineNum 'Potential credential or non-localhost DB URL detected.'
        }
        if ($rxCccd.IsMatch($raw)) {
            Add-Finding 'ERROR' 'ERR-CCCD' $f.Name $lineNum '12-digit numeric sequence detected (verify it is not a real CCCD per Decree 13/2023).'
        }

        # Track fenced code blocks
        if ($trimmed -match '^```') {
            $inCodeBlock = -not $inCodeBlock
            continue
        }
        if ($inCodeBlock) {
            continue
        }

        # Track HTML comments (single-line or multi-line)
        if ($inHtmlComment) {
            if ($raw -match '-->') {
                $inHtmlComment = $false
            }
            continue
        }
        if ($trimmed -match '^<!--') {
            if ($raw -notmatch '-->') {
                $inHtmlComment = $true
            }
            continue
        }

        # Strip inline HTML comments for remaining checks
        $line = [regex]::Replace($raw, '<!--.*?-->', '')
        $lineTrim = $line.Trim()
        if ($lineTrim.Length -eq 0) {
            continue
        }

        $isHeading = ($lineTrim -match '^#{1,6}\s+')
        $isTableRow = ($lineTrim.StartsWith('|'))
        $isCaption = ($lineTrim.StartsWith(': '))
        $isImage = ($lineTrim -match '^!\[')

        # --- HARD ERRORS ---
        if ($rxPlaceholderImg.IsMatch($line)) {
            Add-Finding 'ERROR' 'ERR-PLACEHOLDER-IMG' $f.Name $lineNum 'Unreplaced placeholder.png image reference.'
        }
        if ($rxPlaceholderTxt.IsMatch($line)) {
            Add-Finding 'ERROR' 'ERR-PLACEHOLDER-TXT' $f.Name $lineNum 'Unfilled template bracket placeholder detected.'
        }
        if ($isHeading -and $rxHardcodedHeading.IsMatch($lineTrim)) {
            Add-Finding 'ERROR' 'ERR-HARDCODED-HEADING' $f.Name $lineNum 'Manual section/chapter number in Markdown heading (let LaTeX auto-number).'
        }
        if (-not $isHeading -and $rxHardcodedRef.IsMatch($line)) {
            Add-Finding 'ERROR' 'ERR-HARDCODED-REF' $f.Name $lineNum 'Hardcoded table/figure number (use Bang \ref{tbl:...} or Hinh \ref{fig:...}).'
        }
        if ($rxEmoji.IsMatch($line)) {
            Add-Finding 'ERROR' 'ERR-EMOJI' $f.Name $lineNum 'Emoji or decorative symbol detected in report content.'
        }

        # --- STYLE WARNINGS ---
        # Strip markdown links/images before inspecting parentheses
        $noLinks = $rxMdLink.Replace($line, '')

        if ($rxNestedParen.IsMatch($noLinks)) {
            Add-Finding 'WARN' 'WARN-NESTED-PAREN' $f.Name $lineNum 'Nested parentheses detected; simplify or split sentence.'
        }

        $parenMatches = $rxParenGroup.Matches($noLinks)
        foreach ($pm in $parenMatches) {
            $inner = $pm.Groups[1].Value.Trim()
            if ($inner.Length -gt 75) {
                Add-Finding 'WARN' 'WARN-LONG-PAREN' $f.Name $lineNum ("Long parenthetical clause ($($inner.Length) chars); consider splitting into a sentence.")
            }
        }
        if (-not $isTableRow -and -not $isHeading -and $parenMatches.Count -gt 2) {
            Add-Finding 'WARN' 'WARN-MANY-PARENS' $f.Name $lineNum ("$($parenMatches.Count) parenthetical groups on one line; reduce careless parentheses.")
        }

        # Backticks containing Vietnamese diacritics (misuse of monospace Consolas font)
        foreach ($bm in $rxBacktickSpan.Matches($line)) {
            $innerBt = $bm.Groups[1].Value
            if ($rxVnDiacritic.IsMatch($innerBt)) {
                Add-Finding 'WARN' 'WARN-VN-BACKTICK' $f.Name $lineNum ("Vietnamese text inside backticks (``$innerBt``) switches PDF font to Consolas.")
            }
        }

        # Repo file paths in prose outside Ch7/Ch9/appendices and outside tables/images
        if (-not $allowFilePaths -and -not $isTableRow -and -not $isImage -and -not $isCaption) {
            if ($rxRepoPath.IsMatch($noLinks)) {
                Add-Finding 'WARN' 'WARN-FILEPATH-PROSE' $f.Name $lineNum 'Repository file path or file extension cited in prose; use natural document/component name.'
            }
        }

        # Em-dash overuse in prose
        if (-not $isHeading -and -not $isCaption -and -not $isTableRow -and $rxEmDash.IsMatch($line)) {
            Add-Finding 'WARN' 'WARN-EMDASH' $f.Name $lineNum 'Em-dash (U+2014) used in prose; prefer commas, semicolons, or shorter sentences.'
        }

        # Excessive bold spans on one prose line
        if (-not $isTableRow -and -not $isHeading) {
            $boldCount = $rxBoldSpan.Matches($line).Count
            if ($boldCount -gt 3) {
                Add-Finding 'WARN' 'WARN-EXCESSIVE-BOLD' $f.Name $lineNum ("$boldCount bold spans on one line; avoid excessive bolding.")
            }
        }

        # Currency formatting check (project standard: comma thousands separator synced with UI, e.g., 7,000 VNĐ)
        if ($rxVnDotMoney.IsMatch($line)) {
            Add-Finding 'WARN' 'WARN-MONEY-FORMAT' $f.Name $lineNum 'Dot thousands separator in currency detected; sync with project UI comma format (e.g., 7,000 VND).'
        }
    }
}

$errorCount = @($findings | Where-Object { $_.Severity -eq 'ERROR' }).Count
$warnCount = @($findings | Where-Object { $_.Severity -eq 'WARN' }).Count

if ($findings.Count -eq 0) {
    Write-Host "PASS: Checked $($files.Count) file(s) - 0 errors, 0 warnings."
    exit 0
}

foreach ($itemFinding in $findings) {
    Write-Host ("[{0}] {1}:{2} ({3}) {4}" -f $itemFinding.Severity, $itemFinding.File, $itemFinding.Line, $itemFinding.Rule, $itemFinding.Message)
}

Write-Host ""
Write-Host ("Summary: Checked {0} file(s) - Errors: {1}, Warnings: {2}" -f $files.Count, $errorCount, $warnCount)

if ($errorCount -gt 0 -or ($Strict -and $warnCount -gt 0)) {
    exit 1
}
exit 0
