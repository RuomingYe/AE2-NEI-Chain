# 全自动验收：构建 → 部署（autoTest 模式）→ 启动 GTNH 实例 → 等待游戏自测并自动退出 → 输出结果
# 退出码：0 = PASS，1 = FAIL / 超时
param(
    [string]$Instance = $env:GTNH_INSTANCE,
    [string]$Prism = $env:PRISM_LAUNCHER,
    [int]$TimeoutMinutes = 20,
    [switch]$SkipBuild
)
$ErrorActionPreference = 'Stop'
if (-not $Instance) { throw '请指定 -Instance 或设置 GTNH_INSTANCE' }
$Instance = (Resolve-Path -LiteralPath $Instance).Path
if (-not $Prism -or -not (Test-Path -LiteralPath $Prism -PathType Leaf)) { throw '请指定 -Prism 或设置 PRISM_LAUNCHER' }
$here = $PSScriptRoot
$Chains = 'WOOD', 'GT_ME', 'GT_INV', 'GT_BREAK', 'GT_FULL' # 跑合成链的场景，结束时聊天栏有汇总
$mods = Join-Path $Instance '.minecraft/mods'
if (Get-ChildItem $mods -Filter 'WirelessCraftingTerminal-*.jar') { $Chains += @($Chains | ForEach-Object { "WCT_$_" }) }
$Required = $Chains + 'PLAYER_INV'
if (Get-ChildItem $mods -Filter 'NotEnoughEnergistics-*.jar') { $Required += 'NEE_ORDER' }
$missing = $Required
$instanceName = Split-Path -Leaf $Instance
$logDir = Join-Path $Instance '.minecraft/logs/ae2neichain'

$instancePath = (Resolve-Path -LiteralPath $Instance).Path.Replace('\', '/') + '/'
function Get-GameProcess {
    Get-CimInstance Win32_Process -Filter "Name='javaw.exe'" | Where-Object {
        $_.CommandLine -and $_.CommandLine.Replace('\', '/').Contains($instancePath)
    } | ForEach-Object { Get-Process -Id $_.ProcessId -ErrorAction SilentlyContinue }
}

if (Get-GameProcess) {
    throw 'GTNH 游戏正在运行，请先关闭再执行自动验收'
}
if (-not $SkipBuild) { & "$here/build.ps1" -Tasks @("build", "-PskipDeploy") -Instance $Instance | Out-Host }
& "$here/deploy.ps1" -Instance $Instance -AutoTest | Out-Host

$startTime = Get-Date

$summaries = 0
$deadline = $startTime.AddMinutes($TimeoutMinutes)
$seenGame = $false
try {
    Start-Process -FilePath $Prism -ArgumentList '--launch', ('"{0}"' -f $instanceName)
    "已启动 $instanceName，等待自测结果（最长 $TimeoutMinutes 分钟）..."
    while ((Get-Date) -lt $deadline) {
        Start-Sleep -Seconds 5
        $log = Get-ChildItem $logDir -Filter '*.log' -ErrorAction SilentlyContinue | Where-Object { $_.LastWriteTime -ge $startTime } | Sort-Object LastWriteTime -Descending | Select-Object -First 1
        $game = Get-GameProcess
        if ($game) { $seenGame = $true }
        if (-not $game -and ($seenGame -or ($log -and (Select-String -Path $log.FullName -Pattern 'AUTOTEST 结束' -Quiet)))) { break }
    }
} finally {
    # 恢复为普通调试模式，避免下次正常启动时又自动跑测试
    & "$here/deploy.ps1" -Instance $Instance -Debug | Out-Null
}

if ($log) {
    "---- 调试日志: $($log.FullName)"
    Select-String -Path $log.FullName -Pattern 'AUTOTEST|CHAINTEST|场景|CHAINSUMMARY|REPORT|RECENT|合成请求|包装 overlay|ERROR' | ForEach-Object { $_.Line }
    # 聊天栏汇总的“完成”条数不能少于合成链场景数
    $missing = @($Required | Where-Object { -not (Select-String -Path $log.FullName -Pattern "AUTOTEST RESULT PASS $_ " -Quiet) })
    $summaries = @(Select-String -Path $log.FullName -Pattern 'CHAINSUMMARY \[合成链\] 完成').Count
}
if ($missing.Count -eq 0 -and $summaries -ge $Chains.Count -and
        -not (Select-String -Path $log.FullName -Pattern 'AUTOTEST RESULT FAIL' -Quiet)) { "==== 结果: PASS"; exit 0 }
"==== 结果: FAIL（未通过: $($missing -join ', ')，完成汇总 $summaries）"
exit 1
