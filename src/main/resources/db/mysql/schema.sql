-- Esquema MySQL de Sabor Urbano. Solo estructura; no incluye datos personales ni elimina tablas existentes.
CREATE DATABASE IF NOT EXISTS sabor_urbano CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sabor_urbano;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `configuracion_sistema` (
  `clave` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `valor` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`clave`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `categorias` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `activa` bit(1) NOT NULL,
  `descripcion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `clientes` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `correo` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `direccion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `identificacion` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `preferencias_comida` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `telefono` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`codigo`),
  UNIQUE KEY `uk_clientes_identificacion` (`identificacion`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `insumos` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `costo_promedio` decimal(14,4) NOT NULL,
  `existencia` decimal(12,3) NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `stock_minimo` decimal(12,3) NOT NULL,
  `unidad` varchar(12) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`codigo`),
  UNIQUE KEY `uk_insumos_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `productos` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `disponible` bit(1) NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `precio_estandar` decimal(12,2) NOT NULL,
  `categoria_codigo` bigint NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `FKmxpv4sph965pnyy2teejkafun` (`categoria_codigo`),
  CONSTRAINT `FKmxpv4sph965pnyy2teejkafun` FOREIGN KEY (`categoria_codigo`) REFERENCES `categorias` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `pedidos` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `cliente_codigo` bigint DEFAULT NULL,
  `cliente_nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado_cuenta` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado_pedido` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_actualizacion` datetime(6) NOT NULL,
  `fecha_cierre` datetime(6) DEFAULT NULL,
  `fecha_creacion` datetime(6) NOT NULL,
  `fecha_ultimo_producto` datetime(6) NOT NULL,
  `referencia_local` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo_atencion` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `total` decimal(12,2) NOT NULL,
  `valor_pagado` decimal(12,2) NOT NULL,
  `cliente_registrado_codigo` bigint DEFAULT NULL,
  `fecha_consumo_insumos` datetime(6) DEFAULT NULL,
  `insumos_consumidos` bit(1) NOT NULL,
  PRIMARY KEY (`codigo`),
  UNIQUE KEY `uk_pedidos_referencia_local` (`referencia_local`),
  KEY `FKsf76rkqnwh0n25is2ujqgndus` (`cliente_registrado_codigo`),
  CONSTRAINT `FKsf76rkqnwh0n25is2ujqgndus` FOREIGN KEY (`cliente_registrado_codigo`) REFERENCES `clientes` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `detalles_pedido` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `cantidad_pagada` int NOT NULL,
  `categoria_producto` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre_producto` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nota` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `precio_unitario` decimal(12,2) NOT NULL,
  `pedido_codigo` bigint NOT NULL,
  `producto_codigo` bigint NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `FKlfdwakj74xc7y9pqsjb2v8jnw` (`pedido_codigo`),
  KEY `FK20kw9bnm0tew035sbtumyncqs` (`producto_codigo`),
  CONSTRAINT `FK20kw9bnm0tew035sbtumyncqs` FOREIGN KEY (`producto_codigo`) REFERENCES `productos` (`codigo`),
  CONSTRAINT `FKlfdwakj74xc7y9pqsjb2v8jnw` FOREIGN KEY (`pedido_codigo`) REFERENCES `pedidos` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `pagos_pedido` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `fecha_pago` datetime(6) NOT NULL,
  `metodo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `valor` decimal(12,2) NOT NULL,
  `pedido_codigo` bigint NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `FK8ei267p6n5dirulsk0bl87qdp` (`pedido_codigo`),
  CONSTRAINT `FK8ei267p6n5dirulsk0bl87qdp` FOREIGN KEY (`pedido_codigo`) REFERENCES `pedidos` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `recetas_productos` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(12,4) NOT NULL,
  `insumo_codigo` bigint NOT NULL,
  `producto_codigo` bigint NOT NULL,
  PRIMARY KEY (`codigo`),
  UNIQUE KEY `uk_receta_producto_insumo` (`producto_codigo`,`insumo_codigo`),
  KEY `FKk52jftoxv9uw2p6996htl0qg6` (`insumo_codigo`),
  CONSTRAINT `FKk52jftoxv9uw2p6996htl0qg6` FOREIGN KEY (`insumo_codigo`) REFERENCES `insumos` (`codigo`),
  CONSTRAINT `FKmqtnsvq5dt89qav9nkyciya7n` FOREIGN KEY (`producto_codigo`) REFERENCES `productos` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `movimientos_inventario` (
  `codigo` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(12,3) NOT NULL,
  `costo` decimal(14,2) NOT NULL,
  `fecha_movimiento` datetime(6) NOT NULL,
  `nota` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `insumo_codigo` bigint NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `FKsqldb4aylab90n80w3cf87uv0` (`insumo_codigo`),
  CONSTRAINT `FKsqldb4aylab90n80w3cf87uv0` FOREIGN KEY (`insumo_codigo`) REFERENCES `insumos` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
