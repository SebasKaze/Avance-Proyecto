# SuperMarket Express — Documentación del Sistema Completo

Resumen integral de la arquitectura, integración Frontend–Backend, funcionalidades, base de datos PostgreSQL (persistencia de datos y archivos) y guía de pruebas para ambos entornos.

---

## 1. Arquitectura e Integración Frontend–Backend

El proyecto **SuperMarket Express** sigue una arquitectura cliente-servidor desacoplada:

- **Frontend (`frontend/`):** SPA desarrollada en **Angular 22** (*Standalone Components*, *Signals* y *lazy loading* por ruta) con **Angular Material 22 (M3)**, ejecutándose en local en `http://localhost:4200`.
- **Backend (`backend/`):** API REST en **Spring Boot 3.5.7 (Java 21)**, expuesta en `http://localhost:8080` (o en Render en producción), con CORS habilitado para `GET, POST, PUT, PATCH, DELETE, OPTIONS` (`backend/src/main/java/com/supermarket/config/WebConfig.java`) y documentación interactiva OpenAPI 3 / Swagger UI.
- **Base de Datos:** **PostgreSQL 15+** en la nube (Supabase Session Pooler / YugabyteDB YSQL).

```mermaid
flowchart LR
    UI["Angular 22 + Angular Material\n(http://localhost:4200)"]
    INT["apiErrorInterceptor\n+ 8 Servicios HTTP"]
    API["Spring Boot 3.5.7 REST API\n(http://localhost:8080)"]
    DB[("PostgreSQL 15+ (Supabase)\n7 Tablas + BYTEA")]
    SMTP["Gmail SMTP\n(Tickets y Alertas)"]

    UI --> INT
    INT -- "JSON / Multipart (CORS)" --> API
    API -- "JPA / Hibernate + HikariCP (SSL)" --> DB
    API -- "JavaMailSender (STARTTLS)" --> SMTP
```

### Flujo de comunicación en tiempo de ejecución

1. **Resolución de URL base:** Todos los servicios consumen el token `API_BASE_URL` (`frontend/src/app/core/config/api.config.ts`), alimentado desde `frontend/src/environments/environment.ts` en desarrollo (`http://localhost:8080`) y `frontend/src/environments/environment.prod.ts` al compilar para producción.
2. **Capa de servicios tipados:** Cada controlador Spring cuenta con un servicio Angular espejo en `frontend/src/app/core/services/` que intercambia objetos tipados definidos en `frontend/src/app/core/models/api.models.ts` (alineados con los DTOs `record` de Java).
3. **Monitoreo de salud en vivo:** Al iniciar el shell principal (`frontend/src/app/app.ts`), la barra superior consulta `GET /api/health` y muestra el indicador en tiempo real (**API en línea** / **API sin conexión**), con recarga manual en un clic.
4. **Manejo centralizado de errores:** Todas las solicitudes pasan por `frontend/src/app/core/interceptors/api-error.interceptor.ts`. Ante cualquier `ApiError` emitido por `GlobalExceptionHandler.java`, el frontend notifica con `MatSnackBar`:
   - **`400 Bad Request`:** despliega el detalle por campo de `fieldErrors` o reglas de negocio (ej. stock insuficiente).
   - **`404 Not Found`:** recurso, folio o código de barras inexistente.
   - **`409 Conflict`:** valores duplicados (RFC/CURP, código de barras, categoría) o eliminación bloqueada por integridad referencial.
   - **`413 Payload Too Large`:** archivo mayor a 5 MB.
   - **`status 0`:** servidor inaccesible o apagado.

---

## 2. Funcionalidades del Software Completo

