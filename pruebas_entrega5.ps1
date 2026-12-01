# Ejecutar desde PowerShell: .\pruebas_entrega5.ps1
# Usa la base configurada; no importa SQL ni administra servicios de Windows.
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
    Write-Host 'MySQL debe estar iniciado y la base debe existir.' -ForegroundColor Cyan
    Write-Host 'Las pruebas existentes pueden crear usuarios y registros de demostracion.' -ForegroundColor Yellow
    & .\mvnw.cmd test
    if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas del backend. Revisa el error anterior.' }
}
finally { Pop-Location }
Write-Host 'Pruebas finalizadas. Puedes iniciar la API con .\iniciar-backend.ps1' -ForegroundColor Green
