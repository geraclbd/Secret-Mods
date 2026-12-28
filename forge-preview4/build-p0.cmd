@echo off
setlocal
cd /d "%~dp0"
set "FORGE=36.2.39"
if "%~1"=="36.2.42" set "FORGE=36.2.42"
set "VERS=1.3.0-preview4-p0.1"
set "DEST=artifacts\%FORGE%"
if not exist "%DEST%" mkdir "%DEST%"
if errorlevel 1 exit /b 1
echo Building The Unseen %VERS% for Forge %FORGE% using the supplied Gradle wrapper.
call gradlew.bat --console=plain --no-daemon --no-watch-fs -PforgeVersion=%FORGE% clean build > "%DEST%\build.log" 2>&1
if errorlevel 1 (
    type "%DEST%\build.log"
    echo Build failed. See %DEST%\build.log
    exit /b 1
)
if not exist "build\libs\theunseen-%VERS%.jar" exit /b 1
copy /y "build\libs\theunseen-%VERS%.jar" "%DEST%\theunseen-%VERS%.jar" >nul
if errorlevel 1 exit /b 1
powershell.exe -NoProfile -Command "$p='%DEST%\theunseen-%VERS%.jar'; $h=(Get-FileHash -Algorithm SHA256 -LiteralPath $p -ErrorAction Stop).Hash; Set-Content -Encoding ASCII -LiteralPath ($p+'.sha256') -Value ($h+'  '+[IO.Path]::GetFileName($p)); Write-Output $h"
if errorlevel 1 exit /b 1
echo Built %DEST%\theunseen-%VERS%.jar. Client and server tests are still required.