| Módulo | Ruta Frontend | Endpoints Backend | Funcionalidades clave |
| :--- | :--- | :--- | :--- |
| **Dashboard** | `/dashboard` | `GET /api/productos`, `?soloStockBajo=true`, `GET /api/ventas`, `GET /api/clientes`, `PATCH /api/productos/{id}/stock` | KPIs globales (productos, alertas de stock bajo, ingresos acumulados, clientes), tabla de últimas 6 ventas y **entrada rápida de +10 unidades** para productos en alerta. |
| **Punto de Venta (POS)** | `/pos` | `GET /api/productos/codigo/{codigo}`, `GET /api/productos`, `GET /api/clientes`, `POST /api/ventas` | Escaneo/búsqueda por código de barras, catálogo rápido, control de cantidades sin exceder stock disponible, selección de cliente y método de pago (`EFECTIVO`, `TARJETA`, `TRANSFERENCIA`), cálculo en vivo de Subtotal + IVA (16%) + Total, emisión de ticket con folio `V-YYYY-XXXX` e indicador de envío por correo. |
| **Historial de Ventas** | `/ventas` | `GET /api/ventas`, `?idCliente`, `GET /api/ventas/folio/{folio}`, `GET /api/ventas/{id}`, `DELETE /api/ventas/{id}` | Listado filtrable por cliente, búsqueda exacta por folio, modal de **ticket imprimible** con detalle de partidas y eliminación en cascada (con advertencia explícita de que no revierte el inventario). |
| **Productos e Inventario** | `/productos` | `GET/POST/PUT/DELETE /api/productos`, `GET /codigo/{codigo}`, `PATCH /{id}/stock` | CRUD completo, filtros por categoría, proveedor y stock bajo, consulta exacta por código de barras, modal de **ajuste de stock** (entradas/salidas impidiendo stock negativo) y enlace directo a archivos adjuntos del producto. |
| **Categorías** | `/categorias` | `GET/POST/PUT/DELETE /api/categorias` (`?soloActivas`) | Administración del catálogo de categorías con interruptor para mostrar solo las activas y control de unicidad de nombre. |
| **Proveedores** | `/proveedores` | `GET/POST/PUT/DELETE /api/proveedores` | Gestión de proveedores mayoristas con validación de RFC (12–13 caracteres, único), teléfono, correo corporativo y dirección. |
| **Clientes** | `/clientes` | `GET/POST/PUT/DELETE /api/clientes` | Padrón de clientes con RFC/CURP único, correo electrónico para envío automático de tickets digitales y enlace directo a sus compras (`/ventas?idCliente=...`). |
| **Gestión de Archivos** | `/archivos` | `POST /api/archivos`, `GET /api/archivos`, `GET /{id}/descargar`, `DELETE /{id}` | Subida de imágenes, PDFs y comprobantes (máx. 5 MB con validación en cliente y servidor), asociación opcional a producto, filtrado por producto, **vista previa inline** (`attachment=false`), descarga directa (`attachment=true`) y eliminación permanente. |
| **Notificaciones SMTP** | `/notificaciones` | `POST /api/notificaciones/correo` | Envío manual de correos HTML mediante Gmail SMTP (complementando el envío automático de **tickets al cliente** y **alertas de stock bajo** tras cada venta). |

---

## 3. Base de Datos: Diseño, Datos y Almacenamiento de Archivos

### Motor y Configuración de Conexión

- **Motor:** PostgreSQL 15+ en la nube (**Supabase Session Pooler**, puerto `5432`, compatible con YugabyteDB YSQL) con conexión TLS obligatoria (`sslmode=require`).
- **Pool y ORM (`backend/src/main/resources/application.properties`):**
  - **HikariCP:** `maximum-pool-size=5`, `minimum-idle=1` (optimizado para entornos gratuitos en Supabase/Render).
  - **Hibernate / JPA:** `spring.jpa.hibernate.ddl-auto=validate` y `spring.jpa.open-in-view=false`, validando el esquema sin modificar tablas automáticamente.

### Modelo Relacional (3FN — 7 Tablas)

Definido en `schema_and_data_postgres.sql`, con llaves primarias `INT GENERATED BY DEFAULT AS IDENTITY` e **índices explícitos** sobre todas las llaves foráneas:

