# CableVisión Holding — Sistema de Gestión de Holding Empresarial

Sistema web para la administración de un holding de empresas, desarrollado como trabajo práctico final de la materia **Desarrollo de Aplicaciones con Java**.

Construido con **Spring Boot 3.4 + Java 21 + MySQL**. Implementa una arquitectura en capas con control de acceso basado en roles (RBAC) y una interfaz híbrida que combina API REST con vistas Thymeleaf.

---

## Stack Tecnológico

| Capa          | Tecnología                                         |
| ------------- | -------------------------------------------------- |
| Lenguaje      | Java 21                                            |
| Framework     | Spring Boot 3.4.0, Spring MVC, Spring Data JPA     |
| Seguridad     | Spring Security con roles y permisos dinámicos     |
| Frontend      | Thymeleaf + Bootstrap 5.3 + CSS propio             |
| Base de datos | MySQL 8+                                           |
| Cache         | Spring Cache + Caffeine                            |
| Documentación | SpringDoc OpenAPI (Swagger UI)                     |
| Build         | Maven + Wrapper                                    |

---

## Dominio del Sistema

El holding **CableVisión** agrupa empresas de distintos países y áreas de negocio. El sistema permite gestionar su estructura organizativa y comercial.

```
┌──────────┐     ┌────────────┐     ┌───────────┐
│  PAÍS   │◄────│  EMPRESA   │────►│  VENDEDOR │
└──────────┘     └────────────┘     └───────────┘
                       │  │                │
                       │  │                ▼
                       │  │         ┌──────────────┐
                       │  └────────►│  ASIGNACIÓN  │
                       │            └──────────────┘
                       │                   │
                       ▼                   ▼
                 ┌──────────┐     ┌───────────┐
                 │   ÁREA   │────►│  ASESOR   │
                 └──────────┘     └───────────┘
```

### Entidades principales

| Entidad      | Descripción                                                                 |
| ------------ | --------------------------------------------------------------------------- |
| **País**     | País donde opera una empresa. Almacena nombre, capital, PIB y población.    |
| **Empresa**  | Compañía del holding. Tiene sede (País), facturación anual, vendedores.     |
| **Área**     | Sector de negocio (Tecnología, Marketing, Ventas). Relación N:M con Empresa. |
| **Vendedor** | Vendedor vinculado a una empresa. Soporta jerarquía de captación (un vendedor puede captar a otro). |
| **Asesor**   | Consultor con titulación, asignado a empresas y áreas.                      |
| **Asignación** | Vínculo entre Asesor, Empresa y Área con fecha de inicio.                |
| **Usuario**  | Cuenta de acceso con roles. Soporta bloqueo por intentos fallidos.          |

---

## Actores del Sistema

El sistema define **3 roles** con permisos diferenciados:

### ADMIN
Acceso completo a todas las entidades. CRUD de empresas, países, áreas, vendedores, asesores, usuarios y roles.
- Dashboard con métricas globales (cantidad de empresas, vendedores, asesores, facturación total)

### VENDEDOR
Acceso de consulta. Puede ver vendedores, empresas y reportes.
- Dashboard personal con datos de su empresa y vendedores captados

### ASESOR
Acceso de consulta con generación de reportes. Puede ver vendedores, asesores, empresas y áreas.
- Dashboard personal con sus empresas y áreas asignadas

### Mecanismo de permisos

Los roles se componen de **permisos individuales** (granularidad fina). El sistema usa `@EnableMethodSecurity` y verifica autoridades vía Spring Security. Cada permiso se almacena en la base de datos y se asigna a roles, lo que permite modificarlos sin recompilar.

---

## Arquitectura

### Capas

```
Controller (HTTP)
    │
    ▼
Service (Lógica de negocio)
    │
    ▼
Repository (Acceso a datos JPA)
    │
    ▼
Model (Entidades JPA)
```

### Patrones y decisiones técnicas

- **DTOs** para desacoplar la API de la representación interna
- **Excepciones tipadas**: `ResourceNotFoundException` (404), `DuplicateResourceException` (409), `BusinessException` (400)
- **Manejador global de excepciones** (`@ControllerAdvice`) con respuestas JSON consistentes
- **Cache con Caffeine** para países, áreas, empresas, vendedores y asesores (TTL 10 min)
- **Paginación** en consultas de listados
- **Security headers**: CSP, HSTS, XSS Protection, anti-clickjacking, Referrer Policy
- **CSRF protection** con tokens cookie-based
- **Bloqueo de cuenta** tras 5 intentos fallidos de login

---

## Cómo ejecutar

### Requisitos

- **Java 21+**
- **Maven 3.9+** (o usar el wrapper `mvnw`)
- **MySQL 8+**

### 1. Crear la base de datos

