# Versión de cierre: consultas nativas, unitarias y HTTPS

- **Arranque local habitual**: MySQL XAMPP, `./iniciar-backend.ps1`; otra terminal `cd frontend`, `npm.cmd ci`, `npm.cmd start`.
- **Pruebas**: `./verificar-optimizacion.ps1` (base H2 temporal; no escribe en tu MySQL habitual).
- **Sólo unitarias backend**: desde backend `./mvnw.cmd "-Dtest=EquipoServiceUnitTest" test`.
- **Despliegue HTTPS local con Docker**: leer **DESPLIEGUE.md**; `./preparar-despliegue.ps1`, después `docker compose up -d --build`.
- **Nueva consulta nativa**: GET `/api/equipos/resumen`, visible en la pantalla Equipos.
- **Documentación**: `docs/ACTUALIZACION_INFORME.md`, `docs/RESULTADOS_PRUEBAS.csv`, `docs/SCRUM_Y_EVIDENCIAS.md`.

El despliegue crea una base separada y una cuenta admin_despliegue; sus claves se generan
localmente. No reemplaza las cuentas de tu MySQL anterior. HTTPS local usa certificado
autofirmado; no es una publicación remota ni un certificado de confianza pública.

> Actualización: ver **OPTIMIZACION.md** para paginación, JPQL, Swagger,
> lote transaccional, pruebas de integridad y enlace Login → Registro.
> Para verificar sin tocar MySQL: `./verificar-optimizacion.ps1`.

# ProyectoMantenimiento integrado

Se utilizó ProyectoMantenimiento(5).rar, de Santiago, como base. Se incorporaron las mejoras compatibles de ProyectoMantenimiento_Entrega5(1).zip. El código funcional de proyectomejoradoconsq(1).rar coincide con la base y no aporta módulos diferentes.

## Preparación

1. Extrae este ZIP en una carpeta nueva; por ejemplo, `C:\Proyectos\ProyectoMantenimiento`. Conserva tu copia anterior.
2. Abre esa carpeta en Visual Studio Code. Se mantienen `frontend`, `backend` y el paquete Java `com.proyecto.upn`.
3. Usa Java 21, Node.js compatible con Angular 22 y MySQL o MariaDB. Se conservan las versiones y dependencias originales.
4. Inicia MySQL. Si continúas usando tu base `mantenimiento_laboratorios_db`, no importes el SQL de ejemplo. Tus registros están en MySQL, no en este ZIP.
5. Si es una instalación nueva, crea una base vacía con:

```sql
CREATE DATABASE mantenimiento_laboratorios_db;
```

Spring Boot creará las tablas con la configuración existente `ddl-auto=update`. Si prefieres los registros de tus compañeros, importa `base_de_datos/mantenimiento_laboratorios_db.sql` únicamente sobre una base vacía, antes de iniciar el backend. El volcado incluye CREATE TABLE e INSERT y no es una migración para una base con datos.

## Arrancar el backend

En una terminal PowerShell situada en la carpeta raíz:

```powershell
# Solo si tu usuario de MySQL tiene contraseña:
$env:SPRING_DATASOURCE_PASSWORD = 'tu_contraseña_local'
# Opcional, si tu usuario no es root:
$env:DB_USER = 'tu_usuario_mysql'
.\iniciar-backend.ps1
```

El script genera una clave JWT criptográficamente aleatoria si esta terminal no tiene `JWT_SECRET`; no imprime la clave ni cambia las contraseñas de los usuarios. Si ya tienes una clave configurada, la conserva. API en `http://localhost:8080`. Déjalo ejecutándose.

Si PowerShell bloquea los scripts, puedes iniciar manualmente desde la raíz:

```powershell
$bytes = New-Object byte[] 32
$generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generador.GetBytes($bytes)
$generador.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
cd backend
.\mvnw.cmd spring-boot:run
```

## Arrancar Angular

En otra terminal desde la carpeta raíz:

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Abre `http://localhost:4200/login`. Se conservan las rutas y la comunicación con la API local. `npm.cmd ci` instala las dependencias de package-lock.json; no se incluyen node_modules ni cachés en la entrega.

## Usuarios de demostración

| Rol | Usuario | Contraseña de demostración |
| --- | --- | --- |
| ADMIN | admin_mantenimiento | AdminLab2026! |
| RESPONSABLE | responsable_solicitudes | PruebaLab2026! |
| TECNICO | tecnico_solicitudes | PruebaLab2026! |

Son las credenciales de los preparadores de pruebas originales. Si tu base ya tiene estas cuentas con otras contraseñas, no se sobrescriben. Para preparar las cuentas en una base nueva, configura JWT_SECRET en la terminal del backend y ejecuta:

```powershell
.\mvnw.cmd '-Dtest=PrepararAdministradorTest,PrepararUsuariosSolicitudTest' test
```

El registro público crea cuentas RESPONSABLE. No se agregó una pantalla de administración completa de usuarios, porque no existe en el código aportado.

## Comprobar la integración

Backend, con MySQL y JWT_SECRET configurados:

```powershell
cd backend
.\mvnw.cmd test
```

También puedes ejecutar `.\pruebas_entrega5.ps1` desde la raíz. El script crea JWT_SECRET si falta y ejecuta las pruebas, sin importar SQL ni iniciar servicios automáticamente. Las pruebas de preparación y demostración existentes escriben registros; utiliza una base de pruebas si no deseas añadirlos a tu base habitual.

Frontend:

```powershell
cd frontend
npm.cmd test -- --watch=false
npm.cmd run build
```

Comprobaciones manuales en Postman:

1. GET `http://localhost:8080/api/laboratorios`, sin token: 401 y JSON con `status`, `error`, `fecha` y `mensaje`.
2. POST `/api/auth/login` con el responsable; usar `accessToken` como Bearer Token.
3. POST `/api/laboratorios` con ese token y datos válidos: 403 y mensaje JSON. El registro no debe crearse.
4. Entrar con ADMIN: crear, editar y eliminar un laboratorio sin equipos asociados.
5. En Angular, provocar un código duplicado: aviso rojo con rol accesible `alert`. Una operación correcta usa aviso de confirmación y rol `status`.
6. Repetir el flujo habitual: RESPONSABLE registra una incidencia propia, ADMIN asigna técnico, TECNICO asignado avanza PENDIENTE → EN_PROCESO → FINALIZADA.

Consulta `INTEGRACION.md` para conocer exactamente qué se incorporó y qué verificaciones se pudieron ejecutar.
