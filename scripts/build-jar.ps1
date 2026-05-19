$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $repoRoot "out"
$classesDir = Join-Path $outDir "classes"
$distDir = Join-Path $repoRoot "dist"
$manifestPath = Join-Path $outDir "MANIFEST.MF"
$sourcesPath = Join-Path $outDir "sources.txt"
$gsonJar = Join-Path $repoRoot "lib\gson-2.13.2.jar"

Remove-Item -Recurse -Force $outDir, $distDir -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $classesDir, $distDir | Out-Null

Get-ChildItem -Path (Join-Path $repoRoot "src") -Recurse -Filter "*.java" |
    ForEach-Object { $_.FullName } |
    Set-Content -Path $sourcesPath -Encoding ASCII

javac -cp ".;$gsonJar" -d $classesDir "@$sourcesPath"

@"
Manifest-Version: 1.0
Main-Class: main.Game
Class-Path: lib/gson-2.13.2.jar

"@ | Set-Content -Path $manifestPath -Encoding ASCII

jar cfm (Join-Path $distDir "AreYouSmarterGame.jar") $manifestPath -C $classesDir .
Copy-Item -Recurse -Force (Join-Path $repoRoot "assets") (Join-Path $distDir "assets")
Copy-Item -Recurse -Force (Join-Path $repoRoot "lib") (Join-Path $distDir "lib")

Write-Host "Built dist\AreYouSmarterGame.jar"
Write-Host "Run it with: java -jar dist\AreYouSmarterGame.jar"
