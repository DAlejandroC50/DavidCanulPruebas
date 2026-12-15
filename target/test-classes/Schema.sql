CREATE DATABASE IF NOT EXISTS calidadSoftware2026;
USE calidadSoftware2026;

DROP TABLE IF EXISTS Usuario;

CREATE TABLE Usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
);

