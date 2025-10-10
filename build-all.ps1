# Build server and client projects (requires mvn in PATH)
Write-Host "Building server..."
Push-Location "$PSScriptRoot/server"
mvn -DskipTests package
Pop-Location

Write-Host "Building client..."
Push-Location "$PSScriptRoot/client"
mvn -DskipTests package
Pop-Location

Write-Host "Build finished."
