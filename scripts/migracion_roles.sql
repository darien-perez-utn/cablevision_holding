-- ============================================
-- Script de Migración - Sistema de Roles
-- ============================================
-- Este script migra datos de la estructura antigua (enum Rol)
-- a la nueva estructura (tablas roles, permisos, relaciones Many-to-Many)
--
-- IMPORTANTE: Ejecutar DESPUÉS de que Spring Boot haya creado las tablas nuevas
-- ============================================

-- 1. Crear tabla temporal para migrar usuarios antiguos
CREATE TABLE IF NOT EXISTS usuarios_old AS SELECT * FROM usuarios;

-- 2. Las nuevas tablas (roles, permisos, usuario_rol, rol_permiso) 
--    ya fueron creadas por Spring Boot con DataInitializer

-- 3. Migrar usuarios existentes a la nueva estructura
-- NOTA: Este script asume que DataInitializer ya creó los roles base

-- 3.1. Para usuarios con rol ADMIN antiguo
INSERT INTO usuario_rol (usuario_id, rol_id)
SELECT u.id, r.id
FROM usuarios u
CROSS JOIN roles r
WHERE r.nombre = 'ROLE_ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM usuario_rol ur 
    WHERE ur.usuario_id = u.id AND ur.rol_id = r.id
)
AND u.id IN (
    SELECT id FROM usuarios_old WHERE rol = 'ADMIN'
);

-- 3.2. Para usuarios con rol VENDEDOR antiguo
INSERT INTO usuario_rol (usuario_id, rol_id)
SELECT u.id, r.id
FROM usuarios u
CROSS JOIN roles r
WHERE r.nombre = 'ROLE_VENDEDOR'
AND NOT EXISTS (
    SELECT 1 FROM usuario_rol ur 
    WHERE ur.usuario_id = u.id AND ur.rol_id = r.id
)
AND u.id IN (
    SELECT id FROM usuarios_old WHERE rol = 'VENDEDOR'
);

-- 3.3. Para usuarios con rol ASESOR antiguo
INSERT INTO usuario_rol (usuario_id, rol_id)
SELECT u.id, r.id
FROM usuarios u
CROSS JOIN roles r
WHERE r.nombre = 'ROLE_ASESOR'
AND NOT EXISTS (
    SELECT 1 FROM usuario_rol ur 
    WHERE ur.usuario_id = u.id AND ur.rol_id = r.id
)
AND u.id IN (
    SELECT id FROM usuarios_old WHERE rol = 'ASESOR'
);

-- 4. Actualizar campos nuevos en usuarios existentes
UPDATE usuarios 
SET 
    activo = TRUE,
    cuenta_no_bloqueada = TRUE,
    credenciales_no_expiradas = TRUE,
    cuenta_no_expirada = TRUE,
    intentos_fallidos = 0,
    fecha_creacion = CURRENT_TIMESTAMP,
    fecha_modificacion = CURRENT_TIMESTAMP
WHERE activo IS NULL;

-- 5. Verificación de la migración
SELECT 
    u.id,
    u.username,
    r.nombre as rol_nuevo
FROM usuarios u
LEFT JOIN usuario_rol ur ON u.id = ur.usuario_id
LEFT JOIN roles r ON ur.rol_id = r.id
ORDER BY u.id;

-- 6. Limpieza (EJECUTAR SOLO SI LA VERIFICACIÓN ES CORRECTA)
-- DROP TABLE usuarios_old;

-- ============================================
-- Scripts de Consulta Útiles
-- ============================================

-- Ver todos los roles y sus permisos
SELECT 
    r.nombre AS rol,
    r.descripcion,
    p.nombre AS permiso,
    p.categoria AS categoria_permiso
FROM roles r
LEFT JOIN rol_permiso rp ON r.id = rp.rol_id
LEFT JOIN permisos p ON rp.permiso_id = p.id
ORDER BY r.nombre, p.categoria, p.nombre;

-- Ver usuarios con sus roles
SELECT 
    u.username,
    u.email,
    u.activo,
    GROUP_CONCAT(r.nombre) AS roles
FROM usuarios u
LEFT JOIN usuario_rol ur ON u.id = ur.usuario_id
LEFT JOIN roles r ON ur.rol_id = r.id
GROUP BY u.id, u.username, u.email, u.activo;

-- Ver usuarios con múltiples roles
SELECT 
    u.username,
    COUNT(ur.rol_id) AS cantidad_roles,
    GROUP_CONCAT(r.nombre) AS roles
FROM usuarios u
LEFT JOIN usuario_rol ur ON u.id = ur.usuario_id
LEFT JOIN roles r ON ur.rol_id = r.id
GROUP BY u.id, u.username
HAVING COUNT(ur.rol_id) > 1;

-- Ver permisos por categoría
SELECT 
    categoria,
    COUNT(*) AS total_permisos,
    GROUP_CONCAT(nombre) AS permisos
FROM permisos
GROUP BY categoria
ORDER BY categoria;

-- ============================================
-- Scripts para Agregar Nuevos Roles (Ejemplos)
-- ============================================

-- Ejemplo 1: Crear rol SUPERVISOR
INSERT INTO roles (nombre, descripcion, activo, fecha_creacion, fecha_modificacion)
VALUES ('ROLE_SUPERVISOR', 'Supervisor de ventas con permisos intermedios', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Asignar permisos al supervisor
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'ROLE_SUPERVISOR'
AND p.nombre IN (
    'VER_VENDEDORES', 'VER_EMPRESAS', 'VER_REPORTES', 
    'GENERAR_REPORTES', 'EDITAR_VENDEDOR'
);

-- Ejemplo 2: Crear rol AUDITOR (solo lectura)
INSERT INTO roles (nombre, descripcion, activo, fecha_creacion, fecha_modificacion)
VALUES ('ROLE_AUDITOR', 'Auditor con acceso de solo lectura', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Asignar solo permisos de visualización
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'ROLE_AUDITOR'
AND p.nombre LIKE 'VER_%';

-- ============================================
-- Scripts de Mantenimiento
-- ============================================

-- Desactivar un rol (soft delete)
UPDATE roles SET activo = FALSE WHERE nombre = 'ROLE_EJEMPLO';

-- Activar un rol
UPDATE roles SET activo = TRUE WHERE nombre = 'ROLE_EJEMPLO';

-- Desactivar un permiso
UPDATE permisos SET activo = FALSE WHERE nombre = 'PERMISO_EJEMPLO';

-- Bloquear usuario después de muchos intentos fallidos
UPDATE usuarios 
SET cuenta_no_bloqueada = FALSE, fecha_modificacion = CURRENT_TIMESTAMP
WHERE intentos_fallidos >= 5;

-- Resetear intentos fallidos
UPDATE usuarios 
SET intentos_fallidos = 0, cuenta_no_bloqueada = TRUE, fecha_modificacion = CURRENT_TIMESTAMP
WHERE username = 'usuario_ejemplo';

-- Listar usuarios bloqueados
SELECT id, username, email, intentos_fallidos, fecha_ultimo_acceso
FROM usuarios
WHERE cuenta_no_bloqueada = FALSE;

-- ============================================
-- IMPORTANTE: Eliminar columna 'rol' antigua
-- ============================================
-- SOLO ejecutar esto después de verificar que la migración fue exitosa
-- y que todos los usuarios tienen sus roles correctamente asignados en usuario_rol

-- ALTER TABLE usuarios DROP COLUMN rol;

-- ============================================
-- FIN DEL SCRIPT
-- ============================================
