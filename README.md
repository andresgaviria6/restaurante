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
### Uso del programa

El programa consta de cuatro apartados principales, a los cuales se puede acceder desde la página principal.

### 1\. Administración de contraseñas

El programa cuenta con dos contraseñas de acceso:
```powershell
* Administración: contraseña predeterminada admin.
* Bodega: contraseña predeterminada bodega.
```
Ambas contraseñas pueden modificarse desde el apartado de administración.

### 2\. Cuentas y pedidos

En la página principal aparecerán las mesas que tengan cuentas pendientes, permitiendo abrirlas y editar sus pedidos.

Desde el apartado de Nueva cuenta, los meseros podrán:

* Agregar productos a los pedidos.

* Añadir detalles y observaciones a los productos.

* Editar precios y productos.

* Realizar pagos totales o parciales.

* Cambiar el estado del pedido (en preparación, pendiente, entregado, cancelado, entre otros).

Una vez creada una cuenta, no será posible modificar los siguientes datos:

* Usuario.

* Tipo de usuario.

La mesa sí podrá modificarse incluso después de crear la cuenta. Esto permite que, si un grupo de clientes decide cambiarse de lugar durante su estadía, el mesero pueda trasladar su cuenta a otra mesa sin inconvenientes.

Sin embargo, los pedidos podrán modificarse únicamente mientras la cuenta permanezca abierta.

Restricciones de las cuentas:

* No se podrá crear una cuenta si no contiene al menos un producto.

* Si se eliminan todos los productos de una cuenta ya creada, no será posible guardar los cambios hasta agregar al menos uno.

* Cuando se realice el pago completo o se cancele una cuenta sin pagar, ya no será posible editar los productos de esta.

* No se permitirá ingresar valores negativos en los precios de los productos.

### 3\. Bodega

Para ingresar al apartado de bodega, será necesario introducir la contraseña correspondiente. No se permitirá el acceso sin esta autenticación.

Desde este apartado se podrán realizar las siguientes acciones:

* Agregar insumos.

* Agregar nuevos productos.

* Editar las recetas de los productos.

* Registrar compras de insumos.

* Registrar pérdidas de productos que se hayan dañado.

* Desactivar productos que no se encuentren disponibles.

También se podrá consultar:

* El listado de todas las compras.

* El registro de ventas.

* Un historial de las acciones realizadas en el apartado de bodega.

Control de inventario:

Un producto no podrá marcarse como entregado ni recibirse su pago si no se cuenta con los insumos necesarios para su preparación.

Sin embargo, los meseros podrán agregar productos a una cuenta y dejarla pendiente. Esto permite solucionar situaciones en las que el inventario de bodega no se encuentre actualizado y sea necesario registrar los insumos posteriormente.

El sistema también cuenta con categorías para organizar los productos. Se podrán agregar nuevas categorías si se realizan las modificaciones correspondientes en el código fuente.

Restricciones de bodega:

* Las cantidades de los insumos no podrán ser negativas.

* No se permitirá ingresar valores negativos en los precios de los productos.

### 4\. Administración de clientes

Este apartado permite gestionar la información de los clientes y consultar sus cuentas pendientes.

Entre sus funcionalidades se encuentran:

* Agregar nuevos clientes: permite registrar los datos de cada cliente.

* Consultar cuentas pendientes: muestra las cuentas cerradas que aún no han sido pagadas, permitiendo revisar las deudas asociadas a cada cliente.

* Editar clientes: permite modificar la información de los clientes registrados.

* Filtrar clientes: cuenta con botones de filtrado para facilitar la búsqueda de clientes específicos.

No será posible eliminar una cuenta mientras el cliente mantenga deudas pendientes.

### 5\. Administración financiera

Este apartado está enfocado en el control financiero del establecimiento. Desde aquí se pueden consultar los diferentes movimientos económicos y obtener información sobre el estado financiero del negocio.

Se incluyen los siguientes registros:

* Ganancias.

* Gastos.

* Compras.

* Deudas.

* Dinero ingresado.

Además, permite consultar la ganancia individual de cada producto y filtrar la información por fechas para facilitar el análisis de los movimientos financieros.

Desde este mismo apartado también se pueden modificar las contraseñas de acceso de administración y bodega.

### 6\. Validaciones y restricciones generales

El programa cuenta con diferentes validaciones para evitar registros incorrectos y garantizar el correcto funcionamiento de sus módulos.

* Validación de datos: al crear usuarios se solicitará ingresar información con formatos correctos, como direcciones de correo electrónico válidas y números en los campos correspondientes.

* Valores negativos: no se permitirá ingresar cantidades negativas en los insumos ni valores negativos en los precios de los productos, tanto en el apartado de bodega como en el de cuentas.

* Integridad de las cuentas: todas las cuentas deberán contener al menos un producto para poder crearse o guardar modificaciones.

La primera ejecución puede tardar mientras Maven descarga las dependencias.

## Abrir la aplicación

Cuando Spring Boot indique que Tomcat inició en el puerto 8080, abre [http://localhost:8080/](http://localhost:8080/).

## contrseñas
-nos sirven para acceder a las secciones de administrador y bodega
```contrseñas
 administrador= "admin"
 bodega= "bodega"
```
