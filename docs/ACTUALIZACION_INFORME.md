# Cambios que deben reflejarse en el informe final

## Consultas y optimización

EquipoRepository incluye una consulta JPQL paginada con countQuery y otra consulta SQL
nativa para agrupar el inventario por estado. Esta última usa tabla equipo y columna
laboratorio_id, parámetros enlazados y una proyección de sólo estado/total. El servicio
expone GET /api/equipos/resumen y Angular presenta los conteos. El resumen aplica laboratorio,
pero no búsqueda ni filtro de estado, para evitar confundirlo con el total de una página.
Se mantienen JPQL y Named Query del historial. No se inventan medidas de rendimiento.

## Pruebas

EquipoServiceUnitTest define seis pruebas aisladas con Mockito, sin @SpringBootTest.
OptimizacionIntegrationTest comprueba paginación, SQL nativo y transacciones reales.
En las pruebas de integridad el test no tiene transacción envolvente: observa COMMIT o
ROLLBACK después de finalizar el servicio. API y frontend tienen sus pruebas separadas.
Acreditar resultados con el CSV y logs reales; no describir casos pendientes como aprobados.

## Despliegue

Se entrega un despliegue de tres contenedores, JAR Java 21/Tomcat embebido, MySQL y Nginx.
El frontend usa /api para evitar contenido mixto y localhost incorrecto en clientes externos.
El perfil prod externaliza credenciales y permite validar el esquema. Se preparan scripts
para generar configuración local, certificado autofirmado y verificar comunicación HTTPS.
Esto es configuración reproducible: sólo tras ejecutarla pueden añadirse resultados del despliegue.
No se implementó un servicio SOAP ni un servicio independiente de inventario: pertenecían
al bloque descartado anteriormente, no a los pendientes aquí tratados.

## Pendientes de información o evidencia, no inventados

- Servidor/dominio real y certificado público si se requiere publicación remota.
- Enlace del repositorio y cronograma/actas Scrum reales que aporte el equipo.
- Logs y capturas nuevas del backend y despliegue, que no pudieron ejecutarse en este entorno.
- Las capturas históricas conservan su fecha/procedencia; no sustituyen la validación nueva.
