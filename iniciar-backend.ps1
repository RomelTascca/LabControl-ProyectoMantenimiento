# Ejecutar desde PowerShell: .\iniciar-backend.ps1
$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($env:JWT_SECRET)) {
    $bytes = New-Object byte[] 32
    $generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $generador.GetBytes($bytes) }
    finally { $generador.Dispose() }
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
}

Push-Location (Join-Path $PSScriptRoot 'backend')
try {
    Write-Host 'MySQL debe estar iniciado. API: http://localhost:8080' -ForegroundColor Cyan
    & .\mvnw.cmd spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'Spring Boot no pudo iniciarse. Revisa el error anterior.' }
}
finally { Pop-Location }
