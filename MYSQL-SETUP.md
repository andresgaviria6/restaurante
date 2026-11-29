# Configurar MySQL

La aplicación se conecta a MySQL en `localhost:3306`, a la base `sabor_urbano`. Hibernate crea o actualiza las tablas al iniciar; primero debes crear la base:

```sql
CREATE DATABASE sabor_urbano CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Configura `DB_USERNAME` y `DB_PASSWORD` como variables de entorno en IntelliJ (**Run → Edit Configurations… → Environment variables**) o en la terminal desde donde arrancas Maven. El usuario predeterminado es `root`. Mantén la contraseña en tu equipo; no la guardes en archivos versionados.

Ejecuta `co.edu.universidad.restauranteapp.RestauranteAppApplication` en IntelliJ, o en PowerShell:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "tu_contraseña"
.\mvnw.cmd spring-boot:run
```

Abre [http://localhost:8080/](http://localhost:8080/) cuando Tomcat haya iniciado.

Esta versión no incluye carga inicial de CSV. Registra en la aplicación las categorías, productos, insumos y recetas necesarias para operar pedidos y pagos.
