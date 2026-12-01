$ErrorActionPreference = "Stop"
Push-Location (Join-Path $PSScriptRoot "backend")
try {
    & .\mvnw.cmd "-Dspring.profiles.active=pruebas" clean verify
    if ($LASTEXITCODE -ne 0) { throw "No se genero el ejecutable: revisa los errores" }
    Write-Host "JAR: backend/target/upn-0.0.1-SNAPSHOT.jar"
} finally { Pop-Location }
