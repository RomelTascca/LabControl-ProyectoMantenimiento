> Versión ampliada: ahora incluye consulta SQL nativa, pruebas unitarias aisladas y configuración
> de despliegue HTTPS. Ver **DESPLIEGUE.md** y **docs/ACTUALIZACION_INFORME.md**.

# Práctica: optimización, paginación, JPQL y transacciones

## 1. Alcance completado en el código

Se trabaja sobre EQUIPOS, equivalente al inventario/productos del esquema de clase.
Se conservan laboratorios, usuarios, solicitudes, permisos JWT y endpoints anteriores.

| Requisito | Implementación |
|---|---|
| Paginación Spring Boot | GET /api/equipos/pagina, PageRequest + Page<Equipo> en repositorio, DTO estable PaginaResponse. |
| Consumo Angular | EquipoService.paginar y pantalla Equipos; sólo recibe el contenido de la página solicitada. |
| Navegación | Anterior/Siguiente, indicador de página, total, tamaños 5/10/20/50; límites y estado de carga. |
| JPQL | buscarPagina con filtros combinables, consulta COUNT separada y parámetros enlazados. Se conservan JPQL de solicitudes y Named Query de historial. |
| Optimización | EntityGraph de laboratorio en la página para evitar consultas adicionales de esa relación; orden ID estable e índices laboratorio_id/id y estado/id. No se afirma una mejora de tiempo sin mediciones. |
| Transacciones | Lecturas readOnly; lote de registro atómico, COMMIT completo o ROLLBACK ante RuntimeException. |
| Swagger/OpenAPI | springdoc 3.1.1, UI y JSON; Authorize con JWT. La documentación es pública; las operaciones siguen protegidas. |
| Mejora visual | Filtros y controles flexibles para móvil; mensajes existentes conservados. |
| Registro | Login muestra “¿Nuevo usuario? Crear cuenta”, con RouterLink /registro. Ruta pública ya existente, comprobada en build. |

## 2. Arranque en Windows

Requiere JDK 21, Node compatible con Angular 22 y MySQL/MariaDB como antes.
Desde la raíz ProyectoMantenimiento:

```powershell
.\iniciar-backend.ps1
```

En otra terminal:

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Abrir http://localhost:4200/login y pulsar Crear cuenta. El registro público crea RESPONSABLE;
no permite elegir ADMIN o TECNICO. También se puede abrir directamente
http://localhost:4200/registro cuando ng serve está iniciado. Si aparece un error en esa URL,
conservar el mensaje exacto: la ruta está definida sin guard y el build genera su HTML.

Swagger: http://localhost:8080/swagger-ui/index.html
JSON OpenAPI: http://localhost:8080/v3/api-docs

## 3. Contrato paginado y compatibilidad

```http
GET /api/equipos/pagina?page=0&size=5&laboratorioId=1&estado=OPERATIVO&busqueda=computadora
Authorization: Bearer TOKEN
```

laboratorioId, estado y busqueda son opcionales. No usar laboratorioId=0 en HTTP;
Angular omite el parámetro para “Todos”. Se aceptan page >= 0 y size 1..100;
los valores inválidos devuelven 400; laboratorio inexistente devuelve 404.
La búsqueda ignora mayúsculas y trata %, _ y ! como caracteres literales.
Página fuera de rango: content vacío con los totales reales.

Respuesta: content, number (base cero), size, totalElements, totalPages, first y last.
La interfaz muestra páginas base uno. Al cambiar filtros/tamaño vuelve a la primera;
al borrar el último equipo de la última página vuelve a una página existente.

GET /api/equipos y GET /api/equipos/laboratorio/{id} conservan su respuesta de lista:
los selectores del módulo Solicitudes y clientes existentes siguen siendo compatibles.
La nueva pantalla Equipos utiliza el endpoint paginado.

## 4. Transacción por lote y prueba de integridad

Sólo ADMIN puede invocar POST /api/equipos/lote. Cuerpo:

```json
{
  "equipos": [
    {"codigoPatrimonial":"EQ-LOTE-01","nombre":"Monitor","marca":"Marca","modelo":"Modelo","estado":"OPERATIVO","laboratorioId":1},
    {"codigoPatrimonial":"EQ-LOTE-02","nombre":"Teclado","marca":"Marca","modelo":"Modelo","estado":"OPERATIVO","laboratorioId":1}
  ]
}
```

