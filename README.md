# NexoDesk API

API REST para la gestión interna de tickets de soporte técnico dentro de una organización.

> **Estado:** en desarrollo. Actualmente se encuentra configurada la infraestructura base del proyecto. Los módulos funcionales todavía están pendientes de implementación.

## Objetivo

NexoDesk permitirá que los empleados registren solicitudes de soporte y que el equipo de TI pueda clasificarlas, asignarlas, atenderlas y cerrarlas conservando el historial de las acciones realizadas.

## Tecnologías

* Java 21
* Spring Boot 4.1
* Spring Web MVC
* Spring Security
* Spring Data JPA
* PostgreSQL
* Flyway
* Maven Wrapper
* Docker Compose
* Testcontainers
* JUnit

## Estado actual

La configuración inicial incluye:

* Proyecto Spring Boot con Java 21.
* Compilación mediante Maven Wrapper.
* PostgreSQL local mediante Docker Compose.
* Perfiles de configuración para entornos local y de producción.
* Migraciones administradas mediante Flyway.
* Validación del esquema mediante Hibernate.
* Endpoint de salud mediante Spring Boot Actuator.
* Prueba de contexto con PostgreSQL mediante Testcontainers.
* Integracion continua mediante GitHub Actions.

Todavía no están implementados:

* Administración de usuarios.
* Autenticación mediante tokens.
* Cierre de sesión y revocación de sesiones.
* Categorías.
* Tickets.
* Comentarios.
* Historial.
* Documentación OpenAPI.

## Requisitos

Antes de ejecutar el proyecto se necesita:

* Java 21.
* Docker Desktop con integración para WSL.
* Git.

No es necesario instalar Maven globalmente porque el repositorio incluye Maven Wrapper.

## Configuración local

Clona el repositorio y entra en su directorio:

```bash
git clone https://github.com/RicardoPrietoOrtega/nexodesk-api.git
cd nexodesk-api
```

Crea el archivo de variables locales:

```bash
cp .env.example .env
```

Edita `.env` y reemplaza la contraseña de ejemplo por una contraseña exclusiva para desarrollo local.

El archivo `.env` contiene información local y no debe agregarse al repositorio.

## Ejecución

Inicia PostgreSQL:

```bash
docker compose up -d
```

Comprueba el estado del contenedor:

```bash
docker compose ps
```

Carga las variables de entorno en la terminal:

```bash
set -a
source .env
set +a
```

Ejecuta la aplicación con el perfil local:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

La aplicación estará disponible en:

```text
http://localhost:8080
```

## Comprobación de salud

Consulta el endpoint de Actuator:

```bash
curl http://localhost:8080/actuator/health && echo
```

Respuesta esperada:

```json
{
  "groups": [
    "liveness",
    "readiness"
  ],
  "status": "UP"
}
```

## Pruebas

Ejecuta las pruebas:

```bash
./mvnw test
```

Ejecuta la verificación completa del proyecto:

```bash
./mvnw clean verify
```

Las pruebas de integración utilizan Testcontainers para iniciar una instancia temporal de PostgreSQL. Docker debe estar disponible durante su ejecución.

## Integración continua
GitHub Actions ejecuta automáticamente la verificación completa del proyecto en cada pull request dirigido a `main` y en cada cambio integrado en esa rama.

El workflow ejecuta:

```bash
./mvnw --batch-mode clean verify
```

## Base de datos

Flyway administra las modificaciones del esquema.

Las migraciones se ubicarán en:

```text
src/main/resources/db/migration
```

Hibernate está configurado con:

```text
ddl-auto: validate
```

Esto significa que Hibernate valida la correspondencia entre las entidades y el esquema, pero no crea ni modifica tablas.

## Estructura inicial

```text
nexodesk-api/
├── .vscode/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       └── java/
├── .editorconfig
├── .env.example
├── compose.yaml
├── pom.xml
├── mvnw
└── mvnw.cmd
```

La aplicación evolucionará hacia un monolito modular organizado por funcionalidad:

```text
autenticacion
usuarios
categorias
tickets
compartido
configuracion
```

## Detener el entorno local

Detén los contenedores conservando los datos:

```bash
docker compose down
```

Para eliminar también el volumen local de PostgreSQL:

```bash
docker compose down -v
```

> El segundo comando elimina permanentemente los datos almacenados en el volumen local.

## Alcance de la versión 1.0

NexoDesk v1.0 estará orientado a una sola organización e incluirá:

* Usuarios con roles de solicitante, agente y administrador.
* Autenticación y cierre de sesión.
* Categorías de soporte.
* Creación y asignación de tickets.
* Flujo controlado de estados.
* Comentarios públicos e internos.
* Historial inmutable.
* Filtros y paginación.
* Pruebas unitarias e integración.
* Documentación OpenAPI.
* Ejecución mediante Docker.

El soporte para múltiples organizaciones queda fuera del alcance inicial.

## Autor

Desarrollado por Ricardo Prieto Ortega como proyecto profesional de portafolio para practicar ingeniería de software backend con Java y Spring Boot.
