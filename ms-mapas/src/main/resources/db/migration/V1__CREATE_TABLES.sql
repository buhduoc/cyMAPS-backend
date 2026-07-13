CREATE TABLE mapas (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       nombre_capa VARCHAR(100) NOT NULL,
                       proveedor VARCHAR(100) NOT NULL,
                       activo TINYINT(1) NOT NULL
);