# Start server and client in separate PowerShell windows
Push-Location "$PSScriptRoot/server"
Start-Process -FilePath powershell -ArgumentList '-NoExit','-Command','mvn spring-boot:run' -WindowStyle Normal
Pop-Location

Start-Sleep -Milliseconds 800

Push-Location "$PSScriptRoot/client"
Start-Process -FilePath powershell -ArgumentList '-NoExit','-Command','mvn exec:java' -WindowStyle Normal
Pop-Location

Write-Host "Started server and client (separate windows)."
