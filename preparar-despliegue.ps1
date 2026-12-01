$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
function NuevaClave {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [Convert]::ToBase64String($bytes)
}
if (!(Test-Path ".env")) {
    $adminPassword = NuevaClave
    @"
DB_PASSWORD=$(NuevaClave)
DB_ROOT_PASSWORD=$(NuevaClave)
JWT_SECRET=$(NuevaClave)
PUBLIC_ORIGIN=https://localhost:8443
HTTP_PORT=8088
HTTPS_PORT=8443
JPA_DDL_MODE=update
BOOTSTRAP_ADMIN_ENABLED=true
BOOTSTRAP_ADMIN_USERNAME=admin_despliegue
BOOTSTRAP_ADMIN_PASSWORD=$adminPassword
BOOTSTRAP_ADMIN_EMAIL=admin@labcontrol.local
"@ | Set-Content -Encoding ASCII ".env"
    Write-Host "Cuenta nueva del despliegue: admin_despliegue"
    Write-Host "Contrasena: $adminPassword"
    Write-Host "Guardala. No compartas .env. La base Docker es independiente de XAMPP."
}
$certs = Join-Path $PSScriptRoot "despliegue/certs"
New-Item -ItemType Directory -Force $certs | Out-Null
if (!(Test-Path (Join-Path $certs "fullchain.pem"))) {
    & docker run --rm --mount "type=bind,source=$certs,target=/certs" alpine:3.23 sh -c 'apk add --no-cache openssl >/dev/null && openssl req -x509 -nodes -newkey rsa:3072 -days 90 -keyout /certs/privkey.pem -out /certs/fullchain.pem -subj /CN=localhost -addext subjectAltName=DNS:localhost,IP:127.0.0.1'
    if ($LASTEXITCODE -ne 0) { throw "No se pudo generar el certificado. Inicia Docker Desktop." }
}
& docker compose config --quiet
if ($LASTEXITCODE -ne 0) { throw "Configuracion Compose invalida" }
Write-Host "Preparacion completa. Ejecuta: docker compose up -d --build"
Write-Host "URL local HTTPS: https://localhost:8443/login (certificado autofirmado de laboratorio)"
