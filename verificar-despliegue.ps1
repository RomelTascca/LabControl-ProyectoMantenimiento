$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
$variables = @{}
Get-Content .env | ForEach-Object {
    if ($_ -match '^([A-Z_]+)=(.*)$') { $variables[$matches[1]] = $matches[2] }
}
$origen = $variables['PUBLIC_ORIGIN']
if (!$origen) { throw "Falta PUBLIC_ORIGIN en .env" }
$certificado = Join-Path $PSScriptRoot 'despliegue/certs/fullchain.pem'
$informe = @()
trap {
    if ($informe.Count -gt 0) {
        New-Item -ItemType Directory -Force evidencias-locales | Out-Null
        $informe | Export-Csv evidencias-locales/despliegue.csv -NoTypeInformation -Encoding UTF8
    }
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
& docker compose exec -T web nginx -t
if ($LASTEXITCODE -ne 0) { throw 'Configuracion Nginx no valida o contenedor no iniciado' }
$puertoHttp = $variables['HTTP_PORT']
if (!$puertoHttp) { $puertoHttp = '8088' }
$redireccion = & curl.exe --silent --show-error -o NUL -w '%{http_code}' "http://localhost:$puertoHttp/login"
if ($LASTEXITCODE -ne 0 -or $redireccion -ne '308') { throw 'No funciona la redireccion HTTP a HTTPS' }
$informe += [pscustomobject]@{Prueba='Redireccion HTTP a HTTPS'; Esperado=308; Obtenido=$redireccion; Estado='APROBADO'; Fecha=(Get-Date -Format s)}
function Comprobar($nombre, $ruta, $esperado, $token = '') {
    $argsCurl = @('--silent', '--show-error', '--cacert', $certificado, '-o', 'NUL', '-w', '%{http_code}')
    if ($token) { $argsCurl += @('-H', "Authorization: Bearer $token") }
    $codigo = & curl.exe @argsCurl "$origen$ruta"
    if ($LASTEXITCODE -ne 0) { throw "Error TLS o conexion: $nombre" }
    $script:informe += [pscustomobject]@{Prueba=$nombre; Esperado=$esperado; Obtenido=$codigo; Estado=$(if ($codigo -eq "$esperado") {'APROBADO'} else {'FALLO'}); Fecha=(Get-Date -Format s)}
    if ($codigo -ne "$esperado") { throw "Fallo $nombre. HTTP $codigo" }
}
Comprobar 'Login publicado por HTTPS' '/login' 200
Comprobar 'Registro directo por HTTPS' '/registro' 200
Comprobar 'API sin token' '/api/equipos/pagina' 401
Comprobar 'Swagger' '/swagger-ui/index.html' 200
Comprobar 'OpenAPI' '/v3/api-docs' 200
$archivo = [System.IO.Path]::GetTempFileName()
try {
    $cuerpo = @{username=$variables['BOOTSTRAP_ADMIN_USERNAME']; password=$variables['BOOTSTRAP_ADMIN_PASSWORD']} | ConvertTo-Json -Compress
    [System.IO.File]::WriteAllText($archivo, $cuerpo, (New-Object System.Text.UTF8Encoding($false)))
    $respuesta = & curl.exe --silent --show-error --fail --cacert $certificado -H 'Content-Type: application/json' --data-binary "@$archivo" "$origen/api/auth/login"
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo autenticar la cuenta de despliegue' }
    $token = ($respuesta | ConvertFrom-Json).accessToken
    if (!$token) { throw 'Login sin token' }
    Comprobar 'Pagina con JWT' '/api/equipos/pagina?page=0&size=5' 200 $token
    Comprobar 'Resumen SQL nativo con JWT' '/api/equipos/resumen' 200 $token
} finally { Remove-Item $archivo -ErrorAction SilentlyContinue }
New-Item -ItemType Directory -Force evidencias-locales | Out-Null
$informe | Export-Csv evidencias-locales/despliegue.csv -NoTypeInformation -Encoding UTF8
$informe | Format-Table
Write-Host 'Resultados guardados en evidencias-locales/despliegue.csv. No contienen JWT ni contrasenas.'