```bash
mysql -u root -p < src/main/resources/data.sql
```

Esto crea la base `cable_vision_holding` con charset utf8mb4.

### 2. Configurar credenciales

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=tu_password
```

> **ADVERTENCIA:** No committear credenciales reales. Usar variables de entorno en producción: `${DB_PASSWORD}`

### 3. Ejecutar

```bash
./mvnw spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

### 4. Usuarios predefinidos

El `DataInitializer` crea automáticamente:

| Usuario   | Password   | Rol      |
| --------- | ---------- | -------- |
| `admin`   | `admin`    | ADMIN    |
| `vendedor`| `vendedor` | VENDEDOR |
| `asesor`  | `asesor`   | ASESOR   |

---

## Estructura del proyecto

```
holding-management-system/
├── docs/                              # Documentación adicional
├── scripts/
│   └── migracion_roles.sql            # Migración de roles
├── src/
│   ├── main/
│   │   ├── java/com/holding/holding_management_system/
│   │   │   ├── config/                # Configuraciones (cache, datos iniciales, web)
│   │   │   ├── controller/            # Controladores REST y MVC
│   │   │   ├── dto/                   # Data Transfer Objects
│   │   │   ├── exception/             # Excepciones tipadas + handler global
│   │   │   ├── model/                 # Entidades JPA
│   │   │   ├── repository/            # Repositorios Spring Data JPA
│   │   │   ├── security/              # Constantes de roles y ejemplos
│   │   │   ├── service/               # Lógica de negocio
│   │   │   ├── SecurityConfig.java    # Configuración de Spring Security
│   │   │   └── HoldingManagementSystemApplication.java
│   │   └── resources/
│   │       ├── static/                # CSS, JS
│   │       ├── templates/             # Vistas Thymeleaf
│   │       ├── application.properties # Configuración de la aplicación
│   │       ├── data.sql               # Script de creación de BD
│   │       └── mock-data.sql          # Datos de prueba
│   └── test/
│       └── java/                      # Tests unitarios
├── pom.xml
├── mvnw / mvnw.cmd                    # Maven Wrapper
└── README.md
```

---

## Endpoints principales

### Vistas (Thymeleaf)

| Ruta               | Acceso      | Descripción                          |
| ------------------ | ----------- | ------------------------------------ |
| `/auth/login`      | Público     | Página de login                      |
| `/admin/dashboard` | ADMIN       | Dashboard de administración          |
| `/vendedor/dashboard` | VENDEDOR | Dashboard del vendedor               |
| `/asesor/dashboard`   | ASESOR   | Dashboard del asesor                 |
| `/admin/empresas`  | ADMIN       | CRUD de empresas                     |
| `/admin/vendedores`| ADMIN       | CRUD de vendedores                   |
| `/admin/asesores`  | ADMIN       | CRUD de asesores                     |
| `/admin/paises`    | ADMIN       | CRUD de países                       |

### API REST

| Método | Ruta                  | Descripción                |
| ------ | --------------------- | -------------------------- |
| GET    | `/api/empresas`       | Listar empresas            |
| POST   | `/api/empresas`       | Crear empresa              |
| GET    | `/api/empresas/{id}`  | Obtener empresa por ID     |
| PUT    | `/api/empresas/{id}`  | Actualizar empresa         |
| DELETE | `/api/empresas/{id}`  | Eliminar empresa           |
| GET    | `/api/vendedores`     | Listar vendedores          |
| GET    | `/api/asesores`       | Listar asesores            |
| GET    | `/api/paises`         | Listar países              |
| GET    | `/api/areas`          | Listar áreas               |

> Documentación Swagger disponible en `/swagger-ui.html` al ejecutar la aplicación.

---

## Mejoras implementadas

El proyecto ha pasado por una etapa de refinamiento que incluye:

- Externalización de credenciales (variables de entorno)
- Excepciones personalizadas con códigos HTTP específicos
- Cache distribuido con Caffeine para consultas frecuentes
- Paginación en listados
- Seguridad mejorada (CSP, HSTS, anti-clickjacking, rate limiting por sesión)
- Logging estructurado
- Bloqueo de cuenta por intentos fallidos

Ver `docs/ANALISIS_TECNICO_COMPLETO.md` y `docs/QUICK_WINS_IMPLEMENTADOS.md` para detalle.

---

## Pendientes

- [ ] Tests unitarios e integración (actualmente solo hay el test de contexto de Spring Boot)
- [ ] Implementar conteo real de asignaciones en dashboard de asesor
- [ ] Pipeline CI/CD
- [ ] Contenerización con Docker

---

## Equipo

Proyecto universitario — Grupo conformado por integrantes de la materia Desarrollo de Aplicaciones con Java.

---
