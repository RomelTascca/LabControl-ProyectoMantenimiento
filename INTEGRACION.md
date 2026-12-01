# Registro de integración

## Origen y criterio

La base es el archivo de Santiago `ProyectoMantenimiento(5).rar`. Se compararon archivos de código y recursos normalizando únicamente los saltos de línea. `proyectomejoradoconsq(1).rar` no contiene diferencias de código funcional respecto de esa base; la base incluye además `RespuestasSeguridadJson.java`. Se incorporaron las diferencias útiles de `ProyectoMantenimiento_Entrega5(1).zip`.

## Cambios incorporados

| Archivo | Integración |
| --- | --- |
| backend/src/main/java/com/proyecto/upn/config/SecurityConfig.java | Conecta RespuestasSeguridadJson con AuthenticationEntryPoint y AccessDeniedHandler, tanto en el manejo general como en OAuth2 Resource Server. Mantiene los matchers, roles y rutas existentes. |
| backend/src/test/java/com/proyecto/upn/ApiIntegrationTest.java | Incorpora las comprobaciones de status y mensaje JSON para 401 sin token y 403 por permisos. Se refuerza el caso ya existente de token inválido para comprobar también JSON y WWW-Authenticate. |
| frontend/src/app/laboratorios/laboratorios.ts | Distingue el aviso de error del de éxito y aplica alert/status según el resultado. |
| frontend/src/app/equipos/equipos.html y equipos.scss | Incorpora rol accesible dinámico y aviso rojo de error, con tamaño legible. |
| frontend/src/app/solicitudes/solicitudes.html y solicitudes.scss | Aplica la misma diferenciación visual y accesible. |
| base_de_datos/mantenimiento_laboratorios_db.sql | Conserva el volcado del compañero como ejemplo opcional, sin importación automática. |
| LEEME.md | Documentación consolidada de preparación, usuarios, arranque y verificaciones. |
| iniciar-backend.ps1 y pruebas_entrega5.ps1 | Arranque y pruebas con generación de JWT_SECRET si falta. Se evita la detección restringida a MySQL como servicio Windows y la creación/importación automática de bases del script previo; así también puede utilizarse XAMPP/MariaDB ya iniciado. |

La clase RespuestasSeguridadJson de Santiago se conserva; el cambio necesario era conectarla. No se copiaron los hooks de registro de herramientas de `.github/modernize`, que son auxiliares del IDE y no funcionalidad de LabControl.

## Funciones preservadas

- Paquete Java `com.proyecto.upn`, Java 21, Spring Boot 4.1.1 y dependencias originales.
- Entidades Usuario, Laboratorio, Equipo y SolicitudMantenimiento; repositorios y contratos DTO.
- Registro público RESPONSABLE, autenticación JWT y verificación de cuentas activas.
- Permisos ADMIN, RESPONSABLE y TECNICO, con controles de propiedad y asignación.
- CRUD de laboratorios y equipos y protecciones contra eliminación con dependencias.
- Solicitudes: registro, edición/eliminación de pendientes, asignación y avance secuencial de estados.
- Consultas JPQL, Named Query y transacciones existentes.
- Rutas, servicios HTTP, interceptores y formularios Angular existentes.
- Configuración MySQL y URLs locales originales. No se cambió ninguna contraseña ni se importó SQL sobre una base existente.

## Alcance

Esta entrega integra lo aportado por los compañeros; no incorpora funciones que no aparecen en los archivos. La paginación, Swagger/OpenAPI y una prueba explícita de rollback de negocio siguen pendientes para la PC6. No se añadió un módulo CRUD de usuarios ni un servicio independiente de inventario.

## Verificación de esta entrega

| Comprobación ejecutada | Resultado |
| --- | --- |
| Instalación reproducible Angular con npm ci | Correcta |
| npm test -- --watch=false | 9 pruebas aprobadas en 3 archivos |
| npm run build | Correcto; prerenderización de 6 rutas |
| Compilación Java del código principal y de las pruebas | Correcta con Eclipse Compiler para Java 21, usado temporalmente porque el entorno dispone de JRE sin javac |
| Suite JUnit mediante Maven Surefire | 20 pruebas, 0 fallos, 0 errores, 0 omitidas |
| Conexión contra la base MySQL de Santiago | No ejecutada: esta máquina no tiene acceso a su MySQL local |

Las pruebas backend se ejecutaron con H2 2.4.240 en memoria, modo MySQL, usando un POM temporal que añadió H2 únicamente a la verificación. Esa base, el POM temporal, el compilador alternativo y la clave JWT de prueba no forman parte del proyecto entregado. El POM final sigue siendo el original, sin H2 ni cambios de versión. Se debe repetir `mvnw.cmd test` con Java 21 y MySQL/MariaDB en el equipo de destino para verificar el gestor real. Los resultados de H2 no acreditan compatibilidad completa con el volcado MariaDB.

Los casos de API incluyen autenticación correcta/incorrecta, 401 sin token y con token inválido, 403 por rol, CRUD y persistencia, validaciones 400, conflictos 409 y registro público. Las cuatro pruebas de mantenimiento verifican flujo, consultas, integridad y restricciones de acceso. Los preparadores de usuarios y datos de demostración se ejecutaron solo contra la base temporal.

No se incluyen node_modules, dist, target, cachés, claves JWT temporales ni dependencias utilizadas solo por las herramientas de verificación.
