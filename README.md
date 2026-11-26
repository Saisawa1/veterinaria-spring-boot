# Veterinaria — Gestión de clínica veterinaria con Spring Boot y MySQL

Aplicación web para administrar una clínica veterinaria: **mascotas, veterinarios, consultas e historial médico**,
con paneles y listados hechos en Thymeleaf.

**Stack:** Java 21 · Spring Boot 3.5 · Spring Data JPA · Thymeleaf · Bean Validation · Lombok · MySQL 8 · Maven

## Funcionalidades

- **Mascotas:** registro, edición y listado (nombre, especie, raza, edad, estado activo).
- **Veterinarios:** registro con especialidad, número de licencia y disponibilidad; relación muchos a muchos con mascotas.
- **Consultas por mascota:** tipo, fecha, costo, diagnóstico y estado, con listados paginados.
- **Historial médico:** uno por mascota (alergias, peso, observaciones).
- Consultas JPQL personalizadas con `@Query` y paginación con `Page`.
- Arquitectura por capas: `controllers` → `services` → `repositories` → `models`.

## Cómo ejecutarlo

1. Crea en MySQL Workbench la base de datos:
   ```sql
   CREATE DATABASE veterinaria;
   ```
   Hibernate crea las tablas al iniciar (`ddl-auto=update`). El script de referencia está en `src/main/resources/schema.sql`.
2. Define tu contraseña de MySQL (nunca se escribe en el código):
   ```powershell
   $env:DB_PASSWORD = "tu_clave"
   ```
   O crea `config/application.properties` (ignorado por Git) con `spring.datasource.password=tu_clave`.
3. Ejecuta:
   ```powershell
   .\mvnw spring-boot:run
   ```
4. Abre <http://localhost:8080>.

## Estructura

```
src/main/java/com/veterinarias/veterinaria/
├── controllers/   Mascota, Veterinario, Consulta, HistorialMedico, Home
├── services/      lógica de negocio de cada módulo
├── repositories/  Spring Data JPA
└── models/        entidades y enums (Especie, Especialidad, TipoConsulta, EstadoConsulta)
src/main/resources/templates/   vistas Thymeleaf por módulo
```

## Autor

**Julian Cano Bustamante** — estudiante de Técnica Profesional en Programación de Sistemas de Información,
Politécnico Colombiano Jaime Isaza Cadavid (Medellín).
