$ErrorActionPreference = "Stop"
Push-Location (Join-Path $PSScriptRoot "backend")
try {
    & .\mvnw.cmd "-Dspring.profiles.active=pruebas" test
    if ($LASTEXITCODE -ne 0) { throw "Fallaron las pruebas del backend" }
} finally { Pop-Location }
Push-Location (Join-Path $PSScriptRoot "frontend")
try {
    & npm.cmd ci
    if ($LASTEXITCODE -ne 0) { throw "Falló npm ci" }
    & npm.cmd test -- --watch=false
    if ($LASTEXITCODE -ne 0) { throw "Fallaron las pruebas Angular" }
    & npm.cmd run build
    if ($LASTEXITCODE -ne 0) { throw "Falló el build Angular" }
} finally { Pop-Location }
