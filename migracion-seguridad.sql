-- Ejecutar solo sobre una BD de la versión original, después de una copia de seguridad.
-- No borra filas. Primero asignar los propietarios de todos los establecimientos existentes.
ALTER TABLE establecimientos ADD COLUMN id_usuario BIGINT NULL;
ALTER TABLE establecimientos ADD CONSTRAINT fk_establecimiento_usuario
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id);

-- Propietarios de los tres registros de demostración, verificando los correos.
UPDATE establecimientos e JOIN usuarios u ON u.correo = 'jdoe@app.local'
SET e.id_usuario = u.id WHERE e.id_usuario IS NULL AND
 ((e.nombre = 'Piscina Azul' AND e.direccion = 'Calle del Agua 1') OR
  (e.nombre = 'Sala Luna' AND e.direccion = 'Calle Luna 5'));
UPDATE establecimientos e JOIN usuarios u ON u.correo = 'maria@app.local'
SET e.id_usuario = u.id WHERE e.id_usuario IS NULL
 AND e.nombre = 'Recinto Aurora' AND e.direccion = 'Avenida del Parque 12';

-- Revisar si hay otros establecimientos y asignar a su propietario real.
SELECT id, nombre, id_usuario FROM establecimientos WHERE id_usuario IS NULL;
-- Ejecutar cuando no queden establecimientos sin propietario:
-- ALTER TABLE establecimientos MODIFY id_usuario BIGINT NOT NULL;

UPDATE usuarios SET hash_contrasena = '$2b$10$9W/QZhR7EG8kXC25qd05nOpagSfVJCWN/AGnUeh.J56bLZvWwHtPi' WHERE correo = 'admin@app.local' AND hash_contrasena = 'admin123';
UPDATE usuarios SET hash_contrasena = '$2b$10$I1oa6AeG39TDkyoTXERoxOeJxpXs0B/sGe11fYSxFnv3neZJd2ez2' WHERE correo = 'jdoe@app.local' AND hash_contrasena = '1234';
UPDATE usuarios SET hash_contrasena = '$2b$10$dUA41nhmvr3p2K7oUFel/OFwZiv689MPmtYv.t7/V30.1LUskzYPC' WHERE correo = 'maria@app.local' AND hash_contrasena = 'changeme';
UPDATE usuarios SET hash_contrasena = '$2b$10$z62T.M0akEAaF7rkl8GrdOZwwV/IeBtCrwOzGT.7T1bDgNVs1hYsm' WHERE correo = 'blockeduser@app.local' AND hash_contrasena = 'secret';

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    request_ip VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_prt_user_id (user_id),
    UNIQUE INDEX idx_prt_token_hash (token_hash),
    INDEX idx_prt_expires_at (expires_at)
);
