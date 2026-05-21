Dim objShell, strDir, strCmd
Set objShell = CreateObject("WScript.Shell")

' Получаем папку скрипта
strDir = Left(WScript.ScriptFullName, InStrRev(WScript.ScriptFullName, "\"))

' Команда запуска PowerShell без окна
strCmd = "powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File """ & strDir & "run.ps1"""

' 0 = скрытое окно, False = не ждать завершения
objShell.Run strCmd, 0, False

Set objShell = Nothing
