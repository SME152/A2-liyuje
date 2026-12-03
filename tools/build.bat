@echo off
rem Windows wrapper so the script runs even when the execution policy is restricted.
rem Usage: tools\build.bat  or  tools\build.bat -Run
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" %*
if errorlevel 1 exit /b 1
endlocal
