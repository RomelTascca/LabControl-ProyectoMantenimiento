# Despliegue reproducible de LabControl con HTTPS

## 1. Qué incluye y qué se ha comprobado

Se preparan tres servicios: Nginx (Angular compilado + TLS), Spring Boot (JAR con Tomcat
embebido, Java 21) y MySQL 8.4. Nginx dirige /api, /v3/api-docs y /swagger-ui al backend.
El frontend compilado usa /api en la misma procedencia HTTPS; no llama al localhost del
visitante. En ng serve se conserva http://localhost:8080/api y CORS de desarrollo.

La base Docker es NUEVA e independiente de XAMPP. No se monta ni modifica la base habitual.
El volumen datos_mysql conserva los registros al detener los contenedores.

Comprobaciones de esta entrega: 18 pruebas Angular aprobadas y build correcto.
Backend nuevo y despliegue Docker/TLS: preparados, NO ejecutados en este entorno por falta
de dependencias Maven y de Docker. Las pruebas de la versión anterior fueron reportadas
como correctas por el usuario, sin que ello sustituya la validación de esta nueva versión.
No existe publicación remota ni certificado público generado en esta entrega.

## 2. Iniciar el despliegue local HTTPS

Requiere Docker Engine con Compose v2 (o Docker Desktop funcionando con contenedores Linux),
Internet para descargar imágenes/dependencias y puertos 8088/8443 disponibles.
Abrir PowerShell en la carpeta ProyectoMantenimiento que contiene compose.yaml.

```powershell
.\preparar-despliegue.ps1
docker compose up -d --build
docker compose ps
docker compose logs --tail=80 backend
```

El primer script crea .env con contraseñas y JWT aleatorios, genera un certificado local
autofirmado de 90 días y muestra la contraseña de admin_despliegue. No sobrescribe .env ni
certificado existentes. Si PowerShell bloquea el archivo descargado, revisar su contenido
y desbloquear únicamente ese script con Unblock-File .\preparar-despliegue.ps1.
No cambiar permanentemente la política de ejecución del equipo.

Abrir https://localhost:8443/login. El navegador advertirá que el certificado es autofirmado:
corresponde al laboratorio local y NO acredita confianza pública. Se puede inspeccionar y
aceptar sólo para esta prueba local. No afirmar en el informe que sea un certificado público.
La base nueva sólo tiene la cuenta ADMIN inicial; las cuentas anteriores siguen en XAMPP.
Los nuevos responsables se pueden registrar desde Crear cuenta. Para crear técnicos se
mantiene la preparación de usuarios del proyecto; no hay CRUD general de usuarios nuevo.

JPA_DDL_MODE=update se configura para inicializar la base académica vacía. Después del primer
arranque correcto, cambiar en .env a validate y BOOTSTRAP_ADMIN_ENABLED=false; ejecutar:

```powershell
docker compose up -d --force-recreate backend web
```

El administrador existente conserva su contraseña: el bootstrap no la reemplaza.
No publicar .env, certificados privados ni JWT. El ZIP no los contiene.

## 3. Verificar TLS, rutas y comunicación con la API

```powershell
.\verificar-despliegue.ps1
```

El script usa curl.exe y el certificado local como CA explícita (no desactiva la validación
TLS). Comprueba Login, Registro, Swagger, OpenAPI, 401 sin JWT y 200 con JWT para paginación
y resumen nativo. Los resultados reales se guardan en evidencias-locales/despliegue.csv;
no se escriben contraseñas ni tokens en ese reporte. Guardar también captura de compose ps.
Si cambiaste la contraseña ADMIN, actualizar su valor local en .env para esta comprobación.

Para demostrar persistencia: crear un laboratorio/equipo en Angular, cerrar sesión,
reiniciar backend y web, volver a iniciar sesión y comprobar que siguen los registros.
El test automático de rutas no acredita por sí solo persistencia ni todas las reglas de negocio.

Swagger HTTPS: https://localhost:8443/swagger-ui/index.html
OpenAPI HTTPS: https://localhost:8443/v3/api-docs
POST /api/auth/login permite obtener accessToken; Authorize usa únicamente ese token.

## 4. Detener y conservar datos

```powershell
docker compose down
```

No añadir -v: eliminaría el volumen de la base. No se ejecuta ninguna eliminación de datos
como parte de los scripts de preparación o verificación.

## 5. Ejecutable Java independiente

Con JDK 21, desde la raíz:

```powershell
.\empaquetar-backend.ps1
```

Ejecuta pruebas en H2 efímero y genera backend/target/upn-0.0.1-SNAPSHOT.jar.
Para ejecutarlo con tu MySQL de desarrollo, configurar JWT_SECRET como en el arranque habitual:

```powershell
cd backend
java -jar target/upn-0.0.1-SNAPSHOT.jar
```

Esta alternativa expone HTTP local en 8080. HTTPS se proporciona mediante el proxy Nginx.
El Dockerfile genera el mismo JAR en una imagen con JDK completo. No se incluye un JAR sin
verificar ni se presenta la configuración como si ya estuviera desplegada.

## 6. Adaptación a un servidor real

La configuración entregada publica puertos sólo en 127.0.0.1: nadie externo puede acceder.
Para un servidor real se necesitan su dirección/dominio, acceso autorizado y certificado.
No se eligió ni contrató un proveedor ni se publicó el proyecto sin datos del servidor.

Al disponer de ese entorno: configurar PUBLIC_ORIGIN=https://dominio y HTTPS_PORT=443,
HTTP_PORT=80; sustituir los certificados por fullchain.pem/privkey.pem emitidos para el dominio;
ajustar el enlace de puertos del servicio web al interfaz del servidor, DNS y firewall.
Mantener MySQL y backend sin ports; únicamente Nginx recibe tráfico externo.
En una base nueva realizar una migración controlada del esquema y usar validate, no update
para cambios automáticos sobre una base de producción. Preparar copias de seguridad y
renovación del certificado según el proveedor elegido.

HTTPS termina en Nginx; el tráfico entre contenedores de esta configuración es HTTP/JDBC
en la red interna. No se afirma cifrado extremo a extremo entre todos los servicios.

## 7. Evidencias del informe

1. Build y pruebas: salida real de empaquetar-backend.ps1, resumen Surefire y build Angular.
2. Servicios: docker compose ps con db/backend/web saludables y logs de arranque del backend.
3. HTTPS: URL y certificado mostrando localhost y carácter autofirmado, sin mostrar su clave.
4. Comunicación: Network con /api/equipos/pagina por HTTPS, JSON, JWT oculto y código 200.
5. Consulta SQL nativa: pantalla Equipos con conteos y método nativeQuery=true del repositorio.
6. Persistencia: registro creado antes y visible después de reiniciar contenedores.
7. Seguridad: 401 sin token y 403 con rol no autorizado, sin exponer tokens completos.
8. Transacciones: lote válido confirmado y lote fallido sin inserciones parciales.

## 8. Referencias de configuración

https://nginx.org/en/docs/http/configuring_https_servers.html
https://nginx.org/en/docs/http/ngx_http_proxy_module.html
https://docs.spring.io/spring-boot/how-to/webserver.html
