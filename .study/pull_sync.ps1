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

$scriptDir = $PSScriptRoot
if ((Split-Path -Leaf $scriptDir) -eq ".study") {
    $pulsehubDir = Split-Path -Parent $scriptDir
    $javaRoot = Split-Path -Parent $pulsehubDir
} else {
    $javaRoot = $scriptDir
    $pulsehubDir = Join-Path $javaRoot "pulsehub"
}

$studyDir = Join-Path $pulsehubDir ".study"
$git = Find-GitExe

if (-not (Test-Path $pulsehubDir)) {
    throw "未找到 pulsehub 仓库：$pulsehubDir"
}

# 1. Pull latest from origin/master
& $git -C $pulsehubDir pull --rebase origin master
if ($LASTEXITCODE -ne 0) { throw "git pull --rebase 失败，请先处理本地未提交修改或冲突" }

# 2. Restore study files & folders from pulsehub/.study/ to Java root
if (Test-Path $studyDir) {
    Get-ChildItem -Path $studyDir -Force | ForEach-Object {
        $dest = Join-Path $javaRoot $_.Name
        if ($_.PSIsContainer) {
            if (Test-Path $dest) { Remove-Item -Path $dest -Recurse -Force }
            Copy-Item -Path $_.FullName -Destination $dest -Recurse -Force
        } else {
            Copy-Item -Path $_.FullName -Destination $dest -Force
        }
    }
} else {
    Write-Warning "未找到 .study 目录：$studyDir"
}

# 3. Rebuild workbench HTML for this machine
$syncWbScript = Join-Path $javaRoot "workbench\sync.ps1"
if (Test-Path $syncWbScript) {
    & powershell -ExecutionPolicy Bypass -File $syncWbScript
}

Write-Output "Pull sync complete: workspace restored to $javaRoot"
