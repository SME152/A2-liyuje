@echo off
rem Windows wrapper for the submission zip so a restricted execution policy does
rem not get in the way. Usage: tools\package.bat
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0package.ps1" %*
if errorlevel 1 exit /b 1
endlocal
