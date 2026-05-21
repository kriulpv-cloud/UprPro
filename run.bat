@echo off
cd /d "%~dp0"
:: Запуск через PowerShell, который использует javaw (без консоли)
powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command ^
  "& { $d='%~dp0'; Set-Location $d; . ($d+'run.ps1') }"
