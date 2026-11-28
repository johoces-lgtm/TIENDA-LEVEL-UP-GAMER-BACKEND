# Level-Up Gamer - Backend

Evaluación Parcial 3 - Desarrollo Fullstack II.

API REST con Java 21, Spring Boot, MySQL y JWT.

## Instalación

Mantener ambos proyectos en carpetas hermanas.
Abrir Docker Desktop y ejecutar desde el backend:

    powershell -ExecutionPolicy Bypass -File preparar-entorno.ps1
    docker compose up --build -d

Tienda: http://localhost:3000
Swagger: http://localhost:3000/swagger-ui/index.html

## Cuentas de prueba

- admin@levelup.test
- vendedor@levelup.test
- cliente@levelup.test

La contraseña inicial se genera en el archivo .env.

## Detener el proyecto

    docker compose down

## Frontend

https://github.com/johoces-lgtm/TIENDA-LEVEL-UP-GAMER-FRONTEND