| Tabla | Columnas principales | Restricciones e Integridad Referencial |
| :--- | :--- | :--- |
| **`categoria`** | `id_categoria`, `nombre`, `descripcion`, `estado` | `UNIQUE (nombre)` |
| **`proveedor`** | `id_proveedor`, `rfc`, `razon_social`, `telefono`, `email`, `direccion` | `UNIQUE (rfc)` |
| **`producto`** | `id_producto`, `codigo_barras`, `nombre`, `precio_unitario`, `stock_actual`, `stock_minimo`, `id_categoria`, `id_proveedor` | `UNIQUE (codigo_barras)`, `CHECK (precio_unitario > 0)`, `CHECK (stock_actual >= 0)`, FKs a `categoria` y `proveedor` con `ON DELETE RESTRICT` |
| **`cliente`** | `id_cliente`, `rfc_o_curp`, `nombre`, `apellido_paterno`, `apellido_materno`, `telefono`, `email` | `UNIQUE (rfc_o_curp)` |
| **`venta`** | `id_venta`, `folio`, `fecha_registro`, `subtotal`, `iva`, `total`, `metodo_pago`, `id_cliente` | `UNIQUE (folio)`, `CHECK (metodo_pago IN ('EFECTIVO','TARJETA','TRANSFERENCIA'))`, FK a `cliente` con `ON DELETE RESTRICT` |
| **`detalle_venta`** | `id_detalle`, `id_venta`, `id_producto`, `cantidad`, `precio_unitario`, `importe` | `CHECK (cantidad > 0)`, FK a `venta` con `ON DELETE CASCADE`, FK a `producto` con `ON DELETE RESTRICT` |
| **`archivo`** | `id_archivo`, `nombre_original`, `tipo_contenido`, `tamano_bytes`, `datos (BYTEA)`, `fecha_subida`, `id_producto` | `CHECK (tamano_bytes > 0)`, FK opcional a `producto` con `ON DELETE SET NULL` |

### Cómo se guardan los datos transaccionales

- Al registrar una venta (`POST /api/ventas`), `VentaService.create()` ejecuta una transacción atómica (`@Transactional`):
  1. Verifica existencia del cliente y de cada producto.
  2. Valida que haya stock suficiente y descuenta `stock_actual` en `producto`.
  3. **Congela el `precio_unitario` histórico** dentro de `detalle_venta`, evitando que cambios posteriores de precio modifiquen tickets pasados.
  4. Calcula `subtotal`, `iva` (16%) y `total` con redondeo `HALF_UP` y genera un folio único consecutivo (`V-YYYY-XXXX`).
  5. Dispara las notificaciones SMTP (ticket al cliente y alerta de stock bajo) sin revertir la venta si ocurre una falla externa de correo.

### Cómo se guardan y sirven los archivos

- **Almacenamiento binario en `BYTEA`:** En lugar de depender del sistema de archivos local (efímero en contenedores como Render), los archivos se persisten directamente en la columna `datos BYTEA` de la tabla `archivo` (`Archivo.java`), con un límite de **5 MB** (`max-file-size=5MB`, `max-request-size=6MB`).
- **Consultas optimizadas de metadatos:** `GET /api/archivos` utiliza proyecciones JPQL (`ArchivoMetadata` en `ArchivoRepository.java`) que recuperan únicamente metadatos (`id`, nombre, tipo MIME, tamaño, fecha, `idProducto`), evitando cargar los blobs binarios al listar.
- **Vista previa y descarga:** `GET /api/archivos/{id}/descargar` carga el binario, respeta el `Content-Type` original y entrega `Content-Disposition: inline` (`attachment=false`) para vista previa en el navegador o `Content-Disposition: attachment` (`attachment=true`) para descarga directa. Si se elimina el producto relacionado, el archivo se conserva con `id_producto = NULL` (`ON DELETE SET NULL`).

---

## 4. Cómo Probar Ambos Entornos (Backend + Frontend)

### Paso 1: Configurar variables de entorno y base de datos

