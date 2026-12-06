$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not $env:JAVA_HOME) {
  $jbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
  if (Test-Path "$jbr\bin\java.exe") { $env:JAVA_HOME = $jbr }
}
if (-not $env:ANDROID_HOME) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-35\android.jar")) { throw 'Installeer Android SDK Platform 35 via Android Studio SDK Manager.' }
if (-not $env:JAVA_HOME) { throw 'Stel JAVA_HOME in op JDK 17 of de Android Studio JBR.' }
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$dir = Join-Path $PSScriptRoot '.gradle-bootstrap'
New-Item -ItemType Directory -Force $dir | Out-Null
$gradle = Join-Path $dir 'gradle-8.9\bin\gradle.bat'
if (-not (Test-Path $gradle)) {
 $zip = Join-Path $dir 'gradle-8.9-bin.zip'
 $url = 'https://services.gradle.org/distributions/gradle-8.9-bin.zip'
 Invoke-WebRequest -UseBasicParsing $url -OutFile $zip
 $expected = (Invoke-RestMethod "$url.sha256").Trim().ToLowerInvariant()
 if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expected) { throw 'Gradle checksum komt niet overeen.' }
 Expand-Archive $zip $dir -Force
}
& $gradle --no-daemon :app:assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Build mislukt. Bewaar de foutmelding.' }
Write-Host 'APK: app\build\outputs\apk\debug\app-debug.apk'
