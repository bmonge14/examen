DROP DATABASE IF EXISTS medicare_db;
CREATE DATABASE medicare_db CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
USE medicare_db;

CREATE TABLE rol (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE usuario (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(200) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol_id BIGINT UNSIGNED,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (rol_id) REFERENCES rol(id)
);

CREATE TABLE cita_medica (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    paciente_id BIGINT UNSIGNED NOT NULL,
    especialidad VARCHAR(50) NOT NULL,
    fecha_hora DATETIME NOT NULL,
    costo DOUBLE NOT NULL,
    estado VARCHAR(30) NOT NULL,
    FOREIGN KEY (paciente_id) REFERENCES usuario(id)
);

INSERT INTO rol (nombre) VALUES ('ADMIN'), ('MEDICO'), ('PACIENTE');

-- Las tres contraseñas corresponden a 12345 y están codificadas con BCrypt.
INSERT INTO usuario (nombre, email, password, rol_id, activo) VALUES
('Administrador General', 'admin@medicare.com', '$2a$10$65kXnvO0LeUinho6Z3gz7eKmX6e.XMTJwsuhBFYpNvnnv.Qr/s7Ry', 1, TRUE),
('Dra. Laura Morales', 'medico@medicare.com', '$2a$10$rT2scuI7orFdES3YN/Bn1ucTjajPMygb1BafJ0i/po4CeK1ozYixu', 2, TRUE),
('Carlos Gómez (Paciente)', 'paciente@medicare.com', '$2a$10$NVZb6HwPZPg8x9qUq7MpLOTSm1bhVWRPLBKsCMtflTj2uN3aVxwAO', 3, TRUE);

INSERT INTO cita_medica (paciente_id, especialidad, fecha_hora, costo, estado) VALUES
(3, 'CARDIOLOGIA', '2026-09-10 09:00:00', 45000.0, 'PROGRAMADA'),
(3, 'DERMATOLOGIA', '2026-09-15 14:30:00', 35000.0, 'PROGRAMADA');
