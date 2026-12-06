$ErrorActionPreference = "Stop"

$wbDir = $PSScriptRoot
$javaRoot = Split-Path -Parent $wbDir
$progressPath = Join-Path $javaRoot "PROGRESS.md"
$knowledgePath = Join-Path $wbDir "knowledge.json"
$examsPath = Join-Path $wbDir "exams.json"
$templatePath = Join-Path $wbDir "template.html"
$browserIndexPath = Join-Path $wbDir "index.html"

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)

# 1. Parse PROGRESS.md
$mdText = [System.IO.File]::ReadAllText($progressPath, [System.Text.Encoding]::UTF8)
$mdLines = $mdText -split "`r?`n"

$weeks = New-Object System.Collections.ArrayList
$curWeek = $null
$totalDone = 0
$totalAll = 0

foreach ($line in $mdLines) {
    if ($line -match '^##\s+(W\d+)\s+(.+)$') {
        if ($null -ne $curWeek) {
            [void]$weeks.Add($curWeek)
        }
        $curWeek = [ordered]@{
            id    = $matches[1].Trim()
            name  = $matches[2].Trim()
            items = New-Object System.Collections.ArrayList
        }
    }
    elseif ($null -ne $curWeek -and $line -match '^-\s+\[([ xX])\]\s+(.+)$') {
        $isDone = ($matches[1].ToLower() -eq 'x')
        $totalAll++
        if ($isDone) { $totalDone++ }
        [void]$curWeek.items.Add([ordered]@{
            done = $isDone
            text = $matches[2].Trim()
        })
    }
}
if ($null -ne $curWeek) {
    [void]$weeks.Add($curWeek)
}

# 2. Parse knowledge.json
$topicsList = @()
if (Test-Path $knowledgePath) {
    $knRaw = [System.IO.File]::ReadAllText($knowledgePath, [System.Text.Encoding]::UTF8)
    if ($knRaw.Trim().Length -gt 0) {
        $parsedKn = $knRaw | ConvertFrom-Json
        if ($null -ne $parsedKn -and $null -ne $parsedKn.topics) {
            $topicsList = @($parsedKn.topics)
        }
    }
}

# 3. Parse exams.json
$examsList = @()
if (Test-Path $examsPath) {
    $examsRaw = [System.IO.File]::ReadAllText($examsPath, [System.Text.Encoding]::UTF8)
    if ($examsRaw.Trim().Length -gt 0) {
        $parsedExams = $examsRaw | ConvertFrom-Json
        if ($null -ne $parsedExams -and $null -ne $parsedExams.exams) {
            $examsList = @($parsedExams.exams)
        }
    }
}

# 4. Serialize payload safely (avoid PowerShell 5.1 single-item array unwrapping)
$weeksJsonItems = foreach ($w in $weeks) {
    $w | ConvertTo-Json -Depth 6 -Compress
}
$weeksJson = "[" + ($weeksJsonItems -join ",") + "]"

$topicsJsonItems = foreach ($t in $topicsList) {
    $t | ConvertTo-Json -Depth 10 -Compress
}
$topicsJson = "[" + ($topicsJsonItems -join ",") + "]"

$examsJsonItems = foreach ($ex in $examsList) {
    $ex | ConvertTo-Json -Depth 10 -Compress
}
$examsJson = "[" + ($examsJsonItems -join ",") + "]"

$updatedAt = (Get-Date).ToString("yyyy-MM-dd HH:mm")
$payloadJson = "{`"updatedAt`":`"$updatedAt`",`"weeks`":$weeksJson,`"topics`":$topicsJson,`"exams`":$examsJson}"

$dataBlock = "/*__WORKBENCH_DATA_START__*/`n  const WORKBENCH_DATA = $payloadJson;`n  /*__WORKBENCH_DATA_END__*/"

$templateHtml = [System.IO.File]::ReadAllText($templatePath, [System.Text.Encoding]::UTF8)
$agyHtml = [regex]::Replace(
    $templateHtml,
    '/\*__WORKBENCH_DATA_START__\*/[\s\S]*?/\*__WORKBENCH_DATA_END__\*/',
    [System.Text.RegularExpressions.MatchEvaluator]{ param($m) $dataBlock }
)

# 5. Write standalone browser version (with light/dark CSS variable defaults)
$browserFallbackStyle = @'
<style id="browser-fallback">
    :root {
      --background: #f8fafc;
      --card: #ffffff;
      --secondary: #f1f5f9;
      --border: #e2e8f0;
      --card-border: #e2e8f0;
      --foreground: #0f172a;
      --muted-foreground: #64748b;
      --placeholder: #94a3b8;
      --code-foreground: #334155;
      --primary: #2563eb;
      --primary-foreground: #ffffff;
      --success: #16a34a;
      --warning: #d97706;
      --error: #dc2626;
    }
    @media (prefers-color-scheme: dark) {
      :root {
        --background: #0b0f19;
        --card: #111827;
        --secondary: #1e293b;
        --border: #1f2937;
        --card-border: #1f2937;
        --foreground: #f1f5f9;
        --muted-foreground: #94a3b8;
        --placeholder: #64748b;
        --code-foreground: #e2e8f0;
        --primary: #3b82f6;
        --primary-foreground: #ffffff;
        --success: #22c55e;
        --warning: #f59e0b;
        --error: #ef4444;
      }
    }
  </style>
'@

$browserHtml = $agyHtml.Replace('<!--__BROWSER_FALLBACK_STYLE__-->', $browserFallbackStyle)
[System.IO.File]::WriteAllText($browserIndexPath, $browserHtml, $utf8NoBom)

# 6. Write Antigravity artifact version(s) dynamically under current user's brain dir
try {
    $cleanAgyHtml = $agyHtml.Replace('<!--__BROWSER_FALLBACK_STYLE__-->', '')
    $brainRoot = Join-Path $env:USERPROFILE ".gemini\antigravity\brain"
    if (Test-Path $brainRoot) {
        $targets = Get-ChildItem $brainRoot -Filter "workbench.html" -Recurse -Depth 2 -ErrorAction SilentlyContinue
        foreach ($t in $targets) {
            [System.IO.File]::WriteAllText($t.FullName, $cleanAgyHtml, $utf8NoBom)
        }
    }
}
catch {
    Write-Warning "Skipped AGY artifact write (sandbox or permission): $($_.Exception.Message)"
}

Write-Output "Synced workbench: $totalDone/$totalAll tasks, $($topicsList.Count) topics, $($examsList.Count) exams."
