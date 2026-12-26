param([switch]$Test)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)

$javaBin = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin' }
$javac = if ($javaBin) { Join-Path $javaBin 'javac.exe' } else { 'javac' }
$java = if ($javaBin) { Join-Path $javaBin 'java.exe' } else { 'java' }
$sourceRoot = Join-Path $PSScriptRoot 'src/main/java'
$classRoot = Join-Path $PSScriptRoot 'build/classes'
$entryPoint = 'lab4.app.SmartHomeDemo'
$sources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter '*.java' | ForEach-Object FullName)

if ($Test) {
    $testRoot = Join-Path $PSScriptRoot 'src/test/java'
    $sources += @(Get-ChildItem -LiteralPath $testRoot -Recurse -File -Filter '*.java' | ForEach-Object FullName)
    $classRoot = Join-Path $PSScriptRoot 'build/test-classes'
    $entryPoint = 'lab4.app.SmartHomeTest'
}

& $javac --release 21 -encoding UTF-8 -Xlint:all -d $classRoot @sources
if ($LASTEXITCODE -ne 0) {
    throw 'Java 编译失败。'
}

& $java '-Dstdout.encoding=UTF-8' -cp $classRoot $entryPoint
if ($LASTEXITCODE -ne 0) {
    throw 'Java 程序运行失败。'
}
if ($Test) {
    & $java '-Dstdout.encoding=UTF-8' -cp $classRoot lab4.automation.AutomationIncrementTest
    if ($LASTEXITCODE -ne 0) {
        throw '自动化模块增量测试失败。'
    }
}
