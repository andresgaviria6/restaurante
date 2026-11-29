# RestauranteApp — Sabor Urbano

Aplicación para gestionar clientes, cuentas, productos, categorías, insumos, recetas, pagos e inventario de un restaurante. Usa MySQL para guardar los datos.

## Integrantes

- Andrés Cardona
- Andrés Gaviria
- Orley Palacios

## Tecnologías

- Java 17
- Spring Boot 4.2.0, Spring Web MVC y Spring Data JPA/Hibernate
- MySQL 8 y MySQL Connector/J
- Maven Wrapper
- HTML, CSS y JavaScript
- Bootstrap 5.3.3

## Requisitos

- JDK 17
- MySQL Server 8 en `localhost:3306`
- IntelliJ IDEA o una terminal compatible con Maven

## Preparar MySQL

Inicia MySQL y crea la base de datos desde MySQL Workbench:

```sql
CREATE DATABASE sabor_urbano CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Al iniciar, Hibernate crea o actualiza las tablas. La aplicación usa el usuario `root` por defecto; configura las variables `DB_USERNAME` y `DB_PASSWORD` con las credenciales de tu servidor. No subas contraseñas al repositorio.

> Esta versión no incluye scripts de carga inicial ni CSV. Registra las categorías, productos, insumos y recetas que necesites antes de operar pedidos y descuentos de inventario.

## Ejecutar desde IntelliJ IDEA

1. Abre el proyecto como proyecto Maven desde `pom.xml` y selecciona JDK 17.
2. Ejecuta la clase `co.edu.universidad.restauranteapp.RestauranteAppApplication`.
3. En **Run → Edit Configurations… → Environment variables**, define `DB_USERNAME=root` y `DB_PASSWORD=tu_contraseña` (usa el usuario y contraseña de tu MySQL).

## Ejecutar desde PowerShell

Desde la carpeta del proyecto, configura las variables y arranca Spring Boot:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "tu_contraseña"
.\mvnw.cmd spring-boot:run
```

La primera ejecución puede tardar mientras Maven descarga las dependencias.

## Abrir la aplicación

Cuando Spring Boot indique que Tomcat inició en el puerto 8080, abre [http://localhost:8080/](http://localhost:8080/).

## contrseñas
-nos sirven para acceder a las secciones de administrador y bodega
```contrseñas
 administrador= "admin"
 bodega= "bodega"
```
