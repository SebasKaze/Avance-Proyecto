# SuperMarket Express — Backend API (Spring Boot)

API REST empresarial para la gestión de inventario y ventas de **SuperMarket Express**, conectada a **PostgreSQL en la nube (Supabase / YugabyteDB)**, con subida/descarga persistente de archivos, envío automático de correos vía **Gmail SMTP**, documentación interactiva con **Swagger UI (OpenAPI 3)** y empaquetado **Docker** listo para **Render / Fly.io / Azure**.

## Variables de entorno requeridas

Consulta `.env.example` como plantilla:

| Variable | Ejemplo / Descripción |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://<HOST-POOLER>:5432/postgres?sslmode=require` |
| `DB_USER` | `postgres.<TU_PROJECT_REF>` |
| `DB_PASS` | Contraseña de tu proyecto en Supabase |
| `MAIL_USER` | Tu cuenta de Gmail (`usuario@gmail.com`) |
| `MAIL_PASS` | Contraseña de Aplicación de Google (16 caracteres, requiere 2FA) |
| `MAIL_FROM` | *(Opcional)* Remitente (por defecto `MAIL_USER`) |
| `MAIL_ALERT_TO` | *(Opcional)* Correo que recibe alertas de stock bajo |
| `PORT` | *(Opcional)* Puerto HTTP (Render lo inyecta automáticamente; default `8080`) |

## Ejecución local

### Con Maven (Windows PowerShell)

```powershell
cd backend
$env:DB_URL="jdbc:postgresql://<HOST>:5432/postgres?sslmode=require"
$env:DB_USER="postgres.<TU_PROJECT_REF>"
$env:DB_PASS="TU_PASSWORD"
$env:MAIL_USER="tu.correo@gmail.com"
$env:MAIL_PASS="xxxx xxxx xxxx xxxx"
mvn spring-boot:run
```

### Con Docker (si no tienes Maven instalado en local)

```powershell
cd backend
docker build -t supermarket-api .
docker run --rm -p 8080:8080 --env-file .env supermarket-api
```

Una vez iniciado, abre en tu navegador:
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html` (o directamente `http://localhost:8080/`)
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Healthcheck:** `http://localhost:8080/api/health`

## Despliegue en Render

1. Sube el proyecto a un repositorio de GitHub (asegúrate de **no** subir `.env`).
2. En [render.com](https://render.com), crea **New → Web Service** y selecciona tu repositorio.
3. Configura:
   - **Root Directory:** `backend`
   - **Language / Runtime:** `Docker`
   - **Health Check Path:** `/api/health`
4. En **Environment Variables** agrega `DB_URL`, `DB_USER`, `DB_PASS`, `MAIL_USER` y `MAIL_PASS`.
5. Presiona **Deploy Web Service**. Al terminar, tu documentación interactiva quedará pública en `https://<tu-servicio>.onrender.com/swagger-ui/index.html`.
