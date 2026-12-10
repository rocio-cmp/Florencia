-- =====================================================================
--  FLORENCIA - Florería en línea
--  Proyecto Final: Diseño de Patrones
--  Script completo de base de datos MySQL 8.x (estructura + datos)
--  Ejecutar con: MySQL Workbench / consola:  source florencia_db.sql;
-- =====================================================================

DROP DATABASE IF EXISTS florencia_db;
CREATE DATABASE florencia_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE florencia_db;

-- ---------------------------------------------------------------------
-- 0. TABLAS DE REFERENCIA (reemplazan a los ENUM repetidos: 3FN)
--    Cada valor se define una sola vez; las demás tablas lo referencian por clave foránea.
-- ---------------------------------------------------------------------
CREATE TABLE tipo_producto (codigo VARCHAR(20) PRIMARY KEY, etiqueta VARCHAR(40) NOT NULL) ENGINE=InnoDB;
CREATE TABLE paleta        (codigo VARCHAR(20) PRIMARY KEY, etiqueta VARCHAR(40) NOT NULL) ENGINE=InnoDB;
CREATE TABLE rol           (codigo VARCHAR(20) PRIMARY KEY, etiqueta VARCHAR(40) NOT NULL) ENGINE=InnoDB;
CREATE TABLE estado_pedido (codigo VARCHAR(20) PRIMARY KEY, etiqueta VARCHAR(40) NOT NULL, orden TINYINT NOT NULL) ENGINE=InnoDB;
CREATE TABLE metodo_pago   (codigo VARCHAR(20) PRIMARY KEY, etiqueta VARCHAR(40) NOT NULL) ENGINE=InnoDB;
CREATE TABLE tipo_extra    (codigo VARCHAR(20) PRIMARY KEY, etiqueta VARCHAR(40) NOT NULL) ENGINE=InnoDB;

INSERT INTO tipo_producto (codigo, etiqueta) VALUES
    ('RAMO','Ramo'),('MONORAMO','Monoramo'),('CAJA','Flores en caja'),
    ('COMPOSICION','Composición'),('BODA','Arreglo de boda'),('REGALO','Regalo');
INSERT INTO paleta (codigo, etiqueta) VALUES
    ('ROSA','Rosa'),('BLANCO','Blanco'),('PEONIA','Peonía'),
    ('MIXTO','Mixto'),('ROJO','Rojo'),('TULIPAN','Tulipán');
INSERT INTO rol (codigo, etiqueta) VALUES ('CLIENTE','Cliente'),('ADMIN','Administrador');
INSERT INTO estado_pedido (codigo, etiqueta, orden) VALUES
    ('PENDIENTE','Pendiente',1),('PREPARANDO','Preparando',2),('EN_CAMINO','En camino',3),
    ('ENTREGADO','Entregado',4),('CANCELADO','Cancelado',5);
INSERT INTO metodo_pago (codigo, etiqueta) VALUES
    ('TARJETA','Tarjeta'),('YAPE_PLIN','Yape / Plin'),('EFECTIVO','Efectivo');
INSERT INTO tipo_extra (codigo, etiqueta) VALUES
    ('TARJETA','Tarjeta con dedicatoria'),('ENVOLTORIO','Envoltorio premium'),
    ('CHOCOLATES','Caja de chocolates'),('PELUCHE','Osito de peluche');

