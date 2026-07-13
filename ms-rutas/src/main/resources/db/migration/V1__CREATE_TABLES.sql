CREATE TABLE rutas (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       nombre VARCHAR(255) NOT NULL,
                       tipo VARCHAR(255) NOT NULL,
                       usuario_id BIGINT NOT NULL,
                       PRIMARY KEY (id)
);