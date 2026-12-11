@echo off
setlocal
set "GRADLE_VERSION=9.6.0"
set "GRADLE_BASE=%USERPROFILE%\.gradle\wrapper\dists\gradle-%GRADLE_VERSION%-bin\gheymat-bootstrap"
set "GRADLE_HOME=%GRADLE_BASE%\gradle-%GRADLE_VERSION%"
set "GRADLE_BIN=%GRADLE_HOME%\bin\gradle.bat"

if not exist "%GRADLE_BIN%" (
  echo Downloading Gradle %GRADLE_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $base='%GRADLE_BASE%'; $tmp=Join-Path $env:TEMP ('gheymat-gradle-' + [guid]::NewGuid()); New-Item -ItemType Directory -Force -Path $tmp | Out-Null; $zip=Join-Path $tmp 'gradle.zip'; Invoke-WebRequest -UseBasicParsing 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile $zip; Add-Type -AssemblyName System.IO.Compression.FileSystem; [System.IO.Compression.ZipFile]::ExtractToDirectory($zip, $tmp); New-Item -ItemType Directory -Force -Path $base | Out-Null; if (Test-Path '%GRADLE_HOME%') { Remove-Item -Recurse -Force '%GRADLE_HOME%' }; Move-Item (Join-Path $tmp 'gradle-%GRADLE_VERSION%') '%GRADLE_HOME%'; Remove-Item -Recurse -Force $tmp"
  if errorlevel 1 exit /b 1
)

call "%GRADLE_BIN%" %*
exit /b %ERRORLEVEL%
