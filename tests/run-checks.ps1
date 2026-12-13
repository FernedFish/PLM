
param(
    [Parameter(Mandatory = $true)][string]$JdkDirectory
)
$ErrorActionPreference = "Stop"
$repo = Split-Path $PSScriptRoot -Parent
$compiler = Join-Path $JdkDirectory "bin/javac.exe"
$java = Join-Path $JdkDirectory "bin/java.exe"
$junit = Join-Path $repo "lib/junit-platform-console-standalone-1.14.5.jar"
Push-Location $repo
try {
    $classes = Join-Path $repo ("out/test-" + [guid]::NewGuid().ToString("N"))
    New-Item -ItemType Directory -Path $classes | Out-Null
    $sources = @(rg --files src controller tests -g '*.java')
    & $compiler -cp $junit -d $classes $sources
    if ($LASTEXITCODE -ne 0) { throw "Compilation failed." }
    & $java -jar $junit execute --class-path $classes --scan-class-path `
        --include-engine junit-jupiter --fail-if-no-tests
    if ($LASTEXITCODE -ne 0) { throw "JUnit tests failed." }
} finally { Pop-Location }
