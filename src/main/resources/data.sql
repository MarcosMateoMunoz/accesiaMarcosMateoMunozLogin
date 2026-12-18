INSERT IGNORE INTO usuarios (
    id, correo, hash_contrasena, activo, cuenta_no_bloqueada,
    ultimo_cambio_contrasena, fecha_caducidad_contrasena, intentos_fallidos,
    correo_verificado, debe_cambiar_contrasena
) VALUES
(1, 'admin@app.local',        '$2b$10$9W/QZhR7EG8kXC25qd05nOpagSfVJCWN/AGnUeh.J56bLZvWwHtPi',  TRUE,  TRUE,  NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE,  FALSE),
(2, 'jdoe@app.local',         '$2b$10$I1oa6AeG39TDkyoTXERoxOeJxpXs0B/sGe11fYSxFnv3neZJd2ez2',      TRUE,  TRUE,  NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 1, FALSE, FALSE),
(3, 'maria@app.local',        '$2b$10$dUA41nhmvr3p2K7oUFel/OFwZiv689MPmtYv.t7/V30.1LUskzYPC',  TRUE,  TRUE,  NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE,  TRUE ),
(4, 'blockeduser@app.local',  '$2b$10$z62T.M0akEAaF7rkl8GrdOZwwV/IeBtCrwOzGT.7T1bDgNVs1hYsm',    FALSE, FALSE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 5, FALSE, FALSE);

INSERT IGNORE INTO establecimientos (id, direccion, nombre, aforo_maximo, id_usuario) VALUES
(1, 'Calle del Agua 1', 'Piscina Azul', 150, 2),
(2, 'Avenida del Parque 12', 'Recinto Aurora', 300, 3),
(3, 'Calle Luna 5', 'Sala Luna', 100, 2);

INSERT IGNORE INTO tipos_entrada (id, numero, nombre, precio_referencia, cupo, id_establecimiento) VALUES
(1, 1, 'General', 8.00, 100, 1),
(2, 2, 'Infantil', 4.00, 50, 1),
(3, 1, 'General', 12.00, 250, 2),
(4, 2, 'VIP', 25.00, 50, 2),
(5, 1, 'General', 10.00, NULL, 3);

INSERT IGNORE INTO roles (id, nombre, nombre_visible, descripcion) VALUES
(1, 'ROLE_ADMIN', 'Administrator', 'Acceso total a todas las funcionalidades del sistema'),
(2, 'ROLE_USER', 'User', 'Usuario estándar'),
(3, 'ROLE_MANAGER', 'Manager', 'Usuario gestor de la aplicación tiene acceso a las funcionalidades de gestión de datos');

INSERT IGNORE INTO usuario_roles (id_usuario, id_rol) VALUES

(1, 1),
(1, 2),

(2, 2),

(3, 3),
(3, 2);
