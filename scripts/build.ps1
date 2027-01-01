# Gradle 使用 JAVA_HOME 或 PATH，编译使用 Java 8 工具链
param([string[]]$Tasks = @('build'), [string]$Instance = $env:GTNH_INSTANCE)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if ($Instance) { $Tasks += "-PgtnhInstance=$((Resolve-Path -LiteralPath $Instance).Path)" }
Push-Location $root
try {
    & ./gradlew.bat @Tasks --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle 失败，退出码 $LASTEXITCODE" }
    Get-ChildItem build/libs/*.jar | Where-Object { $_.Name -notmatch '-(dev|sources)\.jar$' } | ForEach-Object { "产物: $($_.FullName)" }
} finally {
    Pop-Location
}
