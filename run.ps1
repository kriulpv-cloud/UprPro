$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

$LogFile  = Join-Path $ScriptDir "detask_launch.log"
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.18.8-hotspot"
$env:PATH      = "$env:JAVA_HOME\bin;C:\tools\apache-maven-3.9.6\bin;" + $env:PATH
$MVN   = "C:\tools\apache-maven-3.9.6\bin\mvn.cmd"
$JAVAW = "$env:JAVA_HOME\bin\javaw.exe"

"[$(Get-Date -Format 'HH:mm:ss')] DeTask starting..." | Out-File $LogFile -Encoding UTF8

# Compile
$out = & $MVN compile 2>&1
if ($LASTEXITCODE -ne 0) {
    $out | Out-File $LogFile -Append -Encoding UTF8
    Add-Type -AssemblyName System.Windows.Forms
    [System.Windows.Forms.MessageBox]::Show(
        "Compile error. See detask_launch.log",
        "DeTask", 0, 16) | Out-Null
    exit 1
}
"[$(Get-Date -Format 'HH:mm:ss')] Compile OK" | Out-File $LogFile -Append -Encoding UTF8

# Classpath
& $MVN dependency:build-classpath "-Dmdep.outputFile=cp.txt" -q 2>&1 | Out-Null
$CP  = (Get-Content (Join-Path $ScriptDir "cp.txt") -Raw).Trim()
$M2  = "$env:USERPROFILE\.m2\repository\org\openjfx"
$MOD = "$M2\javafx-controls\17.0.2\javafx-controls-17.0.2-win.jar;" +
       "$M2\javafx-fxml\17.0.2\javafx-fxml-17.0.2-win.jar;" +
       "$M2\javafx-graphics\17.0.2\javafx-graphics-17.0.2-win.jar;" +
       "$M2\javafx-base\17.0.2\javafx-base-17.0.2-win.jar"

"[$(Get-Date -Format 'HH:mm:ss')] Launching javaw..." | Out-File $LogFile -Append -Encoding UTF8

# Launch with javaw (no console window)
$args = @(
    "-Dfile.encoding=UTF-8",
    "-Dstdout.encoding=UTF-8",
    "--module-path", $MOD,
    "--add-modules", "javafx.controls,javafx.fxml",
    "--add-opens", "javafx.graphics/com.sun.javafx.application=ALL-UNNAMED",
    "-cp", "target\classes;$CP",
    "com.detask.Main"
)
Start-Process -FilePath $JAVAW -ArgumentList $args -WorkingDirectory $ScriptDir

"[$(Get-Date -Format 'HH:mm:ss')] javaw launched OK" | Out-File $LogFile -Append -Encoding UTF8