-- ---------------------------------------------------------------------
-- 1. CATÁLOGO
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(60) NOT NULL,
    arte_tipo    VARCHAR(20) NOT NULL DEFAULT 'RAMO',
    arte_paleta  VARCHAR(20) NOT NULL DEFAULT 'ROSA',
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre),
    CONSTRAINT fk_categoria_tipo   FOREIGN KEY (arte_tipo)   REFERENCES tipo_producto (codigo) ON UPDATE CASCADE,
    CONSTRAINT fk_categoria_paleta FOREIGN KEY (arte_paleta) REFERENCES paleta (codigo)        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE producto (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    categoria_id  INT           NOT NULL,
    nombre        VARCHAR(100)  NOT NULL,
    descripcion   VARCHAR(400)  NOT NULL DEFAULT '',
    precio        DECIMAL(10,2) NOT NULL,
    stock         INT           NOT NULL DEFAULT 0,
    tipo          VARCHAR(20) NOT NULL,
    paleta        VARCHAR(20) NOT NULL DEFAULT 'ROSA',
    imagen        VARCHAR(200)  NULL,
    popular       TINYINT(1)    NOT NULL DEFAULT 0,
    activo        TINYINT(1)    NOT NULL DEFAULT 1,
    CONSTRAINT chk_producto_precio CHECK (precio > 0),
    CONSTRAINT chk_producto_stock  CHECK (stock >= 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id)
        REFERENCES categoria (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_producto_tipo   FOREIGN KEY (tipo)   REFERENCES tipo_producto (codigo) ON UPDATE CASCADE,
    CONSTRAINT fk_producto_paleta FOREIGN KEY (paleta) REFERENCES paleta (codigo)        ON UPDATE CASCADE,
    INDEX idx_producto_categoria (categoria_id),
    INDEX idx_producto_popular (popular, activo)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. USUARIOS, CUPONES Y SUSCRIPTORES
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL,
    telefono       VARCHAR(20)  NULL,
    password_hash  CHAR(64)     NOT NULL,            -- SHA-256 en hexadecimal
    rol            VARCHAR(20) NOT NULL DEFAULT 'CLIENTE',
    creado_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol) REFERENCES rol (codigo) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE cupon (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    codigo              VARCHAR(30)  NOT NULL,
    porcentaje          DECIMAL(5,2) NOT NULL,
    solo_primer_pedido  TINYINT(1)   NOT NULL DEFAULT 0,
    activo              TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT uq_cupon_codigo UNIQUE (codigo),
    CONSTRAINT chk_cupon_porcentaje CHECK (porcentaje > 0 AND porcentaje <= 100)
) ENGINE=InnoDB;

CREATE TABLE suscriptor (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(120) NOT NULL,
    fecha_alta  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_suscriptor_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE favorito (
    usuario_id  INT NOT NULL,
    producto_id INT NOT NULL,
    PRIMARY KEY (usuario_id, producto_id),
    CONSTRAINT fk_favorito_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuario (id)  ON DELETE CASCADE,
    CONSTRAINT fk_favorito_producto FOREIGN KEY (producto_id) REFERENCES producto (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. PEDIDOS
-- ---------------------------------------------------------------------
CREATE TABLE pedido (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id         INT           NOT NULL,
    cupon_id           INT           NULL,
    fecha_pedido       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega      DATE          NOT NULL,
    estado             VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    receptor           VARCHAR(100)  NOT NULL,
    telefono_contacto  VARCHAR(20)   NOT NULL,
    direccion_entrega  VARCHAR(200)  NOT NULL,
    mensaje_tarjeta    VARCHAR(250)  NULL,
    metodo_pago        VARCHAR(20) NOT NULL,
    subtotal           DECIMAL(10,2) NOT NULL,
    descuento          DECIMAL(10,2) NOT NULL DEFAULT 0,
    envio              DECIMAL(10,2) NOT NULL DEFAULT 0,
    total              DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pedido_cupon   FOREIGN KEY (cupon_id)   REFERENCES cupon (id)   ON DELETE SET NULL,
    CONSTRAINT fk_pedido_estado  FOREIGN KEY (estado)      REFERENCES estado_pedido (codigo) ON UPDATE CASCADE,
    CONSTRAINT fk_pedido_pago    FOREIGN KEY (metodo_pago) REFERENCES metodo_pago (codigo)   ON UPDATE CASCADE,
    INDEX idx_pedido_usuario (usuario_id),
    INDEX idx_pedido_estado (estado)
) ENGINE=InnoDB;

CREATE TABLE detalle_pedido (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id        INT           NOT NULL,
    producto_id      INT           NOT NULL,
    descripcion      VARCHAR(250)  NOT NULL,          -- texto del Decorator al momento de la compra (histórico: no cambia si el producto cambia)
    cantidad         INT           NOT NULL,
    precio_unitario  DECIMAL(10,2) NOT NULL,          -- precio del producto + extras
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_detalle_pedido   FOREIGN KEY (pedido_id)   REFERENCES pedido (id)   ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto (id) ON DELETE RESTRICT,
    INDEX idx_detalle_pedido (pedido_id)
) ENGINE=InnoDB;

CREATE TABLE detalle_extra (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    detalle_id  INT           NOT NULL,
    codigo      VARCHAR(20) NOT NULL,
    precio      DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_extra_detalle FOREIGN KEY (detalle_id) REFERENCES detalle_pedido (id) ON DELETE CASCADE,
    CONSTRAINT fk_extra_tipo    FOREIGN KEY (codigo)     REFERENCES tipo_extra (codigo) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE historial_pedido (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id  INT          NOT NULL,
    estado     VARCHAR(20) NOT NULL,
    nota       VARCHAR(200) NULL,
    fecha      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id) ON DELETE CASCADE,
    CONSTRAINT fk_historial_estado FOREIGN KEY (estado)    REFERENCES estado_pedido (codigo) ON UPDATE CASCADE,
    INDEX idx_historial_pedido (pedido_id)
) ENGINE=InnoDB;

-- =====================================================================
--  DATOS INICIALES
-- =====================================================================
INSERT INTO categoria (nombre, arte_tipo, arte_paleta) VALUES
    ('Ramos',           'RAMO',        'ROSA'),
    ('Monoramos',       'MONORAMO',    'TULIPAN'),
    ('Flores en caja',  'CAJA',        'ROSA'),
    ('Composiciones',   'COMPOSICION', 'MIXTO'),
    ('Boda',            'BODA',        'BLANCO'),
    ('Regalos',         'REGALO',      'ROSA');

INSERT INTO producto (categoria_id, nombre, descripcion, precio, stock, tipo, paleta, popular) VALUES
    (1, 'Ternura',           'Rosas y peonías en tonos rosa suave con eucalipto y papel rosado.',             89.90, 25, 'RAMO',        'MIXTO',   1),
    (1, 'Romance',           'Rosas rosadas con lazo de satén. El clásico para decir te quiero.',            119.90, 20, 'RAMO',        'ROSA',    1),
    (1, 'Blanca clásica',    'Rosas blancas y follaje fresco envueltos en papel gris perla.',                 99.90, 18, 'RAMO',        'BLANCO',  1),
    (1, 'Peonías nube',      'Peonías rosadas de temporada, voluminosas y delicadas.',                       149.90, 12, 'RAMO',        'PEONIA',  1),
    (1, 'Jardín de noche',   'Mezcla de rosas, lisianthus y flores de relleno en tonos durazno.',            129.90, 15, 'RAMO',        'MIXTO',   1),
    (1, 'Rojo pasión',       'Rosas rojas de tallo largo para una ocasión inolvidable.',                     139.90, 22, 'RAMO',        'ROJO',    0),
    (1, 'Dulce amanecer',    'Rosas y claveles en degradé de rosa a durazno.',                               109.90, 16, 'RAMO',        'MIXTO',   0),
    (2, 'Tulipanes rosados', 'Quince tulipanes rosados atados con cinta de satén.',                           79.90, 30, 'MONORAMO',    'TULIPAN', 0),
    (2, 'Docena de rosas',   'Doce rosas rojas ecuatorianas con follaje.',                                   129.90, 24, 'MONORAMO',    'ROJO',    0),
    (2, 'Tulipanes blancos', 'Quince tulipanes blancos, elegantes y frescos.',                                89.90, 20, 'MONORAMO',    'BLANCO',  0),
    (3, 'Caja Rosé',         'Rosas y peonías en caja redonda color rosa empolvado.',                        159.90, 14, 'CAJA',        'ROSA',    0),
    (3, 'Caja Blanca',       'Rosas blancas en caja redonda de cartón rígido.',                              169.90, 10, 'CAJA',        'BLANCO',  0),
    (4, 'Composición Primavera', 'Arreglo mixto con flores de temporada en base de espuma floral.',          179.90,  9, 'COMPOSICION','MIXTO',   0),
    (4, 'Composición Peonías',   'Arreglo premium de peonías y rosas garden.',                               199.90,  8, 'COMPOSICION','PEONIA',  0),
    (5, 'Bouquet novia clásico', 'Rosas blancas, eucalipto y cinta de seda para el gran día.',                249.90,  6, 'BODA',        'BLANCO',  0),
    (5, 'Bouquet novia rosé',    'Rosas y peonías rosadas con follaje y perlas decorativas.',                269.90,  5, 'BODA',        'MIXTO',   0),
    (6, 'Set Amor con oso',  'Ramo pequeño, oso de peluche y globo en forma de corazón.',                    139.90, 12, 'REGALO',      'ROSA',    0),
    (6, 'Globo corazón y flores', 'Globo de corazón rosa con mini ramo de rosas.',                             99.90, 15, 'REGALO',      'ROSA',    0);

-- Contraseñas guardadas como SHA-256
INSERT INTO usuario (nombre, email, telefono, password_hash, rol) VALUES
    ('Administrador Florencia', 'admin@florencia.com',   '999111222', SHA2('admin123', 256),   'ADMIN'),
    ('Cliente de Prueba',       'cliente@florencia.com', '988777666', SHA2('cliente123', 256), 'CLIENTE');

INSERT INTO cupon (codigo, porcentaje, solo_primer_pedido, activo) VALUES
    ('FLOR10', 10.00, 1, 1),
    ('AMOR15', 15.00, 0, 1);