1. Crea `backend/.env` con las variables requeridas (sin comillas):
   - `PORT=8080`
   - `DB_URL=jdbc:postgresql://<HOST-POOLER>:5432/postgres?sslmode=require`
   - `DB_USER=postgres.<PROJECT_REF>`
   - `DB_PASS=<PASSWORD_SUPABASE>`
   - `MAIL_ENABLED=true`
   - `MAIL_USER=<CUENTA_GMAIL>`
   - `MAIL_PASS=<APP_PASSWORD_16_CHARS>`
   - `MAIL_FROM=<REMITENTE>`
   - `MAIL_ALERT_TO=<CORREO_ALERTAS_STOCK>`
   > **Nota de seguridad:** No subas `backend/.env` a Git y evita conservar credenciales reales dentro de `backend/.env.example`.
2. Si tu base de datos está vacía, ejecuta `schema_and_data_postgres.sql` en el SQL Editor de Supabase (crea el esquema, índices y datos semilla iniciales).

### Paso 2: Levantar y verificar el Backend (Terminal 1)

**Opción A — Maven:**
```powershell
cd backend
mvn spring-boot:run
```

**Opción B — Docker:**
```powershell
cd backend
docker build -t supermarket-api .
docker run --rm -p 8080:8080 --env-file .env supermarket-api
```

**Verificación rápida:**
- Healthcheck: `http://localhost:8080/api/health` → debe retornar `{"status":"UP", ...}`.
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`.

### Paso 3: Levantar y verificar el Frontend (Terminal 2)

```powershell
cd frontend
npm install   # necesario solo la primera vez
npm start
```

1. Abre `http://localhost:4200`.
2. Confirma que el indicador en la esquina superior derecha muestre **API en línea** en color verde.
3. *(Opcional — apuntar a Render)*: actualiza `apiUrl` en `frontend/src/environments/environment.ts` (desarrollo) o `frontend/src/environments/environment.prod.ts` (producción) con tu URL `https://<tu-servicio>.onrender.com`.

### Paso 4: Ejecutar pruebas automatizadas y compilación

**Frontend (22 pruebas unitarias con Vitest + build de producción):**
```powershell
cd frontend
npm test -- --watch=false
npm run build
```

**Backend (pruebas Maven):**
```powershell
cd backend
mvn test
```

### Paso 5: Guion de prueba integral End-to-End

1. **Dashboard (`/dashboard`):** Comprueba los KPIs cargados desde la base de datos y prueba el botón `+10 u.` en un producto con stock bajo.
2. **Catálogos (`/categorias`, `/proveedores`, `/clientes`):** Crea una categoría, un proveedor y un cliente con un correo propio para validar la recepción del ticket.
3. **Productos (`/productos`):** Registra un producto nuevo, prueba la búsqueda exacta por código de barras (ej. `7501020512341`), ajusta el stock desde el botón de ajuste y confirma que impida resultados negativos.
4. **Archivos (`/archivos`):** Sube una imagen o PDF (< 5 MB) asociado a un producto, prueba la vista previa inline y la descarga, e intenta seleccionar un archivo > 5 MB para verificar el rechazo preventivo en cliente.
5. **Punto de Venta (`/pos`):** Escanea un código de barras, arma el carrito, selecciona cliente y método de pago, y registra la venta. Verifica:
   - Generación del folio `V-2026-XXXX` y estado de `correoEnviado`.
   - Descuento real de `stockActual` al recargar `/productos`.
   - Recepción del ticket HTML en el correo del cliente (y alerta en `MAIL_ALERT_TO` si algún producto quedó en o debajo de `stockMinimo`).
6. **Historial y Conflictos (`/ventas` y `/categorias`):** Busca el folio en `/ventas`, abre el ticket imprimible, e intenta eliminar una categoría con productos en `/categorias` para comprobar la notificación de error `409 Conflict`.
7. **Notificaciones (`/notificaciones`):** Envía un correo manual de prueba y verifica la tarjeta de confirmación SMTP.
