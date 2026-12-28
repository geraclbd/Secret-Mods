@echo off
cd /d "%~dp0"
python -u build.py
if errorlevel 1 (echo Patch failed. & pause & exit /b 1)
echo Ready in build\release
pause
