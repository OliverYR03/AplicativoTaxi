CREATE DATABASE IF NOT EXISTS aplicativotaxi
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE aplicativotaxi;

/* USUARIO */

CREATE TABLE IF NOT EXISTS usuario (
    codigo VARCHAR(15) PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    clave VARCHAR(100) NOT NULL,
    rol ENUM('PASAJERO', 'CHOFER') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* CHOFER */

CREATE TABLE IF NOT EXISTS chofer (
    codigo VARCHAR(15) PRIMARY KEY,
    disponible BOOLEAN NOT NULL DEFAULT FALSE,
    calificacion DOUBLE NULL,
    CONSTRAINT fk_chofer_usuario
        FOREIGN KEY (codigo) REFERENCES usuario (codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* UBICACION */

CREATE TABLE IF NOT EXISTS ubicacion (
    id_ubicacion BIGINT AUTO_INCREMENT PRIMARY KEY,
    direccion VARCHAR(255) NOT NULL,
    referencia VARCHAR(255) NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

/* VIAJES */

CREATE TABLE viajes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    origen_id BIGINT NOT NULL,
    destino_id BIGINT NOT NULL,
    pasajero_codigo VARCHAR(20) NOT NULL,
    chofer_codigo VARCHAR(20) NULL,

    estado ENUM(
        'PENDIENTE', 'OFERTADO', 'ACEPTADO',
        'EN_CURSO', 'FINALIZADO', 'CANCELADO'
    ) NOT NULL DEFAULT 'PENDIENTE',

    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tarifa DECIMAL(10, 2) NULL,
    comision_app DECIMAL(10, 2) NULL,
    distancia_km DOUBLE NOT NULL,

    CONSTRAINT fk_viajes_origen
        FOREIGN KEY (origen_id) REFERENCES ubicacion (id_ubicacion),
    CONSTRAINT fk_viajes_destino
        FOREIGN KEY (destino_id) REFERENCES ubicacion (id_ubicacion),
    CONSTRAINT fk_viajes_pasajero
        FOREIGN KEY (pasajero_codigo) REFERENCES usuario (codigo),
    CONSTRAINT fk_viajes_chofer
        FOREIGN KEY (chofer_codigo) REFERENCES usuario (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

/* VEHICULO */

drop table vehiculo;

CREATE TABLE IF NOT EXISTS vehiculo (
    placa VARCHAR(10) PRIMARY KEY,
    chofer_codigo VARCHAR(15) NOT NULL UNIQUE,
    marca VARCHAR(30) NOT NULL,
    modelo VARCHAR(30) NOT NULL,
    color VARCHAR(20) NOT NULL,
    tipo VARCHAR(20) NOT NULL,

    CONSTRAINT fk_vehiculo_chofer
        FOREIGN KEY (chofer_codigo) REFERENCES chofer(codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SELECT codigo FROM chofer ORDER BY codigo;



/* OFERTA */

SELECT * FROM chofer INNER JOIN usuario ON usuario.codigo = chofer.codigo;

select * from oferta where viaje_id = 1;

CREATE TABLE oferta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    viaje_id INT NOT NULL,
    chofer_codigo VARCHAR(20) NOT NULL,
    monto DECIMAL(8,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (viaje_id) REFERENCES viajes(id) ON DELETE CASCADE,
    FOREIGN KEY (chofer_codigo) REFERENCES chofer(codigo),
    UNIQUE (viaje_id, chofer_codigo)
);

/* CONTROLES DE IMPORTACION */

SELECT v.id, v.estado, v.chofer_codigo, c.disponible
FROM aplicativotaxi.viajes v
LEFT JOIN aplicativotaxi.chofer c ON c.codigo = v.chofer_codigo
WHERE v.id = 4;

CREATE TABLE IF NOT EXISTS control_importacion_usuario_pasajero (
    id INT PRIMARY KEY,
    completada BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS control_importacion_usuario_chofer (
    id INT PRIMARY KEY,
    completada BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS control_importacion_tabla_viajes (
    id INT PRIMARY KEY,
    completada BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE = InnoDB;

INSERT INTO control_importacion_usuario_chofer (id, completada)
VALUES (1, FALSE)
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO control_importacion_usuario_pasajero (id, completada)
VALUES (1, FALSE)
ON DUPLICATE KEY UPDATE id = id;



USE aplicativotaxi;

INSERT INTO ubicacion (direccion, referencia) VALUES
('Av. Arequipa 1234, Lince', 'Frente al parque'),
('Av. Javier Prado Este 2450, San Borja', 'Al lado de la farmacia'),
('Av. Aviación 3150, San Borja', 'Entrada principal'),
('Av. Angamos Este 1550, Surquillo', 'Junto al paradero'),
('Av. República de Panamá 4100, Surquillo', 'Portón gris'),
('Av. Benavides 1850, Miraflores', 'Esquina con semáforo'),
('Av. José Larco 780, Miraflores', 'Frente a la cafetería'),
('Av. Pardo 560, Miraflores', 'Ingreso por la puerta lateral'),
('Av. Santa Cruz 920, Miraflores', 'Edificio con fachada de vidrio'),
('Av. El Sol Oeste 310, Barranco', 'Frente a la plaza'),
('Av. Grau 650, Barranco', 'Junto a la panadería'),
('Av. Bolognesi 420, Barranco', 'Puerta azul'),
('Av. Caminos del Inca 1400, Santiago de Surco', 'Al lado del minimarket'),
('Av. Primavera 980, Santiago de Surco', 'Entrada del estacionamiento'),
('Av. Velasco Astete 1520, Santiago de Surco', 'Frente a la losa deportiva'),
('Av. La Molina 1750, La Molina', 'Junto a la estación de servicio'),
('Av. Raúl Ferrero 1250, La Molina', 'Ingreso por la rampa'),
('Av. Flora Tristán 610, La Molina', 'Frente al colegio'),
('Av. Salaverry 2100, Jesús María', 'Puerta principal del edificio'),
('Av. Brasil 1650, Jesús María', 'Junto al cruce peatonal'),
('Av. Cuba 740, Jesús María', 'Edificio con reja blanca'),
('Av. Sucre 1050, Pueblo Libre', 'Al lado de la librería'),
('Av. Bolívar 1360, Pueblo Libre', 'A media cuadra del mercado'),
('Av. La Marina 2400, San Miguel', 'Ingreso por el estacionamiento'),
('Av. Universitaria 890, San Miguel', 'Frente al paradero'),
('Av. Pershing 380, Magdalena del Mar', 'Junto al cajero automático'),
('Av. Javier Prado Oeste 950, Magdalena del Mar', 'Puerta de madera'),
('Av. Dos de Mayo 1150, San Isidro', NULL),
('Av. Camino Real 730, San Isidro', NULL),
('Av. Petit Thouars 1980, Lince', NULL);

INSERT INTO aplicativotaxi.viajes
    (origen_id, destino_id, pasajero_codigo, distancia_km)
VALUES
    (1,  2,  'U2432', 4.2),
    (2,  3,  'U2433', 3.8),
    (3,  4,  'U2434', 5.1),
    (4,  5,  'U2435', 2.7),
    (5,  6,  'U2436', 6.4),
    (6,  7,  'U2437', 3.2),
    (7,  8,  'U2438', 4.9),
    (8,  9,  'U2439', 7.3),
    (9,  10, 'U2440', 5.6),
    (10, 11, 'U2441', 8.1);

SELECT * FROM viajes;

SELECT id_ubicacion, direccion, referencia
FROM ubicacion
ORDER BY id_ubicacion;

SELECT * FROM usuario INNER JOIN chofer ON usuario.codigo = chofer.codigo;
SELECT codigo, nombres, apellidos
FROM aplicativotaxi.usuario
WHERE rol = 'PASAJERO';
SELECT * FROM ubicacion;

SELECT COUNT(*) AS total_usuarios
FROM aplicativotaxi.usuario;

USE aplicativotaxi;


SELECT ROW_COUNT() AS vehiculos_agregados;
USE aplicativotaxi;

USE aplicativotaxi;

SELECT chofer_codigo, placa
FROM aplicativotaxi.vehiculo
ORDER BY chofer_codigo;

USE aplicativotaxi;

USE aplicativotaxi;