Cambiar laboratorioId por un ID existente y códigos por valores nuevos. Resultado esperado:
201 con ambos equipos. Si se repite el mismo código en el segundo elemento, el resultado
esperado es 409 y NO debe existir tampoco el primero. La inserción inicial con IDENTITY
se realiza durante la transacción, pero no se confirma si falla la siguiente.
No hay una bandera artificial de “forzar error” expuesta en producción.

La prueba OptimizacionIntegrationTest.falloDelSegundoEquipoRevierteElPrimero NO lleva
@Transactional en el test: comprueba desde una consulta posterior que el servicio revirtió
realmente la primera inserción. loteExitosoConfirmaTodosLosRegistros verifica COMMIT.
La limpieza elimina únicamente el laboratorio y los equipos únicos creados por esta clase.

## 5. Pruebas reproducibles sin afectar tu MySQL

Desde la raíz:

```powershell
.\verificar-optimizacion.ps1
```

O por separado:

```powershell
cd backend
.\mvnw.cmd "-Dspring.profiles.active=pruebas" test
```

El perfil pruebas usa H2 en memoria, modo MySQL y clave JWT exclusiva de pruebas. H2 tiene
scope test: no sustituye MySQL en el arranque normal. No importar el SQL para estas pruebas.
La primera ejecución necesita Internet para Maven. Los tests originales que crean cuentas
de demostración se ejecutan también dentro de esa base efímera.

En frontend:

```powershell
npm.cmd test -- --watch=false
npm.cmd run build
```

### Estado de verificación de esta entrega

- Angular: 18 pruebas aprobadas y build de producción correcto, con /registro generado.
- Backend: suite ampliada con pruebas de integración/HTTP, consulta SQL nativa y seis unitarias aisladas.
  NO ejecutados aquí: Maven no pudo conectar para descargar dependencias del proyecto.
  No se presentan como aprobados. Ejecutar el script anterior con JDK 21 y conexión a Maven.
- El perfil H2 comprueba integración lógica; repetir pruebas manuales de persistencia e índices
  sobre tu MySQL/MariaDB para obtener evidencias reales de tu entorno.

## 6. Cómo obtener evidencias para el informe

1. Como ADMIN, crear al menos 6 equipos de prueba en un laboratorio. Abrir Equipos, elegir 5;
   capturar primera y segunda página con indicador y total. Mostrar filtros y tamaño.
2. En DevTools > Network, capturar GET /api/equipos/pagina y respuesta: content y totalElements.
   Capturar también filtro de laboratorio/estado/búsqueda enviado al servidor.
3. Capturar EquipoRepository.buscarPagina y su JPQL/countQuery, EntityGraph y PageRequest
   del servicio. Para JPQL histórico, mostrar SolicitudMantenimientoRepository y Named Query.
4. En Swagger iniciar sesión usando POST /api/auth/login (Try it out). Copiar accessToken,
   pulsar Authorize y pegar únicamente el token. Ejecutar GET paginado; capturar 200.
   Sin token, ejecutar operación protegida y capturar 401. RESPONSABLE no puede registrar lote: 403.
5. Para COMMIT, ejecutar lote con códigos únicos y verificar los dos registros en MySQL.
   Para ROLLBACK, capturar antes/después de un lote cuyo segundo equipo repite el código del primero.
   Consultar SELECT id,codigo_patrimonial FROM equipo WHERE codigo_patrimonial IN (...);
   no deben aparecer registros del lote fallido. No usar códigos que ya existieran antes.
6. Ejecutar tests con perfil pruebas y capturar el resumen REAL. Adjuntar resultados esperados
   y obtenidos, fecha, entorno, errores y soluciones. No reutilizar este texto como si fuera ejecución.
7. Capturar Login con el enlace Crear cuenta y la navegación a Registro.

## 7. Fuentes técnicas

- Springdoc (compatibilidad y Swagger): https://springdoc.org/index.html
- Spring Data JPA: https://docs.spring.io/spring-data/jpa/reference/
- Spring Transactions: https://docs.spring.io/spring-framework/reference/data-access/transaction.html
