DROP DATABASE IF EXISTS archivoseguro;
CREATE DATABASE archivoseguro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE archivoseguro;


CREATE TABLE organizacion (
    codigo  CHAR(8)      NOT NULL,
    nombre  VARCHAR(100) NOT NULL,
    correo  VARCHAR(120) NOT NULL,
    CONSTRAINT pk_organizacion PRIMARY KEY (codigo),
    CONSTRAINT ck_org_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
    CONSTRAINT ck_org_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_org_correo CHECK (correo REGEXP '^[^@ ]+@[^@ ]+\\.[^@ ]+$')
);



CREATE TABLE orden_digitalizacion (
    codigo               CHAR(8)      NOT NULL,
    descripcion          VARCHAR(200) NOT NULL,
    cantidad_lotes       INT          NOT NULL,
    estado               VARCHAR(15)  NOT NULL DEFAULT 'Pendiente',
    tipo                 VARCHAR(10)  NOT NULL,
    codigo_organizacion  CHAR(8)      NOT NULL,
    CONSTRAINT pk_orden PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_organizacion FOREIGN KEY (codigo_organizacion)
        REFERENCES organizacion (codigo) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^DIG-[0-9]{4}$'),
    CONSTRAINT ck_orden_desc   CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT ck_orden_lotes  CHECK (cantidad_lotes BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_tipo   CHECK (tipo IN ('Escaneo', 'Microfilm'))
);



CREATE TABLE escaneo (
    codigo_orden  CHAR(8)     NOT NULL,
    paginas       INT         NOT NULL,
    resolucion    VARCHAR(10) NOT NULL,
    CONSTRAINT pk_escaneo PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_escaneo_orden FOREIGN KEY (codigo_orden)
        REFERENCES orden_digitalizacion (codigo) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_escaneo_paginas CHECK (paginas BETWEEN 1 AND 500),
    CONSTRAINT ck_escaneo_resol   CHECK (resolucion IN ('Normal', 'Alta'))
);



CREATE TABLE microfilm (
    codigo_orden  CHAR(8)     NOT NULL,
    formato       VARCHAR(5)  NOT NULL,
    indexacion    VARCHAR(10) NOT NULL,
    CONSTRAINT pk_microfilm PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_microfilm_orden FOREIGN KEY (codigo_orden)
        REFERENCES orden_digitalizacion (codigo) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_micro_formato CHECK (formato IN ('PDF', 'TIFF')),
    CONSTRAINT ck_micro_index   CHECK (indexacion IN ('Simple', 'Detallada'))
);



INSERT INTO organizacion (codigo, nombre, correo) VALUES
 ('ENT-0001', 'Notaría Los Aromos',       'contacto@notarialosaromos.example'),
 ('ENT-0002', 'Clínica Vista Hermosa',    'archivo@vistahermosa.example'),
 ('ENT-0003', 'Estudio Jurídico Pehuén',  'info@pehuen.example');

INSERT INTO orden_digitalizacion (codigo, descripcion, cantidad_lotes, estado, tipo, codigo_organizacion) VALUES
 ('DIG-0001', 'Escritura de compraventa',          2, 'Pendiente',  'Escaneo',   'ENT-0001'),
 ('DIG-0002', 'Archivo histórico de contratos',    3, 'En proceso', 'Microfilm', 'ENT-0001'),
 ('DIG-0003', 'Fichas clínicas 2019',              5, 'Pendiente',  'Escaneo',   'ENT-0002'),
 ('DIG-0004', 'Fichas clínicas 2020',              4, 'Finalizada', 'Escaneo',   'ENT-0002'),
 ('DIG-0005', 'Informes de imagenología',          2, 'Pendiente',  'Microfilm', 'ENT-0002');

INSERT INTO escaneo (codigo_orden, paginas, resolucion) VALUES
 ('DIG-0001', 10, 'Alta'),     -- 2 x 10 x 150 = 3.000
 ('DIG-0003', 40, 'Normal'),
 ('DIG-0004', 25, 'Alta');

INSERT INTO microfilm (codigo_orden, formato, indexacion) VALUES
 ('DIG-0002', 'TIFF', 'Detallada'), -- 3 x (3.500 + 500) = 12.000
 ('DIG-0005', 'PDF',  'Simple');


