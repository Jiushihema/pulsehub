$ErrorActionPreference = "Stop"

function Find-GitExe {
    $cmd = Get-Command git -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $candidates = @(
        "C:\Program Files\Git\cmd\git.exe",
        "C:\Program Files\Git\bin\git.exe",
        "D:\Git\cmd\git.exe",
        "D:\Program Files\Git\cmd\git.exe",
        (Join-Path $env:LOCALAPPDATA "Programs\Git\cmd\git.exe")
    )
    foreach ($p in $candidates) {
        if (Test-Path $p) { return $p }
    }
    throw "未找到 git.exe，请先安装 Git 或将其加入 PATH。"
}

$javaRoot = $PSScriptRoot
$pulsehubDir = Join-Path $javaRoot "pulsehub"
$studyDir = Join-Path $pulsehubDir ".study"
$syncWbScript = Join-Path $javaRoot "workbench\sync.ps1"

if (-not (Test-Path $pulsehubDir)) {
    throw "未找到 pulsehub 目录：$pulsehubDir"
}

$git = Find-GitExe

# 1. Refresh workbench HTML before packing
if (Test-Path $syncWbScript) {
    & powershell -ExecutionPolicy Bypass -File $syncWbScript
}

# 2. Mirror outer study files & folders into pulsehub/.study/
if (Test-Path $studyDir) {
    Remove-Item -Path $studyDir -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $studyDir | Out-Null

$outerFiles = @(
    "AGENTS.md",
    "MEMORY.md",
    "PROGRESS.md",
    "NOTES_week1.md",
    "NOTES_catchup.md",
    "新对话_出题考官_prompt.md",
    "新对话_补课导师_prompt.md",
    "新电脑接力指南.md",
    "push_sync.ps1",
    "pull_sync.ps1"
)
foreach ($f in $outerFiles) {
    $src = Join-Path $javaRoot $f
    if (Test-Path $src) {
        Copy-Item -Path $src -Destination (Join-Path $studyDir $f) -Force
    }
}

$outerDirs = @("week1", "exams", "workbench", ".study_memory")
foreach ($d in $outerDirs) {
    $srcDir = Join-Path $javaRoot $d
    if (Test-Path $srcDir) {
        Copy-Item -Path $srcDir -Destination (Join-Path $studyDir $d) -Recurse -Force
    }
}

# 3. Git add, commit, and push
& $git -C $pulsehubDir add -A
if ($LASTEXITCODE -ne 0) { throw "git add 失败" }

$status = & $git -C $pulsehubDir status --porcelain
if ($status) {
    $ts = (Get-Date).ToString("yyyy-MM-dd HH:mm")
    & $git -C $pulsehubDir commit -m "sync: study progress & pulsehub ($ts)"
    if ($LASTEXITCODE -ne 0) { throw "git commit 失败" }
}

& $git -C $pulsehubDir push origin master
if ($LASTEXITCODE -ne 0) { throw "git push 失败，请检查网络或 GitHub 凭据" }

Write-Output "Push sync complete: pulsehub + .study memory pushed to origin/master."
