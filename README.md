# Veterinaria San Marcos · Backend (Parcial 3)

**Curso:** DSY1104 · Desarrollo Fullstack II · Duoc UC · 2026
**Caso:** Veterinaria San Marcos (Forma A)
**Frontend:** https://github.com/eliasgonzalez22/veterinaria-sanmarcos-p2

| Integrante | Correo | GitHub |
|---|---|---|
| Elias Gonzalez Abraham Hernandez | eliaa.gonzalez@duocuc.cl | eliasgonzalez22 |
| Javier Ignacio Alegría Vargas | jav.alegria@duocuc.cl | jav-rgb |
| Sebastian Manuel Leon Rodriguez | sebas.leonr@duocuc.cl | sebastian5180 |

---

## Estado del trabajo (actualizado el sábado 28 de noviembre)

**Leyenda:** **Listo** = probado en Swagger y el dato queda guardado en MySQL · **En avance** = ruta y lógica creadas con commits, falta terminar o probar · **Pendiente** = aún no se empieza.

| Operación | Endpoint | Diseñado | Implementado | Probado | Estado |
|---|---|:-:|:-:|:-:|---|
| Tabla de usuarios (MySQL, persistente, clave con hash BCrypt) | `usuarios`, `roles` | ✅ | ✅ | ✅ | **Listo** |
| Inicio de sesión con JWT (error genérico si falla) | `POST /api/v1/auth/login` | ✅ | ✅ | ✅ | **Listo** |
| Registro (rol `DUENO` asignado por el servidor) | `POST /api/v1/auth/registro` | ✅ | ✅ | ✅ | **Listo** |
| Alta de usuario con rol (Administrador) | `POST /api/v1/usuarios` | ✅ | ✅ | ✅ | **Listo** |
| Listar usuarios (Administrador) | `GET /api/v1/usuarios` | ✅ | ✅ | ✅ | **Listo** |
| Ver usuario (el mismo o Administrador) | `GET /api/v1/usuarios/{id}`, `GET /api/v1/usuarios/yo` | ✅ | ✅ | ✅ | **Listo** |
| Modificar usuario (rol/estado solo Administrador) | `PUT /api/v1/usuarios/{id}` | ✅ | ✅ | ✅ | **Listo** |
| Eliminar = desactivar usuario (Administrador) | `DELETE /api/v1/usuarios/{id}` | ✅ | ✅ | ✅ | **Listo** |
| Rutas protegidas 401 / 403 | Filtro JWT + `SecurityConfig` | ✅ | ✅ | ✅ | **Listo** |
| Login y registro del frontend consumiendo la API (carga, éxito y error) | Repo frontend · [PR #3](https://github.com/eliasgonzalez22/veterinaria-sanmarcos-p2/pull/3) | ✅ | ✅ | ✅ | **Listo** |
| Sesión del frontend persistente al recargar y limpia al cerrar o vencer | Repo frontend (`sessionStorage`) | ✅ | ✅ | ✅ | **Listo** |
| Rutas y menús del frontend restringidos por rol | Repo frontend (`RutaProtegida`) | ✅ | ✅ | ✅ | **Listo** |
| Token con `iss` y `aud`, ruta `/auth/me` y límite de intentos de login (Guía 19) | `JwtService`, `AuthController`, `LoginAttemptService` | ✅ | ✅ | ⬜ | Por probar en EC2 |
| Rol y estado de la cuenta leídos desde MySQL en cada petición | `JwtAuthFilter` | ✅ | ✅ | ⬜ | Por probar en EC2 |
| Catálogo de servicios (consulta pública, cambios solo ADMINISTRADOR) | `/api/v1/servicios` | ✅ | ✅ | ⬜ | Por probar en EC2 |
| Citas (dueño ve solo las suyas, regla 409 de horario ocupado) | `/api/v1/citas` | ✅ | ✅ | ⬜ | Por probar en EC2 |
| Catálogo y citas del frontend consumiendo la API | Repo frontend | ✅ | ✅ | ⬜ | Por probar en EC2 |

### Pruebas realizadas (16-11-2026, backend en EC2 + MySQL en Docker)

| # | Prueba | Esperado | Obtenido |
|---|---|:-:|:-:|
| 1 | Registro de un usuario nuevo (queda con rol `DUENO`) | 201 | 201 ✅ |
| 2 | Registro con correo repetido | 409 | 409 ✅ |
| 3 | Registro con nombre, correo y clave inválidos (errores por campo) | 400 | 400 ✅ |
| 4 | Login correcto (token con vigencia de 3600 s) | 200 | 200 ✅ |
| 5 | Login con clave incorrecta / correo inexistente (mismo mensaje genérico) | 401 | 401 ✅ |
| 6 | Listar usuarios como Administrador | 200 | 200 ✅ |
| 7 | Listar usuarios como Dueño | 403 | 403 ✅ |
| 8 | Listar usuarios sin token | 401 | 401 ✅ |
| 9 | Token alterado | 401 | 401 ✅ |
| 10 | Dueño consulta la cuenta de otro usuario cambiando el id en la URL | 403 | 403 ✅ |
| 11 | Dueño modifica su propio nombre | 200 | 200 ✅ |
| 12 | Dueño intenta cambiarse el rol a Administrador | 403 | 403 ✅ |
| 13 | Administrador cambia el rol de un usuario | 200 | 200 ✅ |
| 14 | Dueño intenta eliminar un usuario | 403 | 403 ✅ |
| 15 | Administrador desactiva un usuario | 204 | 204 ✅ |
| 16 | Administrador intenta desactivar su propia cuenta | 409 | 409 ✅ |
| 17 | Login de un usuario desactivado | 401 | 401 ✅ |
| 18 | Consultar un usuario inexistente | 404 | 404 ✅ |

### Pruebas del alta de usuarios por el Administrador (17-11-2026)

| # | Prueba | Esperado | Obtenido |
|---|---|:-:|:-:|
| 19 | Administrador crea un usuario con rol `RECEPCIONISTA` | 201 | 201 ✅ |
| 20 | Administrador crea un usuario con correo repetido | 409 | 409 ✅ |
| 21 | Administrador crea un usuario con datos inválidos (errores por campo, incluido el rol vacío) | 400 | 400 ✅ |
| 22 | Administrador crea un usuario con un rol inexistente (`SUPERUSUARIO`) | 404 | 404 ✅ |
| 23 | Recepcionista intenta crear un usuario | 403 | 403 ✅ |
| 24 | Crear usuario sin token | 401 | 401 ✅ |
| 25 | El usuario creado inicia sesión y recibe su rol | 200 | 200 ✅ |
| 26 | Administrador desactiva el usuario de prueba | 204 | 204 ✅ |

### Pruebas de integración con el frontend React (17-11-2026, en el navegador)

| # | Prueba | Esperado | Obtenido |
|---|---|---|---|
| 27 | Login del dueño desde el formulario de React | `POST /auth/login` 200 y redirige a Mis citas | ✅ |
| 28 | Recargar la página con la sesión iniciada | La sesión se mantiene | ✅ |
| 29 | Login con clave incorrecta | "Correo o contraseña incorrectos" en la página, sin `alert()` | ✅ |
| 30 | Registro con un correo existente | "Ya existe una cuenta con ese correo" (409) | ✅ |
| 31 | Entrar a `/admin/usuarios` sin sesión, luego ingresar como Administrador | Va al login y vuelve a `/admin/usuarios` | ✅ |
| 32 | Lista de usuarios como Administrador | `GET /usuarios` con `Authorization: Bearer`, estado "Cargando..." y luego la tabla desde MySQL | ✅ |
| 33 | Cerrar sesión | Se borra el token de `sessionStorage` | ✅ |
| 34 | Recepcionista entra a `/admin/usuarios` | "No tienes permiso para ver esta página" | ✅ |
| 35 | Dueño entra a `/admin/usuarios` | "No tienes permiso para ver esta página" | ✅ |
| 36 | Backend sin respuesta | "No fue posible contactar la API..." | ✅ |

Pruebas unitarias del frontend: `npm run test:run`, 70 pruebas en verde (17 archivos), con mocks de Axios.

Usuarios de prueba que quedaron en la base de datos (desactivados): `prueba.avance@sanmarcos.cl` y `alta.admin@sanmarcos.cl`.

---

## Decisiones técnicas

| Tema | Decisión | Por qué |
|---|---|---|
| Framework | Spring Boot 3.3 (Java 17) | Lo pide el documento del caso (Forma A) y la pauta de la Coordinación. |
| Arquitectura | Un servicio Spring Boot con tres módulos: usuarios, servicios y citas | Las citas necesitan al dueño (usuario) y al servicio con claves foráneas reales, y así un solo token y una sola BD se despliegan en la EC2 del laboratorio. |
| Base de datos | MySQL 8, BD `sanmarcos_usuarios` | Relacional en servidor, preferida en el caso. `ddl-auto=update` conserva los datos al reiniciar. |
| Modelo | Tablas `roles`, `usuarios`, `servicios` y `citas` (FK `rol_id`, `dueno_id`, `servicio_id`) | 3FN: el rol, el dueño y el servicio no se repiten en cada fila. |
| Contraseñas | BCrypt (`BCryptPasswordEncoder`) | Hash con sal aleatoria; la clave nunca se guarda ni se devuelve. |
| Autenticación | JWT HS256 (jjwt 0.12), vigencia 60 min | API sin estado: cada petición trae `Authorization: Bearer <token>`. |
| Roles | `ADMINISTRADOR`, `RECEPCIONISTA`, `DUENO` | Roles mínimos del caso. El registro público siempre crea `DUENO`. |
| Eliminar | Borrado lógico (`activo = false`) | No se pierde el historial de citas del usuario. Un usuario inactivo no puede iniciar sesión. |
| Errores | JSON único (`estado`, `error`, `mensaje`, `ruta`, `fecha`, `errores`) | 400 dato inválido, 401 sin token / vencido, 403 rol insuficiente, 404 no existe, 409 conflicto. |
| Documentación | springdoc-openapi (Swagger UI) | Se documenta y prueba la API con el botón **Authorize**. |
| Secretos | Variables de entorno (`DB_PASSWORD`, `JWT_SECRET`) | No hay claves ni archivos `.env` en el repositorio. |

---

## Modelo entidad-relación

```mermaid
erDiagram
    ROLES ||--o{ USUARIOS : "tiene"
    ROLES {
        BIGINT id PK
        VARCHAR nombre UK "ADMINISTRADOR | RECEPCIONISTA | DUENO"
        VARCHAR descripcion
    }
    USUARIOS {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR email UK
        VARCHAR clave_hash "BCrypt"
        BIGINT rol_id FK
        BIT activo
        DATETIME fecha_creacion
        DATETIME fecha_actualizacion
    }
```

Script de referencia: [`ms-usuarios/db/schema.sql`](ms-usuarios/db/schema.sql).

## Diagrama de secuencia: inicio de sesión y ruta protegida

```mermaid
sequenceDiagram
    actor U as Usuario
    participant F as React (frontend)
    participant A as AuthController
    participant S as AuthService
    participant DB as MySQL
    participant J as JwtAuthFilter

    U->>F: correo + contraseña
    F->>A: POST /api/v1/auth/login
    A->>S: login(req)
    S->>DB: SELECT usuario WHERE email = ?
    DB-->>S: usuario + clave_hash
    S->>S: BCrypt.matches(clave, clave_hash)
    alt credenciales correctas
        S-->>F: 200 { token, expiraEnSegundos, usuario }
    else incorrectas o cuenta inactiva
        S-->>F: 401 "Correo o contrasena incorrectos"
    end
    F->>J: GET /api/v1/usuarios (Authorization: Bearer token)
    J->>J: verifica firma y vencimiento
    alt token válido y rol ADMINISTRADOR
        J-->>F: 200 lista de usuarios
    else sin token / alterado / vencido
        J-->>F: 401
    else rol insuficiente
        J-->>F: 403
    end
```

---

## Endpoints (`ms-usuarios`, puerto 8081)

| Método | Ruta | Acceso | Respuestas |
|---|---|---|---|
| POST | `/api/v1/auth/registro` | Público | 201, 400, 409 |
| POST | `/api/v1/auth/login` | Público | 200, 400, 401 |
| GET | `/api/v1/usuarios/yo` | Con token | 200, 401 |
| GET | `/api/v1/usuarios` | ADMINISTRADOR | 200, 401, 403 |
| GET | `/api/v1/usuarios/{id}` | El mismo usuario o ADMINISTRADOR | 200, 401, 403, 404 |
| POST | `/api/v1/usuarios` | ADMINISTRADOR | 201, 400, 401, 403, 409 |
| PUT | `/api/v1/usuarios/{id}` | El mismo usuario (nombre, correo, clave) o ADMINISTRADOR (además rol y activo) | 200, 400, 401, 403, 404, 409 |
| DELETE | `/api/v1/usuarios/{id}` | ADMINISTRADOR (desactiva) | 204, 401, 403, 404, 409 |
| GET | `/api/v1/auth/me` | Con token | 200, 401 |
| GET | `/api/v1/servicios`, `/api/v1/servicios/{id}` | Público | 200, 404 |
| POST | `/api/v1/servicios` | ADMINISTRADOR | 201, 400, 401, 403, 409 |
| PUT | `/api/v1/servicios/{id}` | ADMINISTRADOR | 200, 400, 401, 403, 404, 409 |
| DELETE | `/api/v1/servicios/{id}` | ADMINISTRADOR (desactiva) | 204, 401, 403, 404 |
| GET | `/api/v1/citas` | Con token (DUENO ve solo las suyas; RECEPCIONISTA y ADMINISTRADOR ven todas) | 200, 401 |
| GET | `/api/v1/citas/{id}` | Dueño de la cita, RECEPCIONISTA o ADMINISTRADOR | 200, 401, 403, 404 |
| POST | `/api/v1/citas` | Con token | 201, 400, 401, 404, 409 |
| PATCH | `/api/v1/citas/{id}/estado` | RECEPCIONISTA/ADMINISTRADOR (cualquier estado); DUENO solo `CANCELADA` | 200, 400, 401, 403, 404, 409 |

**Reglas de citas:** horario de 09:00 a 19:00; no se agenda ni se reprograma en un horario ocupado (409); no se confirma una cita si ya hay otra confirmada a la misma hora (409); una cita `ATENDIDA` o `CANCELADA` ya no cambia (400).

**Swagger (entrega del 29-11-2026):** http://54.160.203.202:8081/swagger-ui.html

**Frontend desplegado:** http://54.160.203.202:5173

La IP pública cambia cada vez que se inicia el laboratorio de AWS Academy; `despliegue/ver-direcciones.sh` muestra la actual.

---

## Cómo ejecutarlo

### Requisitos
Java 17+, Maven 3.9+, MySQL 8 (o Docker).

### 1. Base de datos
```bash
export DB_PASSWORD='una_clave_local'
docker compose up -d          # MySQL en el puerto 3306 con volumen persistente
```
(Si ya tienes MySQL instalado, basta con que exista el usuario; la BD se crea sola.)

### 2. Variables de entorno
| Variable | Ejemplo | Obligatoria |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/sanmarcos_usuarios?createDatabaseIfNotExist=true` | No (ese es el valor por defecto) |
| `DB_USER` | `root` | No |
| `DB_PASSWORD` | la misma del paso 1 | Sí |
| `JWT_SECRET` | texto aleatorio de 32+ caracteres | Recomendado (si falta, se genera uno al iniciar) |
| `CORS_ORIGINS` | `http://localhost:5173,http://<IP-EC2>:5173` | No |
| `SEED_CLAVE` | clave de los usuarios de prueba (por defecto `123456`) | No |

Generar un secreto: `openssl rand -base64 48`

### 3. Ejecutar
```bash
cd ms-usuarios
mvn spring-boot:run
```
Abrir `http://localhost:8081/swagger-ui.html`.

### Usuarios de prueba (se crean solos al iniciar)
| Correo | Rol |
|---|---|
| admin@sanmarcos.cl | ADMINISTRADOR |
| recepcion@sanmarcos.cl | RECEPCIONISTA |
| dueno@sanmarcos.cl | DUENO |

Clave: el valor de `SEED_CLAVE`. Son datos de demostración, no cuentas reales.

### Probar en Swagger
1. `POST /api/v1/auth/login` con `{"email":"admin@sanmarcos.cl","clave":"123456"}` → copiar `token`.
2. Botón **Authorize** → pegar el token.
3. `GET /api/v1/usuarios` → 200. Repetir con el token de `dueno@sanmarcos.cl` → 403. Sin token → 401.
4. Reiniciar el backend y volver a listar: los usuarios siguen ahí (persistencia real).

---

## Seguridad: decisiones y pendientes

### Contraseñas
- **Algoritmo:** BCrypt, con `BCryptPasswordEncoder` de Spring Security y factor de costo 10 (el valor por defecto). Cada hash lleva una sal aleatoria, así que dos usuarios con la misma clave tienen hashes distintos, y el costo hace lento un ataque de fuerza bruta.
- **Por qué es adecuado:** OWASP prefiere Argon2id, pero acepta bcrypt con un factor de trabajo de 10 o más y un límite de 72 bytes por contraseña. Por eso el DTO limita la clave a 72 caracteres. BCrypt viene incluido en Spring Security, sin dependencias extra.
- La clave nunca se devuelve en la API ni se escribe en los registros (`UsuarioResponse` no tiene el campo).

### Token y sesión
- **JWT HS256** firmado con `JWT_SECRET` (variable de entorno, mínimo 32 caracteres, fuera del repositorio). Lleva `sub` (correo), `id`, `rol`, `nombre`, `iat` y `exp`.
- **Vigencia de 60 minutos:** cubre una jornada de atención en la recepción sin pedir login a cada rato, y limita el tiempo de uso de un token robado. Sin token de renovación: al vencer, se vuelve a iniciar sesión.
- **Verificación en cada solicitud:** `JwtAuthFilter` comprueba la firma, el vencimiento, `iss` y `aud`. Después **lee el usuario desde MySQL**: el rol que se aplica es el de la base de datos, no el escrito en el token, y si la cuenta está desactivada responde 401. `SecurityConfig` y los servicios comprueban el rol y la propiedad del registro (401 o 403).
- **Cambios del administrador al instante:** si el administrador cambia el rol de alguien o desactiva su cuenta, el cambio se aplica en la siguiente petición de esa persona, sin esperar a que el token venza. El frontend además pide `/auth/me` al cargar para mostrar el rol actual.
- **Cerrar sesión:** el frontend borra el token. Una copia ya emitida de una cuenta activa sigue valiendo hasta su `exp`, porque no hay lista de tokens revocados.

### Pendientes conocidos (no implementados todavía)
| Control | Estado | Plan |
|---|---|---|
| Claims `iss` y `aud` verificados en el token | Implementado | `JwtService` los agrega y los exige al validar. |
| Límite de intentos de login | Implementado | `LoginAttemptService`: 5 fallos seguidos por correo e IP bloquean 5 minutos (429). |
| HTTPS | Pendiente | Hoy la demo corre por HTTP en la EC2. En producción iría detrás de un balanceador o proxy con certificado TLS. |
| Revocación de tokens | Pendiente | Lista de tokens revocados o vigencia más corta con token de renovación. |
| Usuarios de prueba | Solo demo | Se crean con la clave de `SEED_CLAVE`. En producción se usa `SEED_HABILITADO=false`. |

Fuentes: [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html) · [OWASP REST Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html) · [Spring Security: BCryptPasswordEncoder](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)

## Despliegue en la EC2 (demo con IP pública)

El script `despliegue/instalar-servicios.sh` deja todo como **servicios de systemd** que arrancan solos al encender la instancia:

| Servicio | Qué corre | Puerto |
|---|---|---|
| `docker` + contenedor `sanmarcos-mysql-usuarios` | MySQL 8 con volumen persistente | 3306 (solo dentro de la EC2) |
| `vsm-backend` | `java -jar ms-usuarios-0.1.0.jar` | 8081 |
| `vsm-frontend` | `vite preview` con el frontend compilado | 5173 |

```bash
# Una sola vez (compila backend y frontend, y crea los servicios)
bash ~/veterinaria-sanmarcos-p3-backend/despliegue/instalar-servicios.sh

# Cada vez que se inicia el laboratorio: muestra el estado y las direcciones con la IP actual
bash ~/veterinaria-sanmarcos-p3-backend/despliegue/ver-direcciones.sh
```

- **Independiente de la IP:** el frontend llama a la API con la ruta relativa `/api/v1` y `vite preview` la reenvía al backend de la misma instancia (proxy en `vite.config.js` del frontend). Así la compilación sirve aunque la IP pública cambie al reiniciar el laboratorio.
- **Secretos:** `DB_PASSWORD` y `JWT_SECRET` se leen de `/etc/veterinaria-sanmarcos.env` (permisos 600), generado desde `~/sanmarcos-env.sh`. No están en el repositorio.
- **Grupo de seguridad:** TCP 5173 (frontend) y 8081 (Swagger) abiertos; 3306 cerrado.
- **Revisar errores:** `sudo journalctl -u vsm-backend -n 50` o `sudo journalctl -u vsm-frontend -n 50`.

## Estructura

```
ms-usuarios/
├── db/schema.sql                      Modelo de referencia
├── pom.xml
└── src/main/java/cl/duoc/sanmarcos/usuarios/
    ├── config/        SecurityConfig, OpenApiConfig, DataInitializer, CatalogoInicial
    ├── controller/    AuthController, UsuarioController, ServicioController, CitaController
    ├── dto/           Request/Response (validación con @Valid)
    ├── exception/     Errores JSON y GlobalExceptionHandler
    ├── model/         Usuario, Rol, RolNombre, Servicio, Cita, EstadoCita
    ├── repository/    Usuario, Rol, Servicio y Cita (Spring Data JPA)
    ├── security/      JwtService, JwtAuthFilter, LoginAttemptService, RespuestasSeguridad
    └── service/       AuthService, UsuarioService, ServicioService, CitaService (lógica y permisos)
```
