$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)

$javaBin = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin' }
$javac = if ($javaBin) { Join-Path $javaBin 'javac.exe' } else { 'javac' }
$java = if ($javaBin) { Join-Path $javaBin 'java.exe' } else { 'java' }
$sourceRoot = Join-Path $PSScriptRoot 'src/main/java'
$classRoot = Join-Path $PSScriptRoot 'build/classes'
$sources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter '*.java' | ForEach-Object FullName)

& $javac --release 21 -encoding UTF-8 -d $classRoot @sources
if ($LASTEXITCODE -ne 0) {
    throw 'Java 编译失败。'
}

& $java '-Dstdout.encoding=UTF-8' -cp $classRoot lab4.app.SmartHomeDemo
if ($LASTEXITCODE -ne 0) {
    throw 'Java 程序运行失败。'
}
