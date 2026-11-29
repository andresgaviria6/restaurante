# Versión integrada con MySQL

La rama `main` reúne las funciones del restaurante y la persistencia con MySQL. `feature/funciones-locales` conserva la variante que funciona sin MySQL.

## Preparar la base

1. Inicia MySQL Server.
2. En MySQL Workbench, abre y ejecuta `src/main/resources/db/mysql/schema.sql`.
3. En IntelliJ, abre **Run → Edit Configurations… → Environment variables** y define:

   - `DB_HOST` (por defecto `localhost`)
   - `DB_PORT` (por defecto `3306`)
   - `DB_NAME` (por defecto `sabor_urbano`)
   - `DB_USERNAME` (por defecto `root`)
   - `DB_PASSWORD` (la contraseña de tu MySQL)

4. Ejecuta `RestauranteAppApplication`.

El script crea solo la base y las tablas. No borra tablas existentes ni incluye los registros personales del volcado recibido. JPA puede actualizar las tablas con `ddl-auto=update`.

Al iniciar la aplicación se cargan, si faltan, los datos de referencia desde `src/main/resources/db/seed/`: categorías, productos, insumos y recetas. El conjunto incluye 24 productos, 45 insumos y las recetas de los 24 productos, por lo que el descuento de inventario al cerrar cuentas puede funcionar desde el primer arranque. Los CSV no contienen clientes, pedidos ni pagos reales. Los datos existentes no se reemplazan y las filas de receta ya presentes no se duplican.

Para trabajar sin MySQL, cambia a `feature/funciones-locales`; esa rama usa H2 y guarda los datos en `data/restauranteapp_local`.
