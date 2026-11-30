# Cotizador — Sistema de cotizaciones para profesionales

Aplicación web para que profesionales de cualquier área creen cotizaciones, las guarden en PostgreSQL y las descarguen en PDF.

**Stack:** Java 21 · Spring Boot 3.3 · Spring Security · Spring Data JPA · Thymeleaf + Bootstrap 5 · PostgreSQL · OpenPDF · Docker · Render

## Funcionalidades

- Registro abierto e inicio de sesión (contraseñas cifradas con BCrypt).
- Perfil del profesional (nombre, profesión, documento, contacto). Estos datos salen en el PDF.
- CRUD de cotizaciones: cliente, ítems dinámicos, descuento %, IVA %, validez, forma de pago, observaciones y estado.
- Cálculo automático de subtotal, descuento, IVA y total (en vivo en el navegador y verificado en el servidor).
- Consecutivo por profesional: `COT-0001`, `COT-0002`, …
- Descarga o vista del PDF de cada cotización.
- Cada profesional solo ve sus propias cotizaciones.

## Estructura

```
cotizador/
├── Dockerfile                  # Build multi-etapa (Maven -> JRE)
├── render.yaml                 # Blueprint: crea BD + servicio web en Render
├── pom.xml
└── src/main/
    ├── java/com/cotizador/
    │   ├── config/SecurityConfig.java
    │   ├── controller/         # Auth, Cotizacion, Perfil, GlobalModel
    │   ├── dto/                # Formularios con validaciones
    │   ├── model/              # Usuario, Cotizacion, ItemCotizacion, EstadoCotizacion
    │   ├── repository/
    │   ├── service/            # UsuarioService, CotizacionService, PdfService
    │   └── util/Formato.java   # Formato de moneda y fechas (es-CO)
    └── resources/
        ├── application.properties       # PostgreSQL (variables de entorno)
        ├── application-dev.properties   # H2 en memoria para pruebas locales
        ├── templates/                   # Vistas Thymeleaf
        └── static/                      # CSS y JS
```

## Modelo de datos

| Tabla | Campos principales |
|---|---|
| `usuarios` | id, email (único), password, nombre, profesion, documento, telefono, direccion, ciudad, fecha_registro |
| `cotizaciones` | id, usuario_id (FK), numero, titulo, cliente_*, fecha_emision, fecha_validez, estado, forma_pago, observaciones, descuento_porcentaje, iva_porcentaje, subtotal, descuento_valor, iva_valor, total |
| `items_cotizacion` | id, cotizacion_id (FK), orden, descripcion, unidad, cantidad, precio_unitario, subtotal |

Las tablas se crean solas al arrancar (`spring.jpa.hibernate.ddl-auto=update`).

---

## Correr en local

Requisitos: **JDK 21** y **Maven 3.9+** (o usar el IDE: IntelliJ, VS Code con Extension Pack for Java).

**Opción A: sin instalar PostgreSQL (H2 en memoria, los datos se borran al cerrar):**

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Opción B: con PostgreSQL local:**

```sql
CREATE DATABASE cotizador;
```

```bash
# Por defecto usa localhost:5432, usuario postgres / clave postgres
mvn spring-boot:run
# Si tus credenciales son otras:
DB_USER=miusuario DB_PASSWORD=miclave mvn spring-boot:run
```

Abrir <http://localhost:8080>, crear una cuenta, completar el perfil y crear una cotización.

---

## Despliegue en Render (paso a paso)

### 1. Subir el proyecto a GitHub

```bash
cd cotizador
git init
git add .
git commit -m "Sistema de cotizaciones"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/cotizador.git
git push -u origin main
```

> `render.yaml` y `Dockerfile` deben quedar en la **raíz** del repositorio.

### 2. Crear cuenta en Render

Entrar a <https://render.com> e iniciar sesión **con GitHub**. Así Render puede ver los repositorios.

### 3. Crear el Blueprint

1. En el Dashboard: **New +** → **Blueprint**.
2. Conectar el repositorio `cotizador`.
3. Render lee `render.yaml` y muestra lo que va a crear:
   - `cotizador-db`: PostgreSQL (plan Free)
   - `cotizador`: Web Service con Docker (plan Free)
4. Clic en **Apply** / **Deploy Blueprint**.

Render crea primero la base de datos y luego construye la imagen Docker. **El primer build tarda entre 5 y 10 minutos**, porque Maven descarga todas las dependencias.

### 4. Verificar

- En el servicio `cotizador` → pestaña **Logs** debe aparecer `Started CotizadorApplication`.
- Abrir la URL que da Render (algo como `https://cotizador-xxxx.onrender.com`).
- Crear una cuenta → completar el perfil → crear una cotización → descargar el PDF.

### 5. Actualizaciones

Cada `git push` a `main` redespliega la app automáticamente.

### Cómo se conecta la BD

`render.yaml` toma host, puerto, nombre, usuario y contraseña de `cotizador-db` y se los pasa a la app como `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD`. `application.properties` arma con ellas la URL JDBC. No hay que copiar credenciales a mano.

### Alternativa sin Blueprint (manual)

1. **New + → PostgreSQL**: nombre `cotizador-db`, plan Free, región Virginia. Crear.
2. **New + → Web Service**: conectar el repo, *Language* **Docker**, plan Free, la misma región.
3. En **Environment** agregar `DB_HOST`, `DB_PORT` (5432), `DB_NAME`, `DB_USER` y `DB_PASSWORD`. Copiarlos de la sección **Connections** de la BD; usar el host del *Internal Database URL*.
4. En **Settings → Health Check Path** poner `/health`.

---

## Limitaciones del plan gratis de Render

| Situación | Qué pasa | Qué hacer |
|---|---|---|
| 15 min sin visitas | El servicio se duerme | La primera visita tarda ~30–60 s en despertar. Abrir la app unos minutos antes de presentar. |
| BD Free | **Expira a los 30 días** de creada (luego hay 14 días de gracia antes de borrarse) | Para una demo alcanza. Si se necesita más tiempo, usar una BD gratis de Neon o Supabase y poner sus datos en las variables `DB_*`. |
| 512 MB RAM | Spring Boot entra, pero justo | El `Dockerfile` ya trae ajustes de memoria (`JAVA_OPTS`). |

## Problemas comunes

- **El build falla en Render:** revisar los *Logs* del deploy. Probar antes `mvn clean package` en local.
- **`Connection refused` a la BD:** la BD y el servicio deben estar en la **misma región**, y `DB_HOST` debe ser el host interno.
- **`Out of memory` / el servicio se reinicia:** confirmar que `JAVA_OPTS` del Dockerfile está activo.
- **Página de error 403 al enviar un formulario:** los formularios deben usar `th:action` (agrega el token CSRF automáticamente).
