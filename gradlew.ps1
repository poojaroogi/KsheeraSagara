$ErrorActionPreference = 'Stop'

$appHome = Split-Path -Parent $MyInvocation.MyCommand.Path
$wrapperJar = Join-Path $appHome 'gradle\wrapper\gradle-wrapper.jar'

if (-not (Test-Path $wrapperJar)) {
    throw "Gradle wrapper jar not found at $wrapperJar"
}

$java = if ($env:JAVA_HOME) {
    Join-Path $env:JAVA_HOME 'bin\java.exe'
} else {
    'java.exe'
}

& $java `
    '-Xmx64m' `
    '-Xms64m' `
    "-Dorg.gradle.appname=$($MyInvocation.MyCommand.Name)" `
    '-classpath' `
    $wrapperJar `
    'org.gradle.wrapper.GradleWrapperMain' `
    @args

exit $LASTEXITCODE
